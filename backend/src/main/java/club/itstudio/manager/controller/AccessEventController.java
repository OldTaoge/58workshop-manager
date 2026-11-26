package club.itstudio.manager.controller;

import club.itstudio.manager.dto.ApiResponse;
import club.itstudio.manager.entity.AccessEvent;
import club.itstudio.manager.service.AccessEventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/access-events")
@CrossOrigin
public class AccessEventController {

    @Autowired
    private AccessEventService accessEventService;

    /**
     * 接收门禁事件（由Python服务调用）
    */
    @PostMapping
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> receiveEvent(@RequestBody Map<String, Object> eventData) {
        try {
            return accessEventService.createEvent(eventData)
                    .map(event -> ResponseEntity.ok(ApiResponse.success("门禁事件已记录", event)))
                    .orElseGet(() -> ResponseEntity.ok(ApiResponse.success("门禁事件已存在，已忽略", null)));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("记录门禁事件失败: " + e.getMessage()));
        }
    }

    /**
     * 分页查询所有门禁事件
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'ROOM_MANAGER')")
    public ResponseEntity<?> getAllEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "eventTime") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir
    ) {
        Sort sort = sortDir.equalsIgnoreCase("ASC") 
                ? Sort.by(sortBy).ascending() 
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<AccessEvent> events = accessEventService.findAll(pageable);
        return ResponseEntity.ok(ApiResponse.success("获取门禁事件列表成功", events));
    }

    /**
     * 根据ID查询门禁事件
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'ROOM_MANAGER')")
    public ResponseEntity<?> getEventById(@PathVariable Long id) {
        AccessEvent event = accessEventService.findById(id);
        return ResponseEntity.ok(ApiResponse.success("获取门禁事件详情成功", event));
    }

    /**
     * 根据门禁ID查询事件
     */
    @GetMapping("/access-control/{accessControlId}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'ROOM_MANAGER')")
    public ResponseEntity<?> getEventsByAccessControl(
            @PathVariable Long accessControlId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("eventTime").descending());
        Page<AccessEvent> events = accessEventService.findByAccessControlId(accessControlId, pageable);
        return ResponseEntity.ok(ApiResponse.success("获取门禁事件列表成功", events));
    }

    /**
     * 根据员工编号查询事件
     */
    @GetMapping("/employee/{employeeNo}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'ROOM_MANAGER')")
    public ResponseEntity<?> getEventsByEmployee(
            @PathVariable String employeeNo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("eventTime").descending());
        Page<AccessEvent> events = accessEventService.findByEmployeeNo(employeeNo, pageable);
        return ResponseEntity.ok(ApiResponse.success("获取门禁事件列表成功", events));
    }

    /**
     * 根据系统用户查询开门口事件
     */
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'ROOM_MANAGER')")
    public ResponseEntity<?> getEventsByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("eventTime").descending());
        Page<AccessEvent> events = accessEventService.findByUserId(userId, pageable);
        return ResponseEntity.ok(ApiResponse.success("获取门禁事件列表成功", events));
    }

    /**
     * 根据时间范围查询事件
     */
    @GetMapping("/time-range")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'ROOM_MANAGER')")
    public ResponseEntity<?> getEventsByTimeRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("eventTime").descending());
        Page<AccessEvent> events = accessEventService.findByTimeRange(startTime, endTime, pageable);
        return ResponseEntity.ok(ApiResponse.success("获取门禁事件列表成功", events));
    }

    /**
     * 根据门禁ID和时间范围查询事件
     */
    @GetMapping("/access-control/{accessControlId}/time-range")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'ROOM_MANAGER')")
    public ResponseEntity<?> getEventsByAccessControlAndTimeRange(
            @PathVariable Long accessControlId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("eventTime").descending());
        Page<AccessEvent> events = accessEventService.findByAccessControlIdAndTimeRange(
                accessControlId, startTime, endTime, pageable
        );
        return ResponseEntity.ok(ApiResponse.success("获取门禁事件列表成功", events));
    }

    /**
     * 根据事件类型查询
     */
    @GetMapping("/type/{eventType}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'ROOM_MANAGER')")
    public ResponseEntity<?> getEventsByType(
            @PathVariable String eventType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("eventTime").descending());
        Page<AccessEvent> events = accessEventService.findByEventType(eventType, pageable);
        return ResponseEntity.ok(ApiResponse.success("获取门禁事件列表成功", events));
    }

    /**
     * 获取事件统计信息
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'ROOM_MANAGER')")
    public ResponseEntity<?> getStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime
    ) {
        Map<String, Object> stats = accessEventService.getStatistics(startTime, endTime);
        return ResponseEntity.ok(ApiResponse.success("获取统计信息成功", stats));
    }
}

