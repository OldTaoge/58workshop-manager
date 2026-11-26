package club.itstudio.manager.controller;

import club.itstudio.manager.dto.ApiResponse;
import club.itstudio.manager.entity.EquipmentUsageRecord;
import club.itstudio.manager.service.CurrentUserService;
import club.itstudio.manager.service.EquipmentUsageRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/usage-records")
public class EquipmentUsageRecordController {

    @Autowired
    private EquipmentUsageRecordService usageRecordService;

    @Autowired
    private CurrentUserService currentUserService;

    @GetMapping
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<ApiResponse<List<EquipmentUsageRecord>>> getAllUsageRecords(Authentication authentication) {
        var actor = currentUserService.requireCurrentUser(authentication);
        List<EquipmentUsageRecord> records = usageRecordService.getAllUsageRecords(
                actor, currentUserService.canManageReservations(actor));
        return ResponseEntity.ok(ApiResponse.success(records));
    }

    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<?> getUsagePage(@RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "20") int size,
                                          Authentication authentication) {
        var actor = currentUserService.requireCurrentUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(usageRecordService.getUsagePage(actor, currentUserService.canManageReservations(actor),
                org.springframework.data.domain.PageRequest.of(page, Math.min(size, 100), org.springframework.data.domain.Sort.by("startTime").descending()))));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<ApiResponse<EquipmentUsageRecord>> getUsageRecordById(@PathVariable Long id,
                                                                                  Authentication authentication) {
        var actor = currentUserService.requireCurrentUser(authentication);
        return usageRecordService.getUsageRecordById(id, actor, currentUserService.canManageReservations(actor))
                .map(record -> ResponseEntity.ok(ApiResponse.success(record)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("使用记录不存在")));
    }

    @GetMapping("/equipment/{equipmentId}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<ApiResponse<List<EquipmentUsageRecord>>> getUsageRecordsByEquipment(
            @PathVariable Long equipmentId, Authentication authentication) {
        try {
            var actor = currentUserService.requireCurrentUser(authentication);
            List<EquipmentUsageRecord> records = usageRecordService.getUsageRecordsByEquipment(
                    equipmentId, actor, currentUserService.canManageReservations(actor));
            return ResponseEntity.ok(ApiResponse.success(records));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<ApiResponse<List<EquipmentUsageRecord>>> getUsageRecordsByUser(
            @PathVariable Long userId, Authentication authentication) {
        var actor = currentUserService.requireCurrentUser(authentication);
        List<EquipmentUsageRecord> records = usageRecordService.getUsageRecordsByUser(
                userId, actor, currentUserService.canManageReservations(actor));
        return ResponseEntity.ok(ApiResponse.success(records));
    }

    @GetMapping("/department/{department}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<ApiResponse<List<EquipmentUsageRecord>>> getUsageRecordsByDepartment(
            @PathVariable String department, Authentication authentication) {
        var actor = currentUserService.requireCurrentUser(authentication);
        List<EquipmentUsageRecord> records = usageRecordService.getUsageRecordsByDepartment(
                department, actor, currentUserService.canManageReservations(actor));
        return ResponseEntity.ok(ApiResponse.success(records));
    }

    @GetMapping("/date-range")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<ApiResponse<List<EquipmentUsageRecord>>> getUsageRecordsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            Authentication authentication) {
        var actor = currentUserService.requireCurrentUser(authentication);
        List<EquipmentUsageRecord> records = usageRecordService.getUsageRecordsByDateRange(
                startDate, endDate, actor, currentUserService.canManageReservations(actor));
        return ResponseEntity.ok(ApiResponse.success(records));
    }

    @GetMapping("/equipment/{equipmentId}/active")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<ApiResponse<List<EquipmentUsageRecord>>> getActiveUsageRecords(
            @PathVariable Long equipmentId, Authentication authentication) {
        var actor = currentUserService.requireCurrentUser(authentication);
        List<EquipmentUsageRecord> records = usageRecordService.getActiveUsageRecords(
                equipmentId, actor, currentUserService.canManageReservations(actor));
        return ResponseEntity.ok(ApiResponse.success(records));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<ApiResponse<EquipmentUsageRecord>> createUsageRecord(
            @RequestBody EquipmentUsageRecord usageRecord, Authentication authentication) {
        try {
            var actor = currentUserService.requireCurrentUser(authentication);
            EquipmentUsageRecord createdRecord = usageRecordService.createUsageRecord(
                    usageRecord, actor, currentUserService.canManageReservations(actor));
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("使用记录创建成功", createdRecord));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<ApiResponse<EquipmentUsageRecord>> updateUsageRecord(
            @PathVariable Long id,
            @RequestBody EquipmentUsageRecord usageRecord, Authentication authentication) {
        try {
            var actor = currentUserService.requireCurrentUser(authentication);
            EquipmentUsageRecord updatedRecord = usageRecordService.updateUsageRecord(id, usageRecord, actor);
            return ResponseEntity.ok(ApiResponse.success("使用记录更新成功", updatedRecord));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<ApiResponse<EquipmentUsageRecord>> completeUsageRecord(
            @PathVariable Long id,
            @RequestParam(required = false) String usageNotes,
            @RequestParam(required = false) String issues,
            Authentication authentication) {
        try {
            var actor = currentUserService.requireCurrentUser(authentication);
            EquipmentUsageRecord record = usageRecordService.completeUsageRecord(
                    id, usageNotes, issues, actor, currentUserService.canManageReservations(actor));
            return ResponseEntity.ok(ApiResponse.success("使用记录已完成", record));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<ApiResponse<Void>> deleteUsageRecord(@PathVariable Long id, Authentication authentication) {
        try {
            usageRecordService.deleteUsageRecord(id, currentUserService.requireCurrentUser(authentication));
            return ResponseEntity.ok(ApiResponse.success("使用记录删除成功", null));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}
