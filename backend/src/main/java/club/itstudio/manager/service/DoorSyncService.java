package club.itstudio.manager.service;

import club.itstudio.manager.entity.AccessControl;
import club.itstudio.manager.entity.DoorUserSyncRecord;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.repository.AccessControlRepository;
import club.itstudio.manager.repository.DoorUserSyncRecordRepository;
import club.itstudio.manager.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 门禁同步服务
 * 负责细粒度的用户同步状态管理
 */
@Service
@Transactional(isolation = org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
public class DoorSyncService {

    private static final Logger logger = LoggerFactory.getLogger(DoorSyncService.class);

    @Autowired
    private AccessControlRepository accessControlRepository;

    @Autowired
    private DoorUserSyncRecordRepository syncRecordRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    @Lazy
    private AccessControlService accessControlService;

    @Autowired
    @Lazy
    private RoomReservationService roomReservationService;

    /**
     * 触发同步（为每个用户创建同步记录）
     */
    public void triggerSync(Long accessControlId) {
        AccessControl accessControl = accessControlRepository.findByIdForUpdate(accessControlId)
                .orElseThrow(() -> new RuntimeException("门禁设备不存在，ID：" + accessControlId));
        if (!accessControl.isAuthorizationDirty()) {
            accessControl.setAuthorizationRevision(accessControl.getAuthorizationRevision() + 1);
        }
        
        accessControl.setNeedSync(true);
        accessControlRepository.save(accessControl);
        
        // 获取所有允许的用户
        List<Map<String, Object>> allowedUsers = accessControlService.getAllowedUsers(accessControlId);
        
        // 获取现有的同步记录
        List<DoorUserSyncRecord> existingRecords = syncRecordRepository.findByAccessControlId(accessControlId);
        
        // 为每个用户创建或更新同步记录
        for (Map<String, Object> userInfo : allowedUsers) {
            Long userId = Long.valueOf(userInfo.get("id").toString());
            
            DoorUserSyncRecord record = existingRecords.stream()
                    .filter(r -> r.getUserId().equals(userId))
                    .findFirst()
                    .orElseGet(() -> {
                        DoorUserSyncRecord newRecord = new DoorUserSyncRecord();
                        newRecord.setAccessControl(accessControl);
                        User user = userRepository.findById(userId)
                                .orElseThrow(() -> new RuntimeException("用户不存在，ID：" + userId));
                        newRecord.setUser(user);
                        newRecord.setAccessControlId(accessControlId);
                        newRecord.setUserId(userId);
                        return newRecord;
                    });
            
            // 如果记录状态不是PENDING或FAILED，则重置为PENDING
            if (accessControl.isAuthorizationDirty()
                    || (!"PENDING".equals(record.getSyncStatus()) && !"FAILED".equals(record.getSyncStatus()))) {
                record.setSyncStatus("PENDING");
                record.setErrorMessage(null);
                record.setRetryCount(0);
            }
            
            record.setSyncRevision(accessControl.getAuthorizationRevision());
            record.setAuthorizationKey(authorizationKey(userInfo));
            record.setAuthorizationStart((LocalDateTime) userInfo.get("validFrom"));
            record.setAuthorizationEnd((LocalDateTime) userInfo.get("validUntil"));
            syncRecordRepository.save(record);
        }
        
        // 删除不再有权限的用户的同步记录
        Set<Long> currentUserIds = allowedUsers.stream()
                .map(u -> Long.valueOf(u.get("id").toString()))
                .collect(Collectors.toSet());
        
        List<DoorUserSyncRecord> toRemove = existingRecords.stream()
                .filter(r -> !currentUserIds.contains(r.getUserId()))
                .toList();
        
        for (DoorUserSyncRecord record : toRemove) {
            record.setSyncStatus("REMOVED");
            record.setSyncRevision(accessControl.getAuthorizationRevision());
            record.setErrorMessage(null);
            record.setRetryCount(0);
            syncRecordRepository.save(record);
        }
        accessControl.setAuthorizationDirty(false);
        accessControlRepository.save(accessControl);
        
        logger.info("已标记门禁需要同步: accessControlId={}, 用户数={}", accessControlId, allowedUsers.size());
    }

    /**
     * 获取待同步的任务列表（供Python服务调用）
     * Returns pending upserts and pending deletes for the middleware worker.
     */
    public List<Map<String, Object>> getPendingSyncTasks() {
        // The middleware polling cycle is also the clock for temporary reservation access.
        roomReservationService.refreshReservationStatuses();

        List<AccessControl> allControls = accessControlRepository.findAllForUpdate();
        allControls.forEach(this::clearLegacyAssociations);
        List<AccessControl> pendingControls = allControls.stream()
                .filter(ac -> Boolean.TRUE.equals(ac.getActive())
                        && ac.getIpAddress() != null 
                        && !ac.getIpAddress().isEmpty())
                .toList();

        List<Map<String, Object>> tasks = new ArrayList<>();
        for (AccessControl ac : pendingControls) {
            try {
                List<Map<String, Object>> desired = accessControlService.getAllowedUsers(ac.getId());
                List<DoorUserSyncRecord> existing = syncRecordRepository.findByAccessControlId(ac.getId());
                if (ac.isAuthorizationDirty() || rosterChanged(desired, existing)) triggerSync(ac.getId());
                if (!Boolean.TRUE.equals(ac.getNeedSync())) continue;
                // REMOVED records are delete operations and must remain visible until acknowledged.
                List<DoorUserSyncRecord> pendingRecords = syncRecordRepository.findByAccessControlId(ac.getId())
                        .stream()
                        .filter(this::requiresSync)
                        .toList();
                
                if (pendingRecords.isEmpty()) {
                    // 如果没有待同步的用户，检查是否所有用户都已同步完成
                    checkAndMarkComplete(ac.getId());
                    continue;
                }
                
                // 构建任务信息
                Map<String, Object> task = new HashMap<>();
                task.put("accessControlId", ac.getId());
                task.put("accessCode", ac.getAccessCode());
                task.put("accessName", ac.getAccessName());
                task.put("ipAddress", ac.getIpAddress());
                task.put("location", ac.getLocation());
                
                // 构建用户列表（包含同步记录ID）
                List<Map<String, Object>> userList = pendingRecords.stream()
                        .map(record -> {
                            Map<String, Object> userData = new HashMap<>();
                            userData.put("syncRecordId", record.getId());
                            userData.put("syncRevision", record.getSyncRevision());
                            userData.put("id", record.getUserId());
                            // Hikvision controllers commonly reject email
                            // addresses and other punctuation in employeeNo.
                            // Use the stable numeric application user ID as
                            // the device employee number; keep username for
                            // display and backend identity purposes.
                            userData.put("employeeNo", String.valueOf(record.getUserId()));
                            userData.put("username", record.getUser().getUsername());
                            userData.put("fullName", record.getUser().getFullName());
                            userData.put("active", record.getUser().getActive());
                            // The middleware uses this URL to enroll the
                            // user's face after the device user is upserted.
                            // It is intentionally omitted for users without
                            // an avatar, preserving user-only synchronization.
                            userData.put("avatarUrl", record.getUser().getAvatarUrl());
                            userData.put("valid", Map.of("enable", true, "timeType", "local",
                                    "beginTime", deviceTime(record.getAuthorizationStart(), "2020-01-01T00:00:00"),
                                    "endTime", deviceTime(record.getAuthorizationEnd(), "2036-12-31T23:59:59")));
                            userData.put("operation", "REMOVED".equals(record.getSyncStatus()) ? "DELETE" : "UPSERT");
                            userData.put("syncStatus", record.getSyncStatus());
                            userData.put("retryCount", record.getRetryCount());
                            return userData;
                        })
                        .toList();
                
                task.put("users", userList);
                tasks.add(task);
            } catch (Exception e) {
                logger.error("构建同步任务失败: accessControlId={}", ac.getId(), e);
            }
        }
        
        return tasks;
    }

    /** Clear ambiguous associations atomically with durable device revocation targets. */
    public int clearUnknownUserLinks() {
        int cleared = 0;
        for (AccessControl control : accessControlRepository.findAllForUpdate()) {
            cleared += control.getAllowedUsers().size();
            clearLegacyAssociations(control);
        }
        if (cleared > 0) logger.info("已清理 {} 条来源不明的旧门禁关联，并保留设备同步目标", cleared);
        return cleared;
    }

    private void clearLegacyAssociations(AccessControl control) {
        if (control.getAuthorizationModelVersion() >= 2 && control.getAllowedUsers().isEmpty()) return;
        List<DoorUserSyncRecord> existing = new ArrayList<>(syncRecordRepository.findByAccessControlId(control.getId()));
        Set<Long> effective = accessControlService.getAllowedUsers(control.getId()).stream()
                .map(person -> Long.valueOf(person.get("id").toString())).collect(Collectors.toSet());
        long revision = control.getAuthorizationRevision() + 1;
        for (User user : control.getAllowedUsers()) {
            DoorUserSyncRecord record = existing.stream().filter(r -> user.getId().equals(r.getUserId())).findFirst().orElseGet(() -> {
                DoorUserSyncRecord created = new DoorUserSyncRecord(); created.setAccessControl(control); created.setAccessControlId(control.getId());
                created.setUser(user); created.setUserId(user.getId()); return created;
            });
            if (!effective.contains(user.getId())) { record.setSyncStatus("REMOVED"); record.setErrorMessage(null); record.setRetryCount(0); }
            record.setSyncRevision(revision); syncRecordRepository.save(record);
        }
        control.getAllowedUsers().clear();
        control.setAuthorizationModelVersion(2); control.setAuthorizationDirty(true); control.setNeedSync(true);
        control.setAuthorizationRevision(revision); accessControlRepository.save(control);
    }

    private boolean rosterChanged(List<Map<String, Object>> desired, List<DoorUserSyncRecord> records) {
        Map<Long, String> wanted = new HashMap<>(); desired.forEach(p -> wanted.put(Long.valueOf(p.get("id").toString()), authorizationKey(p)));
        for (DoorUserSyncRecord record : records) {
            String key = wanted.remove(record.getUserId());
            if (key == null) { if (!"REMOVED".equals(record.getSyncStatus())) return true; }
            else if ("REMOVED".equals(record.getSyncStatus()) || !key.equals(record.getAuthorizationKey())) return true;
        }
        return !wanted.isEmpty();
    }

    private String authorizationKey(Map<String, Object> person) {
        String payload = List.of("id", "username", "fullName", "avatarUrl", "validFrom", "validUntil").stream()
                .map(key -> java.util.Objects.toString(person.get(key), "")).map(value -> value.length() + ":" + value).collect(Collectors.joining());
        try { return java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256")
                .digest(payload.getBytes(java.nio.charset.StandardCharsets.UTF_8))); }
        catch (java.security.NoSuchAlgorithmException impossible) { throw new IllegalStateException(impossible); }
    }

    private String deviceTime(LocalDateTime value, String fallback) {
        return value == null ? fallback : value.withNano(0).format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    /**
     * 供门禁 worker 获取需要采集开门事件的设备。
     * 以数据库中的最大事件时间作为游标，避免只依赖服务端字段时漏采。
     */
    public List<Map<String, Object>> getEventCollectionTargets() {
        return accessControlRepository.findAll().stream()
                .filter(ac -> Boolean.TRUE.equals(ac.getActive())
                        && ac.getIpAddress() != null
                        && !ac.getIpAddress().isBlank())
                .map(ac -> {
                    Map<String, Object> target = new HashMap<>();
                    target.put("accessControlId", ac.getId());
                    target.put("accessCode", ac.getAccessCode());
                    target.put("accessName", ac.getAccessName());
                    target.put("ipAddress", ac.getIpAddress());
                    target.put("location", ac.getLocation());
                    target.put("lastEventTime", ac.getLastEventTime());
                    return target;
                })
                .toList();
    }

    /**
     * 回写某设备的事件采集水位。
     */
    public void updateEventCursor(Long accessControlId, LocalDateTime lastEventTime) {
        AccessControl accessControl = accessControlRepository.findById(accessControlId)
                .orElseThrow(() -> new RuntimeException("门禁设备不存在，ID：" + accessControlId));
        if (lastEventTime != null
                && (accessControl.getLastEventTime() == null
                || accessControl.getLastEventTime().isBefore(lastEventTime))) {
            accessControl.setLastEventTime(lastEventTime);
            accessControlRepository.save(accessControl);
        }
    }

    /**
     * 上报单个用户的同步结果
     */
    public void reportUserSyncResult(Long syncRecordId, boolean success, String errorMessage, Long revision) {
        Long controlId = syncRecordRepository.findControlId(syncRecordId).orElse(null);
        if (controlId == null) return; // Duplicate result after an acknowledged deletion.
        AccessControl control = accessControlRepository.findByIdForUpdate(controlId).orElseThrow();
        DoorUserSyncRecord record = syncRecordRepository.findById(syncRecordId).orElseThrow();
        if (control.isAuthorizationDirty() || (revision == null ? record.getSyncRevision() != 0 : record.getSyncRevision() != revision)) {
            logger.info("忽略过期的门禁同步回执: recordId={}, revision={}", syncRecordId, revision);
            return;
        }
        
        Long accessControlId = record.getAccessControlId();
        boolean deleteOperation = "REMOVED".equals(record.getSyncStatus());

        if (success && deleteOperation) {
            syncRecordRepository.delete(record);
        } else if (success) {
            record.setSyncStatus("SUCCESS");
            record.setErrorMessage(null);
            record.setLastSyncTime(LocalDateTime.now());
            record.setRetryCount(0);
            syncRecordRepository.save(record);
        } else {
            // Keep a failed deletion as REMOVED so the next task still carries operation=DELETE.
            if (!deleteOperation) {
                record.setSyncStatus("FAILED");
            }
            record.setErrorMessage(errorMessage);
            record.setRetryCount(record.getRetryCount() + 1);
            syncRecordRepository.save(record);
        }
        
        // 检查该门禁的所有用户是否都已同步完成
        checkAndMarkComplete(accessControlId);
        
        logger.info("用户同步结果已上报: syncRecordId={}, success={}", syncRecordId, success);
    }

    /**
     * 检查并标记门禁同步完成
     */
    private void checkAndMarkComplete(Long accessControlId) {
        AccessControl accessControl = accessControlRepository.findByIdForUpdate(accessControlId)
                .orElseThrow(() -> new RuntimeException("门禁设备不存在，ID：" + accessControlId));
        List<DoorUserSyncRecord> allRecords = syncRecordRepository.findByAccessControlId(accessControlId);
        
        // 检查是否还有待同步的用户
        boolean hasPending = allRecords.stream()
                .anyMatch(this::requiresSync);
        
        if (!hasPending && !accessControl.isAuthorizationDirty()) {
            
            accessControl.setNeedSync(false);
            accessControl.setLastSyncTime(LocalDateTime.now());
            accessControlRepository.save(accessControl);
            
            logger.info("门禁所有用户已同步完成: accessControlId={}", accessControlId);
        }
    }

    /**
     * 标记同步完成（保留兼容性，供Python服务调用）
     */
    public void markSyncComplete(Long accessControlId) {
        AccessControl control = accessControlRepository.findByIdForUpdate(accessControlId).orElseThrow();
        if (control.isAuthorizationDirty() || control.getAuthorizationRevision() != 0) {
            throw new IllegalArgumentException("此任务需要按用户携带同步版本上报结果，不能批量标记完成");
        }
        // Compatibility endpoint: mark pending upserts as successful and clear pending deletes.
        List<DoorUserSyncRecord> pendingRecords = syncRecordRepository.findByAccessControlIdAndSyncStatus(
                accessControlId, "PENDING");
        
        for (DoorUserSyncRecord record : pendingRecords) {
            record.setSyncStatus("SUCCESS");
            record.setLastSyncTime(LocalDateTime.now());
            syncRecordRepository.save(record);
        }

        List<DoorUserSyncRecord> removedRecords = syncRecordRepository.findByAccessControlIdAndSyncStatus(
                accessControlId, "REMOVED");
        syncRecordRepository.deleteAll(removedRecords);
        
        checkAndMarkComplete(accessControlId);
    }

    /**
     * 获取门禁的用户同步状态统计
     */
    public Map<String, Object> getSyncStatus(Long accessControlId) {
        List<Object[]> statusCounts = syncRecordRepository.countByAccessControlIdGroupByStatus(accessControlId);
        
        Map<String, Long> statusMap = new HashMap<>();
        for (Object[] row : statusCounts) {
            statusMap.put((String) row[0], (Long) row[1]);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("total", statusMap.values().stream().mapToLong(Long::longValue).sum());
        result.put("pending", statusMap.getOrDefault("PENDING", 0L));
        result.put("syncing", statusMap.getOrDefault("SYNCING", 0L));
        result.put("success", statusMap.getOrDefault("SUCCESS", 0L));
        result.put("failed", statusMap.getOrDefault("FAILED", 0L));
        long failedDeletes = syncRecordRepository.findByAccessControlId(accessControlId).stream()
                .filter(r -> "REMOVED".equals(r.getSyncStatus()) && r.getErrorMessage() != null && !r.getErrorMessage().isBlank()).count();
        result.put("failed", statusMap.getOrDefault("FAILED", 0L) + failedDeletes);
        result.put("removed", statusMap.getOrDefault("REMOVED", 0L));
        AccessControl control = accessControlRepository.findById(accessControlId).orElseThrow();
        result.put("authorizationDirty", control.isAuthorizationDirty());
        result.put("needSync", control.getNeedSync());
        
        return result;
    }

    public List<Map<String, Object>> getDirectorySyncStatus() {
        return accessControlRepository.findAll().stream().map(control -> {
            Map<String, Object> result = new HashMap<>(getSyncStatus(control.getId()));
            result.put("id", control.getId());
            result.put("accessName", control.getAccessName());
            result.put("active", control.getActive());
            result.put("lastSyncTime", control.getLastSyncTime());
            return result;
        }).toList();
    }

    private boolean requiresSync(DoorUserSyncRecord record) {
        return "PENDING".equals(record.getSyncStatus())
                || "FAILED".equals(record.getSyncStatus())
                || "REMOVED".equals(record.getSyncStatus());
    }

    /**
     * 获取门禁的用户同步记录列表
     */
    public List<Map<String, Object>> getUserSyncRecords(Long accessControlId) {
        List<DoorUserSyncRecord> records = syncRecordRepository.findByAccessControlId(accessControlId);
        
        return records.stream()
                .map(record -> {
                    Map<String, Object> data = new HashMap<>();
                    data.put("id", record.getId());
                    data.put("userId", record.getUserId());
                    data.put("username", record.getUser().getUsername());
                    data.put("fullName", record.getUser().getFullName());
                    data.put("syncStatus", record.getSyncStatus());
                    data.put("errorMessage", record.getErrorMessage());
                    data.put("lastSyncTime", record.getLastSyncTime());
                    data.put("retryCount", record.getRetryCount());
                    return data;
                })
                .toList();
    }

    /**
     * 当门禁的用户权限发生变化时，标记需要同步
     */
    public void syncOnUserChange(Long accessControlId) {
        logger.info("门禁用户权限变化，标记需要同步: accessControlId={}", accessControlId);
        triggerSync(accessControlId);
    }
}
