package club.itstudio.manager.controller;

import club.itstudio.manager.dto.ApiResponse;
import club.itstudio.manager.service.DoorSyncService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/door-sync")
@CrossOrigin
public class DoorSyncController {

    @Autowired
    private DoorSyncService doorSyncService;

    @GetMapping("/directory-status")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> directoryStatus() {
        return ResponseEntity.ok(ApiResponse.success(doorSyncService.getDirectorySyncStatus()));
    }

    /**
     * Python服务调用：获取需要同步的门禁列表
     */
    @GetMapping("/pending")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> getPendingSyncTasks() {
        var tasks = doorSyncService.getPendingSyncTasks();
        return ResponseEntity.ok(ApiResponse.success("获取待同步任务成功", tasks));
    }

    /**
     * Python服务调用：获取需要采集开门事件的设备
     */
    @GetMapping("/event-targets")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> getEventTargets() {
        var targets = doorSyncService.getEventCollectionTargets();
        return ResponseEntity.ok(ApiResponse.success("获取事件采集设备成功", targets));
    }

    /**
     * Python服务调用：回写事件采集水位
     */
    @PostMapping("/event-cursor")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> updateEventCursor(@RequestBody Map<String, Object> data) {
        try {
            Long accessControlId = Long.valueOf(data.get("accessControlId").toString());
            Object value = data.get("lastEventTime");
            LocalDateTime lastEventTime = value == null || value.toString().isBlank()
                    ? null
                    : LocalDateTime.parse(value.toString());
            doorSyncService.updateEventCursor(accessControlId, lastEventTime);
            return ResponseEntity.ok(ApiResponse.success("事件采集水位已更新", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Python服务调用：上报单个用户的同步结果
     */
    @PostMapping("/user-result")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> reportUserSyncResult(@RequestBody Map<String, Object> data) {
        Long syncRecordId = Long.valueOf(data.get("syncRecordId").toString());
        Boolean success = Boolean.valueOf(data.get("success").toString());
        String errorMessage = (String) data.get("errorMessage");
        
        Long revision = data.get("syncRevision") == null ? null : Long.valueOf(data.get("syncRevision").toString());
        doorSyncService.reportUserSyncResult(syncRecordId, success, errorMessage, revision);
        return ResponseEntity.ok(ApiResponse.success("上报同步结果成功", null));
    }

    /**
     * Python服务调用：标记同步完成（保留兼容性）
     */
    @PostMapping("/complete/{accessControlId}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> markSyncComplete(@PathVariable Long accessControlId) {
        doorSyncService.markSyncComplete(accessControlId);
        return ResponseEntity.ok(ApiResponse.success("标记同步完成成功", null));
    }

    /**
     * 获取门禁的同步状态统计
     */
    @GetMapping("/status/{accessControlId}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> getSyncStatus(@PathVariable Long accessControlId) {
        var status = doorSyncService.getSyncStatus(accessControlId);
        return ResponseEntity.ok(ApiResponse.success("获取同步状态成功", status));
    }

    /**
     * 获取门禁的用户同步记录列表
     */
    @GetMapping("/records/{accessControlId}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> getUserSyncRecords(@PathVariable Long accessControlId) {
        var records = doorSyncService.getUserSyncRecords(accessControlId);
        return ResponseEntity.ok(ApiResponse.success("获取同步记录成功", records));
    }

    /**
     * 手动触发同步（标记需要同步）
     */
    @PostMapping("/trigger/{accessControlId}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> triggerSync(@PathVariable Long accessControlId) {
        doorSyncService.triggerSync(accessControlId);
        return ResponseEntity.ok(ApiResponse.success("已触发同步任务", null));
    }

    /**
     * 同步单个用户到指定门禁设备（保留兼容性，但改为标记需要同步）
     */
    @PostMapping("/user")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> syncUser(
            @RequestParam Long accessControlId,
            @RequestParam Long userId
    ) {
        doorSyncService.triggerSync(accessControlId);
        return ResponseEntity.ok(ApiResponse.success("已触发同步任务，将在后台处理", null));
    }

    /**
     * 批量同步用户到指定门禁设备（保留兼容性，但改为标记需要同步）
     */
    @PostMapping("/users")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> syncUsers(
            @RequestParam Long accessControlId,
            @RequestBody Set<Long> userIds
    ) {
        doorSyncService.triggerSync(accessControlId);
        return ResponseEntity.ok(ApiResponse.success("已触发同步任务，将在后台处理", null));
    }

    /**
     * 同步门禁的所有允许用户（保留兼容性，但改为标记需要同步）
     */
    @PostMapping("/all-users/{accessControlId}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> syncAllUsers(@PathVariable Long accessControlId) {
        doorSyncService.triggerSync(accessControlId);
        return ResponseEntity.ok(ApiResponse.success("已触发同步任务，将在后台处理", null));
    }

    /**
     * 从门禁设备移除用户（保留兼容性，但改为标记需要同步）
     */
    @DeleteMapping("/user")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> removeUser(
            @RequestParam Long accessControlId,
            @RequestParam String username
    ) {
        doorSyncService.triggerSync(accessControlId);
        return ResponseEntity.ok(ApiResponse.success("已触发同步任务，将在后台处理", null));
    }
}
