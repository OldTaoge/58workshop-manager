package club.itstudio.manager.service;

import club.itstudio.manager.dto.BatchPreprovisionResultDto;
import club.itstudio.manager.dto.BatchPreprovisionResultDto.RowStatus;
import club.itstudio.manager.entity.Department;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.entity.UserRole;
import club.itstudio.manager.repository.DepartmentRepository;
import club.itstudio.manager.repository.UserRepository;
import club.itstudio.manager.security.AccountIdentity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
}, showSql = false)
@Import({UserBatchImportService.class, DirectoryMutationLock.class})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class UserBatchImportServiceTest {

    @TempDir
    static Path tempUploadDir;

    @DynamicPropertySource
    static void registerUploadPath(DynamicPropertyRegistry registry) {
        registry.add("app.upload.path", () -> tempUploadDir.toAbsolutePath().toString());
    }

    @Autowired
    UserRepository users;

    @Autowired
    DepartmentRepository departments;

    @Autowired
    UserBatchImportService service;

    @Autowired
    PlatformTransactionManager txManager;

    @MockBean
    DirectorySyncService directorySync;

    @MockBean
    PasswordEncoder passwordEncoder;

    private static final byte[] MINIMAL_PNG = new byte[]{
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
            0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52
    };
    private static final byte[] MINIMAL_JPG = new byte[]{
            (byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0x00, 0x10
    };

    private Department rootDept;
    private Department devDept;
    private Department disabledDept;

    @BeforeEach
    void setUp() {
        when(passwordEncoder.encode(anyString())).thenReturn("encoded-placeholder");
        cleanStorage();

        User admin = new User();
        admin.setUsername("batch-admin");
        admin.setFullName("Batch Admin");
        admin.setPassword("hash");
        admin.setRole(UserRole.SYSTEM_ADMIN);
        admin.setActive(true);
        users.save(admin);

        rootDept = new Department();
        rootDept.setDeptCode("ROOT");
        rootDept.setDeptName("总工坊");
        rootDept.setLevel(1);
        rootDept.setActive(true);
        rootDept = departments.save(rootDept);

        devDept = new Department();
        devDept.setDeptCode("DEV");
        devDept.setDeptName("研发组");
        devDept.setParentDepartment(rootDept);
        devDept.setLevel(2);
        devDept.setActive(true);
        devDept = departments.save(devDept);

        disabledDept = new Department();
        disabledDept.setDeptCode("OLD");
        disabledDept.setDeptName("已停用部门");
        disabledDept.setLevel(1);
        disabledDept.setActive(false);
        disabledDept = departments.save(disabledDept);
    }

    @AfterEach
    void tearDown() {
        users.deleteAll();
        departments.deleteAll();
        cleanStorage();
    }

    private void cleanStorage() {
        Path avatars = tempUploadDir.resolve("avatars");
        if (Files.exists(avatars)) {
            try (var stream = Files.list(avatars)) {
                stream.forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException ignored) {
                    }
                });
            } catch (IOException ignored) {
            }
        }
    }

    private List<Long> departmentIdsOf(String oucId) {
        return new TransactionTemplate(txManager).execute(status ->
                users.findByOucId(oucId).orElseThrow().getDepartments().stream()
                        .map(Department::getId)
                        .toList());
    }

    @Test
    void mixedBatchCreatesValidRowsAndSkipsOrFailsIndependently() {
        User existing = new User();
        existing.setUsername("20260001");
        existing.setOucId("20260001");
        existing.setFullName("原有用户");
        existing.setPassword("keep-hash");
        existing.setRole(UserRole.RESERVATION_USER);
        existing.setAuthProvider(AccountIdentity.OIDC_PENDING);
        existing.setAvatarUrl("/api/uploads/avatars/keep.jpg");
        existing.setAvatarSource("LOCAL");
        existing.setActive(true);
        users.save(existing);

        String csvContent = "\uFEFF学工号（必填）,姓名*,部门,角色,电话,邮箱,状态,失败原因\r\n"
                + "=\"20260002\",李四,\"总工坊 / 研发组\",预约与使用管理员,13800000002,li@example.com,启用,上次失败说明\r\n"
                + "\r\n"
                + "20260001,尝试覆盖,DEV,系统管理员,13900000000,x@example.com,启用,\r\n"
                + "20260002,重复李四,,,,,\r\n"
                + "2.026E+07,科学计数,,,,,\r\n"
                + "20260003, ,DEV,,,valid@example.com,启用,\r\n"
                + "20260004,邮箱错,,,,bad-email,启用,\r\n"
                + "20260005,停用部,OLD,,,a@example.com,启用,\r\n"
                + "20260006,王五,,,,,停用,\r\n";

        MockMultipartFile csvFile = new MockMultipartFile(
                "csv", "users.csv", "text/csv", csvContent.getBytes(StandardCharsets.UTF_8));

        BatchPreprovisionResultDto result = service.importPreprovisionedUsers(
                csvFile, null, null, UserRole.RESERVATION_USER, List.of(rootDept.getId()));

        assertThat(result.totalRows()).isEqualTo(8);
        assertThat(result.createdCount()).isEqualTo(2);
        assertThat(result.skippedCount()).isEqualTo(2);
        assertThat(result.failedCount()).isEqualTo(4);
        assertThat(result.photoUploadedCount()).isEqualTo(0);

        assertThat(result.rows().get(0).status()).isEqualTo(RowStatus.CREATED);
        assertThat(result.rows().get(0).oucId()).isEqualTo("20260002");
        assertThat(result.rows().get(1).status()).isEqualTo(RowStatus.SKIPPED);
        assertThat(result.rows().get(1).message()).contains("学工号已存在");
        assertThat(result.rows().get(2).status()).isEqualTo(RowStatus.SKIPPED);
        assertThat(result.rows().get(2).message()).contains("第 2 行");
        assertThat(result.rows().get(3).status()).isEqualTo(RowStatus.FAILED);
        assertThat(result.rows().get(3).message()).contains("科学计数法");
        assertThat(result.rows().get(4).status()).isEqualTo(RowStatus.FAILED);
        assertThat(result.rows().get(4).message()).contains("姓名");
        assertThat(result.rows().get(5).status()).isEqualTo(RowStatus.FAILED);
        assertThat(result.rows().get(5).message()).contains("邮箱");
        assertThat(result.rows().get(6).status()).isEqualTo(RowStatus.FAILED);
        assertThat(result.rows().get(6).message()).contains("停用");
        assertThat(result.rows().get(7).status()).isEqualTo(RowStatus.CREATED);

        User savedLi = users.findByOucId("20260002").orElseThrow();
        assertThat(savedLi.getAuthProvider()).isEqualTo(AccountIdentity.OIDC_PENDING);
        assertThat(savedLi.getUsername()).isEqualTo("20260002");
        assertThat(savedLi.getRole()).isEqualTo(UserRole.RESERVATION_MANAGER);
        assertThat(savedLi.getActive()).isTrue();
        assertThat(departmentIdsOf("20260002"))
                .containsExactlyInAnyOrder(rootDept.getId(), devDept.getId());

        User savedWang = users.findByOucId("20260006").orElseThrow();
        assertThat(savedWang.getRole()).isEqualTo(UserRole.RESERVATION_USER);
        assertThat(savedWang.getActive()).isFalse();
        assertThat(departmentIdsOf("20260006"))
                .containsExactly(rootDept.getId());

        User untouched = users.findByOucId("20260001").orElseThrow();
        assertThat(untouched.getFullName()).isEqualTo("原有用户");
        assertThat(untouched.getRole()).isEqualTo(UserRole.RESERVATION_USER);
        assertThat(untouched.getAvatarUrl()).isEqualTo("/api/uploads/avatars/keep.jpg");

        verify(directorySync, atLeastOnce()).usersChanged(anySet(), anySet());
    }

    @Test
    void photosAndZipMatchByOucIdAndExplicitColumnWithoutLeavingOrphansOnFailure() throws Exception {
        String csvContent = "学工号,姓名,照片\n"
                + "20260010,压缩包同学,\n"
                + "20260011,指定名同学,custom_photo.jpg\n"
                + "20260012,坏图同学,\n";
        MockMultipartFile csvFile = new MockMultipartFile(
                "csv", "photos.csv", "text/csv", csvContent.getBytes(StandardCharsets.UTF_8));

        MockMultipartFile customPhoto = new MockMultipartFile(
                "photos", "custom_photo.jpg", "image/jpeg", MINIMAL_JPG);

        ByteArrayOutputStream zipOut = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(zipOut, Charset.forName("GB18030"))) {
            zos.putNextEntry(new ZipEntry("学院照片/20260010.png"));
            zos.write(MINIMAL_PNG);
            zos.closeEntry();

            zos.putNextEntry(new ZipEntry("__MACOSX/._20260010.png"));
            zos.write(new byte[]{1, 2, 3, 4});
            zos.closeEntry();

            zos.putNextEntry(new ZipEntry("子目录/.DS_Store"));
            zos.write(new byte[]{5, 6});
            zos.closeEntry();

            zos.putNextEntry(new ZipEntry("20260012.png"));
            zos.write("not-an-image".getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();

            zos.putNextEntry(new ZipEntry("unmatched_student.jpg"));
            zos.write(MINIMAL_JPG);
            zos.closeEntry();
        }
        MockMultipartFile zipFile = new MockMultipartFile(
                "photosZip", "faces.zip", "application/zip", zipOut.toByteArray());

        BatchPreprovisionResultDto result = service.importPreprovisionedUsers(
                csvFile, List.of(customPhoto), zipFile, UserRole.RESERVATION_USER, null);

        assertThat(result.createdCount()).isEqualTo(2);
        assertThat(result.failedCount()).isEqualTo(1);
        assertThat(result.photoUploadedCount()).isEqualTo(2);
        assertThat(result.unmatchedPhotos()).containsExactly("unmatched_student.jpg");

        User u10 = users.findByOucId("20260010").orElseThrow();
        assertThat(u10.getAvatarSource()).isEqualTo("LOCAL");
        assertThat(u10.getAvatarUrl()).startsWith("/api/uploads/avatars/").endsWith(".png");

        User u11 = users.findByOucId("20260011").orElseThrow();
        assertThat(u11.getAvatarSource()).isEqualTo("LOCAL");
        assertThat(u11.getAvatarUrl()).startsWith("/api/uploads/avatars/").endsWith(".jpg");

        assertThat(users.findByOucId("20260012")).isEmpty();
        assertThat(result.rows().get(2).status()).isEqualTo(RowStatus.FAILED);
        assertThat(result.rows().get(2).message()).contains("JPG、PNG、GIF 或 WebP");

        List<Path> storedFiles;
        try (var stream = Files.list(tempUploadDir.resolve("avatars"))) {
            storedFiles = stream.toList();
        }
        assertThat(storedFiles).hasSize(2);
    }

    @Test
    void gb18030CsvAndTemplateRoundTripWork() {
        byte[] templateBytes = service.buildCsvTemplate();
        assertThat(templateBytes[0]).isEqualTo((byte) 0xEF);
        assertThat(templateBytes[1]).isEqualTo((byte) 0xBB);
        assertThat(templateBytes[2]).isEqualTo((byte) 0xBF);
        String templateText = UserBatchImportService.decodeCsvBytes(templateBytes);
        assertThat(templateText).startsWith("学工号,姓名,部门,角色,电话,邮箱,状态\r\n");
        assertThat(templateText).contains("ROOT");

        Charset gb18030 = Charset.forName("GB18030");
        String gbCsv = "学工号,姓名,部门,角色,电话,邮箱,状态\r\n"
                + "20260099,陈晓明,研发组,预约使用用户,13800138099,chen@example.com,启用\r\n";
        MockMultipartFile csvFile = new MockMultipartFile(
                "csv", "gbk.csv", "text/csv", gbCsv.getBytes(gb18030));

        BatchPreprovisionResultDto result = service.importPreprovisionedUsers(
                csvFile, null, null, null, null);
        assertThat(result.createdCount()).isEqualTo(1);
        User saved = users.findByOucId("20260099").orElseThrow();
        assertThat(saved.getFullName()).isEqualTo("陈晓明");
        assertThat(departmentIdsOf("20260099")).containsExactly(devDept.getId());
    }
}
