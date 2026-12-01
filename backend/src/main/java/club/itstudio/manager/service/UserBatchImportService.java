package club.itstudio.manager.service;

import club.itstudio.manager.dto.BatchPreprovisionResultDto;
import club.itstudio.manager.dto.BatchPreprovisionResultDto.RowResult;
import club.itstudio.manager.dto.BatchPreprovisionResultDto.RowStatus;
import club.itstudio.manager.entity.Department;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.entity.UserRole;
import club.itstudio.manager.repository.DepartmentRepository;
import club.itstudio.manager.repository.UserRepository;
import club.itstudio.manager.security.AccountIdentity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * 批量导入预置统一认证用户（CSV + 可选配对照片/ZIP）。
 * 注意：故意不在类级别标注 @Transactional，仅在每行最终入库时开启独立的 REQUIRES_NEW 事务，
 * 避免单行失败污染其他行或让 CSV/ZIP/文件 IO 长时间持有管理员悲观锁。
 */
@Service
public class UserBatchImportService {

    public static final int MAX_IMPORT_ROWS = 1000;
    public static final int MAX_ZIP_ENTRIES = 2000;
    public static final long MAX_ZIP_UNCOMPRESSED_BYTES = 200L * 1024 * 1024;

    private static final Logger logger = LoggerFactory.getLogger(UserBatchImportService.class);
    private static final Charset GB18030 = Charset.forName("GB18030");
    private static final Pattern SCIENTIFIC_NOTATION = Pattern.compile("^\\d+(\\.\\d+)?[eE][+-]?\\d+$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+$");
    private static final Pattern DEPT_SPLIT = Pattern.compile("[;；、|,，]+");

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final DirectoryMutationLock directoryLock;
    private final DirectorySyncService directorySync;
    private final PasswordEncoder passwordEncoder;
    private final TransactionTemplate writeTx;
    private final TransactionTemplate readTx;
    private final String uploadBasePath;

    @Autowired
    public UserBatchImportService(
            UserRepository userRepository,
            DepartmentRepository departmentRepository,
            DirectoryMutationLock directoryLock,
            DirectorySyncService directorySync,
            PasswordEncoder passwordEncoder,
            PlatformTransactionManager transactionManager,
            @Value("${app.upload.path:./uploads}") String uploadBasePath) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.directoryLock = directoryLock;
        this.directorySync = directorySync;
        this.passwordEncoder = passwordEncoder;
        this.uploadBasePath = uploadBasePath;

        this.writeTx = new TransactionTemplate(transactionManager);
        this.writeTx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        this.writeTx.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);

        this.readTx = new TransactionTemplate(transactionManager);
        this.readTx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
        this.readTx.setReadOnly(true);
    }

    /**
     * 生成带 UTF-8 BOM 的 CSV 导入模板。
     */
    public byte[] buildCsvTemplate() {
        String sampleDeptCode = readTx.execute(status -> departmentRepository.findAll().stream()
                .sorted(Comparator.comparing(Department::getSortOrder, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(Department::getId, Comparator.nullsLast(Long::compareTo)))
                .filter(DirectoryRules::enabled)
                .map(Department::getDeptCode)
                .filter(StringUtils::hasText)
                .findFirst()
                .orElse(""));

        StringBuilder csv = new StringBuilder();
        csv.append("学工号,姓名,部门,角色,电话,邮箱,状态\r\n");
        csv.append("20260001,张三,")
                .append(csvEscape(sampleDeptCode == null ? "" : sampleDeptCode))
                .append(",预约使用用户,13800138000,zhangsan@ouc.edu.cn,启用\r\n");

        byte[] content = csv.toString().getBytes(StandardCharsets.UTF_8);
        byte[] result = new byte[3 + content.length];
        result[0] = (byte) 0xEF;
        result[1] = (byte) 0xBB;
        result[2] = (byte) 0xBF;
        System.arraycopy(content, 0, result, 3, content.length);
        return result;
    }

    /**
     * 执行逐行批量预置统一认证用户导入。
     */
    public BatchPreprovisionResultDto importPreprovisionedUsers(
            MultipartFile csvFile,
            List<MultipartFile> photos,
            MultipartFile photosZip,
            UserRole defaultRole,
            List<Long> defaultDepartmentIds) {
        if (csvFile == null || csvFile.isEmpty()) {
            throw new IllegalArgumentException("请上传非空的 CSV 文件");
        }
        String csvText;
        try {
            csvText = decodeCsvBytes(csvFile.getBytes());
        } catch (IOException e) {
            throw new IllegalArgumentException("读取 CSV 文件失败：" + e.getMessage());
        }

        List<CsvRecord> records = parseCsvRecords(csvText);
        if (records.isEmpty()) {
            throw new IllegalArgumentException("CSV 表头必须包含“学工号”和“姓名”列");
        }

        ColumnMapping mapping = parseHeaders(records.get(0).fields());
        List<CsvRecord> dataRows = records.subList(1, records.size());
        if (dataRows.isEmpty()) {
            throw new IllegalArgumentException("CSV 文件中没有可导入的数据行");
        }
        if (dataRows.size() > MAX_IMPORT_ROWS) {
            throw new IllegalArgumentException("单次最多导入 " + MAX_IMPORT_ROWS + " 条用户记录");
        }

        UserRole effectiveDefaultRole = defaultRole != null ? defaultRole : UserRole.RESERVATION_USER;
        DepartmentIndex departmentIndex = loadDepartmentIndex();
        Set<Long> resolvedDefaultDeptIds = resolveDefaultDepartmentIds(defaultDepartmentIds, departmentIndex);
        PhotoIndex photoIndex = buildPhotoIndex(photos, photosZip);

        List<RowResult> rowResults = new ArrayList<>(dataRows.size());
        Map<String, Integer> seenOucIds = new HashMap<>();
        int createdCount = 0;
        int skippedCount = 0;
        int failedCount = 0;
        int photoUploadedCount = 0;

        for (CsvRecord record : dataRows) {
            RowResult outcome = processSingleRow(
                    record,
                    mapping,
                    effectiveDefaultRole,
                    resolvedDefaultDeptIds,
                    departmentIndex,
                    photoIndex,
                    seenOucIds);
            rowResults.add(outcome);
            switch (outcome.status()) {
                case CREATED -> {
                    createdCount++;
                    if (outcome.photoUploaded()) {
                        photoUploadedCount++;
                    }
                }
                case SKIPPED -> skippedCount++;
                case FAILED -> failedCount++;
            }
        }

        List<String> unmatchedPhotos = photoIndex.unmatchedDisplayNames();
        return new BatchPreprovisionResultDto(
                dataRows.size(),
                createdCount,
                skippedCount,
                failedCount,
                photoUploadedCount,
                unmatchedPhotos,
                rowResults);
    }

    private RowResult processSingleRow(
            CsvRecord record,
            ColumnMapping mapping,
            UserRole effectiveDefaultRole,
            Set<Long> defaultDepartmentIds,
            DepartmentIndex departmentIndex,
            PhotoIndex photoIndex,
            Map<String, Integer> seenOucIds) {

        String rawOucId = mapping.oucIdIdx >= 0 && mapping.oucIdIdx < record.fields().size()
                ? record.fields().get(mapping.oucIdIdx) : "";
        String rawFullName = mapping.fullNameIdx >= 0 && mapping.fullNameIdx < record.fields().size()
                ? record.fields().get(mapping.fullNameIdx) : "";
        String rawDepts = mapping.departmentsIdx >= 0 && mapping.departmentsIdx < record.fields().size()
                ? record.fields().get(mapping.departmentsIdx) : "";
        String rawRole = mapping.roleIdx >= 0 && mapping.roleIdx < record.fields().size()
                ? record.fields().get(mapping.roleIdx) : "";
        String rawPhone = mapping.phoneIdx >= 0 && mapping.phoneIdx < record.fields().size()
                ? record.fields().get(mapping.phoneIdx) : "";
        String rawEmail = mapping.emailIdx >= 0 && mapping.emailIdx < record.fields().size()
                ? record.fields().get(mapping.emailIdx) : "";
        String rawActive = mapping.activeIdx >= 0 && mapping.activeIdx < record.fields().size()
                ? record.fields().get(mapping.activeIdx) : "";
        String rawPhoto = mapping.photoIdx >= 0 && mapping.photoIdx < record.fields().size()
                ? record.fields().get(mapping.photoIdx) : "";

        // 提前关联匹配照片索引（只要学工号或照片列非空，避免将已存在/失败行对应的照片误报为未匹配）
        String trimmedRawOucId = rawOucId == null ? "" : rawOucId.trim();
        String trimmedRawPhoto = rawPhoto == null ? "" : rawPhoto.trim();
        PhotoResolution initialPhotoLookup = photoIndex.resolve(trimmedRawOucId, trimmedRawPhoto);
        photoIndex.markTouched(initialPhotoLookup);

        try {
            if (!trimmedRawOucId.isBlank() && SCIENTIFIC_NOTATION.matcher(trimmedRawOucId).matches()) {
                throw new IllegalArgumentException("学工号疑似被 Excel 转为科学计数法，请将该列设为文本格式后重新导出");
            }
            String oucId = DirectoryRules.required(trimmedRawOucId, 50, "学工号");

            Integer firstRow = seenOucIds.putIfAbsent(oucId, record.rowNumber());
            if (firstRow != null) {
                return new RowResult(
                        record.rowNumber(),
                        oucId,
                        rawFullName == null ? "" : rawFullName.trim(),
                        RowStatus.SKIPPED,
                        false,
                        null,
                        "与表格第 " + firstRow + " 行学工号重复，已跳过");
            }

            String fullName = DirectoryRules.required(rawFullName, 100, "姓名");

            String trimmedRawPhone = rawPhone == null ? "" : rawPhone.trim();
            if (!trimmedRawPhone.isBlank() && SCIENTIFIC_NOTATION.matcher(trimmedRawPhone).matches()) {
                throw new IllegalArgumentException("电话疑似被 Excel 转为科学计数法，请将该列设为文本格式后重新导出");
            }
            String phone = DirectoryRules.optional(trimmedRawPhone, 20, "电话");

            String email = DirectoryRules.optional(rawEmail, 100, "邮箱");
            if (!email.isBlank() && !EMAIL_PATTERN.matcher(email).matches()) {
                throw new IllegalArgumentException("邮箱格式无效");
            }

            UserRole role = parseRole(rawRole, effectiveDefaultRole);
            boolean active = parseActive(rawActive);
            Set<Long> resolvedDeptIds = resolveRowDepartments(rawDepts, defaultDepartmentIds, departmentIndex);

            if (Boolean.TRUE.equals(userRepository.existsByOucId(oucId))) {
                return new RowResult(record.rowNumber(), oucId, fullName, RowStatus.SKIPPED, false, null, "学工号已存在，已跳过");
            }
            if (Boolean.TRUE.equals(userRepository.existsByUsername(oucId))) {
                return new RowResult(record.rowNumber(), oucId, fullName, RowStatus.SKIPPED, false, null, "同名用户名已存在，已跳过");
            }

            if (initialPhotoLookup.error() != null) {
                throw new IllegalArgumentException(initialPhotoLookup.error());
            }

            AvatarStorageHelper.StoredAvatar storedAvatar = null;
            if (initialPhotoLookup.candidate() != null) {
                storedAvatar = AvatarStorageHelper.storeAvatarBytes(uploadBasePath, initialPhotoLookup.candidate().bytes());
            }

            final AvatarStorageHelper.StoredAvatar finalAvatar = storedAvatar;
            String encodedPassword = passwordEncoder.encode(UUID.randomUUID().toString());
            try {
                TxOutcome txOutcome = writeTx.execute(status -> {
                    directoryLock.lock();
                    if (Boolean.TRUE.equals(userRepository.existsByOucId(oucId))) {
                        return new TxOutcome(RowStatus.SKIPPED, null, "学工号已存在，已跳过");
                    }
                    if (Boolean.TRUE.equals(userRepository.existsByUsername(oucId))) {
                        return new TxOutcome(RowStatus.SKIPPED, null, "同名用户名已存在，已跳过");
                    }

                    Set<Department> departments = new HashSet<>();
                    for (Long deptId : resolvedDeptIds) {
                        Department department = departmentRepository.findById(deptId)
                                .orElseThrow(() -> new IllegalArgumentException("部门不存在，ID：" + deptId));
                        if (!DirectoryRules.enabled(department)) {
                            throw new IllegalArgumentException("不能加入已停用部门：" + department.getDeptName());
                        }
                        departments.add(department);
                    }

                    User user = new User();
                    user.setOucId(oucId);
                    user.setUsername(oucId);
                    user.setFullName(fullName);
                    user.setEmail(email);
                    user.setPhone(phone);
                    user.setRole(role);
                    user.setActive(active);
                    user.setAuthProvider(AccountIdentity.OIDC_PENDING);
                    user.setExternalId(null);
                    user.setPassword(encodedPassword);
                    user.setDepartments(departments);
                    if (finalAvatar != null) {
                        user.setAvatarUrl(finalAvatar.avatarUrl());
                        user.setAvatarSource("LOCAL");
                    }

                    User saved = userRepository.save(user);
                    directorySync.usersChanged(Set.of(saved.getId()), new HashSet<>(resolvedDeptIds));
                    return new TxOutcome(
                            RowStatus.CREATED,
                            saved.getId(),
                            finalAvatar != null ? "创建成功（已配对上传照片）" : "创建成功");
                });

                if (txOutcome == null) {
                    if (finalAvatar != null) {
                        AvatarStorageHelper.deleteQuietly(finalAvatar.filePath());
                    }
                    return new RowResult(record.rowNumber(), oucId, fullName, RowStatus.FAILED, false, null, "保存事务未返回结果");
                }
                if (txOutcome.status() != RowStatus.CREATED && finalAvatar != null) {
                    AvatarStorageHelper.deleteQuietly(finalAvatar.filePath());
                }
                return new RowResult(
                        record.rowNumber(),
                        oucId,
                        fullName,
                        txOutcome.status(),
                        txOutcome.status() == RowStatus.CREATED && finalAvatar != null,
                        txOutcome.userId(),
                        txOutcome.message());
            } catch (RuntimeException ex) {
                if (finalAvatar != null) {
                    AvatarStorageHelper.deleteQuietly(finalAvatar.filePath());
                }
                throw ex;
            }
        } catch (IllegalArgumentException | IOException ex) {
            return new RowResult(
                    record.rowNumber(),
                    trimmedRawOucId,
                    rawFullName == null ? "" : rawFullName.trim(),
                    RowStatus.FAILED,
                    false,
                    null,
                    ex.getMessage());
        } catch (RuntimeException ex) {
            logger.warn("批量导入第 {} 行保存失败: {}", record.rowNumber(), ex.getMessage(), ex);
            return new RowResult(
                    record.rowNumber(),
                    trimmedRawOucId,
                    rawFullName == null ? "" : rawFullName.trim(),
                    RowStatus.FAILED,
                    false,
                    null,
                    ex.getMessage() != null ? ex.getMessage() : "导入失败");
        }
    }

    private DepartmentIndex loadDepartmentIndex() {
        List<DeptSnapshot> snapshots = readTx.execute(status -> {
            List<Department> all = departmentRepository.findAll();
            List<DeptSnapshot> list = new ArrayList<>(all.size());
            for (Department dept : all) {
                String fullPath = buildSafeFullPath(dept);
                boolean enabled = DirectoryRules.enabled(dept);
                list.add(new DeptSnapshot(dept.getId(), dept.getDeptCode(), dept.getDeptName(), fullPath, enabled));
            }
            return list;
        });
        if (snapshots == null) {
            snapshots = List.of();
        }
        Map<Long, DeptSnapshot> byId = new HashMap<>();
        Map<String, DeptSnapshot> byCode = new HashMap<>();
        Map<String, DeptSnapshot> byNormalizedPath = new HashMap<>();
        Map<String, List<DeptSnapshot>> byName = new HashMap<>();
        for (DeptSnapshot snap : snapshots) {
            byId.put(snap.id(), snap);
            if (StringUtils.hasText(snap.deptCode())) {
                byCode.putIfAbsent(snap.deptCode().trim().toLowerCase(Locale.ROOT), snap);
            }
            if (StringUtils.hasText(snap.fullPath())) {
                byNormalizedPath.putIfAbsent(normalizeDeptPath(snap.fullPath()), snap);
            }
            if (StringUtils.hasText(snap.deptName())) {
                byName.computeIfAbsent(snap.deptName().trim().toLowerCase(Locale.ROOT), k -> new ArrayList<>()).add(snap);
            }
        }
        return new DepartmentIndex(byId, byCode, byNormalizedPath, byName);
    }

    private static String buildSafeFullPath(Department dept) {
        List<String> parts = new ArrayList<>();
        Set<Long> visited = new HashSet<>();
        Department cursor = dept;
        while (cursor != null && visited.add(cursor.getId())) {
            if (StringUtils.hasText(cursor.getDeptName())) {
                parts.add(0, cursor.getDeptName().trim());
            }
            cursor = cursor.getParentDepartment();
        }
        return String.join(" / ", parts);
    }

    private static String normalizeDeptPath(String rawPath) {
        String[] segments = rawPath.split("/");
        List<String> cleaned = new ArrayList<>(segments.length);
        for (String segment : segments) {
            String trimmed = segment.trim().toLowerCase(Locale.ROOT);
            if (!trimmed.isEmpty()) {
                cleaned.add(trimmed);
            }
        }
        return String.join("/", cleaned);
    }

    private Set<Long> resolveDefaultDepartmentIds(List<Long> defaultDepartmentIds, DepartmentIndex index) {
        Set<Long> ids = new LinkedHashSet<>();
        if (defaultDepartmentIds == null) {
            return ids;
        }
        for (Long deptId : defaultDepartmentIds) {
            if (deptId == null) {
                continue;
            }
            DeptSnapshot snap = index.byId().get(deptId);
            if (snap == null) {
                throw new IllegalArgumentException("默认部门不存在，ID：" + deptId);
            }
            if (!snap.enabled()) {
                throw new IllegalArgumentException("不能默认加入已停用部门：" + snap.deptName());
            }
            ids.add(deptId);
        }
        return ids;
    }

    private Set<Long> resolveRowDepartments(String rawDepts, Set<Long> defaultDepartmentIds, DepartmentIndex index) {
        Set<Long> resolved = new LinkedHashSet<>(defaultDepartmentIds);
        if (!StringUtils.hasText(rawDepts)) {
            return resolved;
        }
        String[] tokens = DEPT_SPLIT.split(rawDepts.trim());
        for (String rawToken : tokens) {
            String token = rawToken.trim();
            if (token.isEmpty()) {
                continue;
            }
            String key = token.toLowerCase(Locale.ROOT);
            DeptSnapshot matched = index.byCode().get(key);
            if (matched == null && token.contains("/")) {
                matched = index.byNormalizedPath().get(normalizeDeptPath(token));
            }
            if (matched == null) {
                List<DeptSnapshot> sameName = index.byName().get(key);
                if (sameName != null && sameName.size() == 1) {
                    matched = sameName.get(0);
                } else if (sameName != null && sameName.size() > 1) {
                    throw new IllegalArgumentException("部门名称“" + token + "”存在重名，请改填部门编码或完整路径");
                }
            }
            if (matched == null) {
                throw new IllegalArgumentException("部门不存在：" + token);
            }
            if (!matched.enabled()) {
                throw new IllegalArgumentException("不能加入已停用部门：" + matched.deptName());
            }
            resolved.add(matched.id());
        }
        return resolved;
    }

    private static UserRole parseRole(String rawRole, UserRole defaultRole) {
        if (!StringUtils.hasText(rawRole)) {
            return defaultRole;
        }
        String normalized = rawRole.trim().toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "reservation_user", "预约使用用户", "普通用户" -> UserRole.RESERVATION_USER;
            case "reservation_manager", "预约与使用管理员", "预约管理员" -> UserRole.RESERVATION_MANAGER;
            case "system_admin", "系统管理员" -> UserRole.SYSTEM_ADMIN;
            default -> throw new IllegalArgumentException("无法识别的角色：" + rawRole.trim());
        };
    }

    private static boolean parseActive(String rawActive) {
        if (!StringUtils.hasText(rawActive)) {
            return true;
        }
        String normalized = rawActive.trim().toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "启用", "是", "正常", "true", "1", "yes" -> true;
            case "停用", "禁用", "否", "false", "0", "no" -> false;
            default -> throw new IllegalArgumentException("无法识别的状态：" + rawActive.trim());
        };
    }

    private PhotoIndex buildPhotoIndex(List<MultipartFile> photos, MultipartFile photosZip) {
        List<PhotoCandidate> candidates = new ArrayList<>();
        if (photos != null) {
            for (MultipartFile photo : photos) {
                if (photo == null) {
                    continue;
                }
                String fileName = extractSafeFileName(photo.getOriginalFilename());
                if (fileName == null) {
                    continue;
                }
                if (photo.isEmpty()) {
                    candidates.add(new PhotoCandidate(candidates.size(), fileName, null, "照片文件为空：" + fileName));
                    continue;
                }
                if (photo.getSize() > AvatarStorageHelper.MAX_AVATAR_BYTES) {
                    candidates.add(new PhotoCandidate(candidates.size(), fileName, null, "照片大小不能超过 5MB：" + fileName));
                    continue;
                }
                try {
                    byte[] bytes = photo.getBytes();
                    AvatarStorageHelper.detectImageExtension(bytes, bytes.length);
                    candidates.add(new PhotoCandidate(candidates.size(), fileName, bytes, null));
                } catch (IllegalArgumentException e) {
                    candidates.add(new PhotoCandidate(candidates.size(), fileName, null, e.getMessage() + "（" + fileName + "）"));
                } catch (IOException e) {
                    candidates.add(new PhotoCandidate(candidates.size(), fileName, null, "读取照片失败：" + fileName));
                }
            }
        }

        if (photosZip != null && !photosZip.isEmpty()) {
            try (ZipInputStream zis = new ZipInputStream(photosZip.getInputStream(), GB18030)) {
                int entryCount = 0;
                long totalBytesRead = 0;
                byte[] buf = new byte[8192];
                ZipEntry entry;
                while ((entry = zis.getNextEntry()) != null) {
                    entryCount++;
                    if (entryCount > MAX_ZIP_ENTRIES) {
                        throw new IllegalArgumentException("照片压缩包内文件过多（最多 " + MAX_ZIP_ENTRIES + " 个）");
                    }
                    if (entry.isDirectory()) {
                        continue;
                    }
                    String fileName = extractSafeFileName(entry.getName());
                    if (fileName == null) {
                        continue;
                    }
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    boolean tooLarge = false;
                    int read;
                    while ((read = zis.read(buf)) != -1) {
                        totalBytesRead += read;
                        if (totalBytesRead > MAX_ZIP_UNCOMPRESSED_BYTES) {
                            throw new IllegalArgumentException("照片压缩包解压后总大小超过 200MB 上限");
                        }
                        if (!tooLarge) {
                            int remainingAllowed = (int) (AvatarStorageHelper.MAX_AVATAR_BYTES + 1 - out.size());
                            if (remainingAllowed > 0) {
                                out.write(buf, 0, Math.min(read, remainingAllowed));
                            }
                            if (out.size() > AvatarStorageHelper.MAX_AVATAR_BYTES) {
                                tooLarge = true;
                            }
                        }
                    }
                    if (tooLarge) {
                        candidates.add(new PhotoCandidate(candidates.size(), fileName, null, "照片大小不能超过 5MB：" + fileName));
                        continue;
                    }
                    byte[] bytes = out.toByteArray();
                    if (bytes.length == 0) {
                        candidates.add(new PhotoCandidate(candidates.size(), fileName, null, "照片文件为空：" + fileName));
                        continue;
                    }
                    try {
                        AvatarStorageHelper.detectImageExtension(bytes, bytes.length);
                        candidates.add(new PhotoCandidate(candidates.size(), fileName, bytes, null));
                    } catch (IllegalArgumentException e) {
                        candidates.add(new PhotoCandidate(candidates.size(), fileName, null, e.getMessage() + "（" + fileName + "）"));
                    }
                }
            } catch (IllegalArgumentException e) {
                throw e;
            } catch (IOException e) {
                throw new IllegalArgumentException("照片压缩包无法解析，请确认是有效的 .zip 文件");
            }
        }

        Map<String, List<PhotoCandidate>> byFileName = new LinkedHashMap<>();
        Map<String, List<PhotoCandidate>> byStem = new LinkedHashMap<>();
        for (PhotoCandidate candidate : candidates) {
            String lowerName = candidate.displayName().toLowerCase(Locale.ROOT);
            byFileName.computeIfAbsent(lowerName, k -> new ArrayList<>()).add(candidate);
            String stem = stripExtension(lowerName);
            if (!stem.isEmpty()) {
                byStem.computeIfAbsent(stem, k -> new ArrayList<>()).add(candidate);
            }
        }
        return new PhotoIndex(candidates, byFileName, byStem, new HashSet<>());
    }

    static String extractSafeFileName(String rawPath) {
        if (!StringUtils.hasText(rawPath)) {
            return null;
        }
        String normalized = rawPath.replace('\\', '/').trim();
        String[] segments = normalized.split("/");
        String last = null;
        for (String segment : segments) {
            if (segment.isEmpty()) {
                continue;
            }
            if ("..".equals(segment) || "__MACOSX".equalsIgnoreCase(segment)) {
                return null;
            }
            last = segment;
        }
        if (last == null || last.startsWith(".")) {
            return null;
        }
        String lower = last.toLowerCase(Locale.ROOT);
        if ("thumbs.db".equals(lower) || "desktop.ini".equals(lower)) {
            return null;
        }
        return last;
    }

    private static String stripExtension(String fileName) {
        int dot = fileName.lastIndexOf('.');
        return dot > 0 ? fileName.substring(0, dot) : fileName;
    }

    static String decodeCsvBytes(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return "";
        }
        int offset = 0;
        boolean hasUtf8Bom = bytes.length >= 3
                && (bytes[0] & 0xFF) == 0xEF
                && (bytes[1] & 0xFF) == 0xBB
                && (bytes[2] & 0xFF) == 0xBF;
        if (hasUtf8Bom) {
            offset = 3;
        }
        String text;
        if (hasUtf8Bom) {
            text = new String(bytes, offset, bytes.length - offset, StandardCharsets.UTF_8);
        } else {
            try {
                CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                        .onMalformedInput(CodingErrorAction.REPORT)
                        .onUnmappableCharacter(CodingErrorAction.REPORT);
                text = decoder.decode(ByteBuffer.wrap(bytes, offset, bytes.length - offset)).toString();
            } catch (CharacterCodingException ex) {
                CharsetDecoder gbDecoder = GB18030.newDecoder()
                        .onMalformedInput(CodingErrorAction.REPLACE)
                        .onUnmappableCharacter(CodingErrorAction.REPLACE);
                try {
                    text = gbDecoder.decode(ByteBuffer.wrap(bytes, offset, bytes.length - offset)).toString();
                } catch (CharacterCodingException impossible) {
                    text = new String(bytes, offset, bytes.length - offset, GB18030);
                }
            }
        }
        if (text.startsWith("\uFEFF")) {
            text = text.substring(1);
        }
        return text;
    }

    static List<CsvRecord> parseCsvRecords(String text) {
        List<CsvRecord> records = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return records;
        }
        List<String> currentFields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        boolean atFieldStart = true;
        int currentLine = 1;
        int recordStartLine = 1;

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < text.length() && text.charAt(i + 1) == '"') {
                        field.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else if (ch == '\r') {
                    if (i + 1 < text.length() && text.charAt(i + 1) == '\n') {
                        i++;
                    }
                    currentLine++;
                    field.append('\n');
                } else if (ch == '\n') {
                    currentLine++;
                    field.append('\n');
                } else {
                    field.append(ch);
                }
            } else {
                if (atFieldStart && currentFields.isEmpty() && field.length() == 0) {
                    recordStartLine = currentLine;
                }
                if (ch == '"' && atFieldStart && field.length() == 0) {
                    inQuotes = true;
                    atFieldStart = false;
                } else if (ch == ',') {
                    currentFields.add(cleanCell(field.toString()));
                    field.setLength(0);
                    atFieldStart = true;
                } else if (ch == '\r' || ch == '\n') {
                    if (ch == '\r' && i + 1 < text.length() && text.charAt(i + 1) == '\n') {
                        i++;
                    }
                    currentLine++;
                    currentFields.add(cleanCell(field.toString()));
                    field.setLength(0);
                    if (!isBlankRow(currentFields)) {
                        records.add(new CsvRecord(recordStartLine, List.copyOf(currentFields)));
                    }
                    currentFields.clear();
                    atFieldStart = true;
                } else {
                    atFieldStart = false;
                    field.append(ch);
                }
            }
        }

        if (field.length() > 0 || !currentFields.isEmpty()) {
            currentFields.add(cleanCell(field.toString()));
            if (!isBlankRow(currentFields)) {
                records.add(new CsvRecord(recordStartLine, List.copyOf(currentFields)));
            }
        }
        return records;
    }

    private static boolean isBlankRow(List<String> fields) {
        for (String value : fields) {
            if (value != null && !value.isBlank()) {
                return false;
            }
        }
        return true;
    }

    private static String cleanCell(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.trim();
        if (s.length() >= 3 && s.startsWith("=\"") && s.endsWith("\"")) {
            s = s.substring(2, s.length() - 1).trim();
        }
        return s;
    }

    private static String normalizeHeader(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.replace("\uFEFF", "")
                .replace("（必填）", "")
                .replace("(必填)", "")
                .replace("（选填）", "")
                .replace("(选填)", "")
                .replace("*", "")
                .replace("＊", "")
                .replaceAll("[\\s\\u3000]+", "")
                .toLowerCase(Locale.ROOT);
    }

    private static ColumnMapping parseHeaders(List<String> headers) {
        int oucIdIdx = -1;
        int fullNameIdx = -1;
        int departmentsIdx = -1;
        int roleIdx = -1;
        int phoneIdx = -1;
        int emailIdx = -1;
        int activeIdx = -1;
        int photoIdx = -1;

        for (int i = 0; i < headers.size(); i++) {
            String h = normalizeHeader(headers.get(i));
            switch (h) {
                case "学工号", "学号", "工号", "oucid", "ouc_id", "studentid", "staffid" -> {
                    if (oucIdIdx < 0) oucIdIdx = i;
                }
                case "姓名", "真实姓名", "用户姓名", "fullname", "full_name", "name" -> {
                    if (fullNameIdx < 0) fullNameIdx = i;
                }
                case "部门", "所属部门", "部门名称", "部门编码", "department", "departments", "dept" -> {
                    if (departmentsIdx < 0) departmentsIdx = i;
                }
                case "角色", "系统角色", "权限角色", "role" -> {
                    if (roleIdx < 0) roleIdx = i;
                }
                case "电话", "手机号", "手机", "联系电话", "phone", "mobile" -> {
                    if (phoneIdx < 0) phoneIdx = i;
                }
                case "邮箱", "电子邮箱", "联系邮箱", "email", "mail" -> {
                    if (emailIdx < 0) emailIdx = i;
                }
                case "状态", "启用状态", "账号状态", "active", "enabled", "status" -> {
                    if (activeIdx < 0) activeIdx = i;
                }
                case "照片", "照片文件名", "头像", "人脸照片", "photo", "avatar", "image" -> {
                    if (photoIdx < 0) photoIdx = i;
                }
                default -> {
                    // 忽略未知列（如导出重导时附带的“失败原因”列）
                }
            }
        }
        if (oucIdIdx < 0 || fullNameIdx < 0) {
            throw new IllegalArgumentException("CSV 表头必须包含“学工号”和“姓名”列");
        }
        return new ColumnMapping(oucIdIdx, fullNameIdx, departmentsIdx, roleIdx, phoneIdx, emailIdx, activeIdx, photoIdx);
    }

    private static String csvEscape(String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuotes = value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r");
        if (!needsQuotes) {
            return value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    record CsvRecord(int rowNumber, List<String> fields) {
    }

    private record ColumnMapping(
            int oucIdIdx,
            int fullNameIdx,
            int departmentsIdx,
            int roleIdx,
            int phoneIdx,
            int emailIdx,
            int activeIdx,
            int photoIdx) {
    }

    private record DeptSnapshot(Long id, String deptCode, String deptName, String fullPath, boolean enabled) {
    }

    private record DepartmentIndex(
            Map<Long, DeptSnapshot> byId,
            Map<String, DeptSnapshot> byCode,
            Map<String, DeptSnapshot> byNormalizedPath,
            Map<String, List<DeptSnapshot>> byName) {
    }

    private record PhotoCandidate(int index, String displayName, byte[] bytes, String error) {
    }

    private record PhotoResolution(PhotoCandidate candidate, List<PhotoCandidate> touched, String error) {
        static final PhotoResolution NONE = new PhotoResolution(null, List.of(), null);
    }

    private static final class PhotoIndex {
        private final List<PhotoCandidate> candidates;
        private final Map<String, List<PhotoCandidate>> byFileName;
        private final Map<String, List<PhotoCandidate>> byStem;
        private final Set<Integer> touchedIndices;

        private PhotoIndex(
                List<PhotoCandidate> candidates,
                Map<String, List<PhotoCandidate>> byFileName,
                Map<String, List<PhotoCandidate>> byStem,
                Set<Integer> touchedIndices) {
            this.candidates = candidates;
            this.byFileName = byFileName;
            this.byStem = byStem;
            this.touchedIndices = touchedIndices;
        }

        private PhotoResolution resolve(String oucId, String photoColumnValue) {
            if (candidates.isEmpty() && !StringUtils.hasText(photoColumnValue)) {
                return PhotoResolution.NONE;
            }
            if (StringUtils.hasText(photoColumnValue)) {
                String safeRef = extractSafeFileName(photoColumnValue);
                if (safeRef == null) {
                    return new PhotoResolution(null, List.of(), "指定的照片文件名不合法：" + photoColumnValue);
                }
                String lowerRef = safeRef.toLowerCase(Locale.ROOT);
                List<PhotoCandidate> matched = byFileName.get(lowerRef);
                if (matched == null && !lowerRef.contains(".")) {
                    matched = byStem.get(lowerRef);
                }
                if (matched == null || matched.isEmpty()) {
                    return new PhotoResolution(null, List.of(), "未找到指定的照片文件：" + safeRef);
                }
                if (matched.size() > 1) {
                    return new PhotoResolution(null, matched, "存在多个同名照片文件：" + safeRef + "，请去重后再导入");
                }
                PhotoCandidate sole = matched.get(0);
                return new PhotoResolution(sole, matched, sole.error());
            }
            if (!StringUtils.hasText(oucId)) {
                return PhotoResolution.NONE;
            }
            List<PhotoCandidate> byOucId = byStem.get(oucId.trim().toLowerCase(Locale.ROOT));
            if (byOucId == null || byOucId.isEmpty()) {
                return PhotoResolution.NONE;
            }
            if (byOucId.size() > 1) {
                return new PhotoResolution(null, byOucId, "该学工号对应多张同名照片，请仅保留一张");
            }
            PhotoCandidate sole = byOucId.get(0);
            return new PhotoResolution(sole, byOucId, sole.error());
        }

        private void markTouched(PhotoResolution resolution) {
            if (resolution == null || resolution.touched() == null) {
                return;
            }
            for (PhotoCandidate candidate : resolution.touched()) {
                touchedIndices.add(candidate.index());
            }
        }

        private List<String> unmatchedDisplayNames() {
            Set<String> names = new LinkedHashSet<>();
            for (PhotoCandidate candidate : candidates) {
                if (!touchedIndices.contains(candidate.index())) {
                    names.add(candidate.displayName());
                }
            }
            return List.copyOf(names);
        }
    }

    private record TxOutcome(RowStatus status, Long userId, String message) {
    }
}
