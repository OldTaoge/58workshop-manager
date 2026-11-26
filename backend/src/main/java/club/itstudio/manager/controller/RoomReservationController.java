package club.itstudio.manager.controller;

import club.itstudio.manager.dto.ApiResponse;
import club.itstudio.manager.entity.RoomReservation;
import club.itstudio.manager.service.CurrentUserService;
import club.itstudio.manager.service.RoomReservationService;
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
@RequestMapping("/reservations")
public class RoomReservationController {

    @Autowired
    private RoomReservationService reservationService;

    @Autowired
    private CurrentUserService currentUserService;

    @GetMapping
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<ApiResponse<List<RoomReservation>>> getAllReservations(Authentication authentication) {
        var actor = currentUserService.requireCurrentUser(authentication);
        List<RoomReservation> reservations = reservationService.getAllReservations(
                actor, currentUserService.canManageReservations(actor));
        return ResponseEntity.ok(ApiResponse.success(reservations));
    }

    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<?> getReservationPage(@RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "20") int size,
                                                Authentication authentication) {
        var actor = currentUserService.requireCurrentUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(reservationService.getReservationPage(actor, currentUserService.canManageReservations(actor),
                org.springframework.data.domain.PageRequest.of(page, Math.min(size, 100), org.springframework.data.domain.Sort.by("startTime").ascending()))));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<ApiResponse<RoomReservation>> getReservationById(@PathVariable Long id,
                                                                             Authentication authentication) {
        var actor = currentUserService.requireCurrentUser(authentication);
        return reservationService.getReservationById(id, actor, currentUserService.canManageReservations(actor))
                .map(reservation -> ResponseEntity.ok(ApiResponse.success(reservation)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("预约记录不存在")));
    }

    @GetMapping("/room/{roomId}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<ApiResponse<List<RoomReservation>>> getReservationsByRoom(@PathVariable Long roomId,
                                                                                      Authentication authentication) {
        try {
            var actor = currentUserService.requireCurrentUser(authentication);
            List<RoomReservation> reservations = reservationService.getReservationsByRoom(
                    roomId, actor, currentUserService.canManageReservations(actor));
            return ResponseEntity.ok(ApiResponse.success(reservations));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<ApiResponse<List<RoomReservation>>> getReservationsByUser(@PathVariable Long userId,
                                                                                      Authentication authentication) {
        var actor = currentUserService.requireCurrentUser(authentication);
        List<RoomReservation> reservations = reservationService.getReservationsByUser(
                userId, actor, currentUserService.canManageReservations(actor));
        return ResponseEntity.ok(ApiResponse.success(reservations));
    }

    @GetMapping("/date-range")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<ApiResponse<List<RoomReservation>>> getReservationsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            Authentication authentication) {
        var actor = currentUserService.requireCurrentUser(authentication);
        List<RoomReservation> reservations = reservationService.getReservationsByDateRange(
                startDate, endDate, actor, currentUserService.canManageReservations(actor));
        return ResponseEntity.ok(ApiResponse.success(reservations));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<ApiResponse<RoomReservation>> createReservation(@RequestBody RoomReservation reservation,
                                                                            Authentication authentication) {
        try {
            var actor = currentUserService.requireCurrentUser(authentication);
            RoomReservation createdReservation = reservationService.createReservation(
                    reservation, actor, currentUserService.canManageReservations(actor));
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("预约创建成功", createdReservation));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<ApiResponse<RoomReservation>> updateReservation(
            @PathVariable Long id,
            @RequestBody RoomReservation reservation, Authentication authentication) {
        try {
            var actor = currentUserService.requireCurrentUser(authentication);
            RoomReservation updatedReservation = reservationService.updateReservation(id, reservation, actor);
            return ResponseEntity.ok(ApiResponse.success("预约更新成功", updatedReservation));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<ApiResponse<Void>> deleteReservation(@PathVariable Long id, Authentication authentication) {
        try {
            reservationService.deleteReservation(id, currentUserService.requireCurrentUser(authentication));
            return ResponseEntity.ok(ApiResponse.success("预约删除成功", null));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<ApiResponse<RoomReservation>> cancelReservation(@PathVariable Long id,
                                                                            Authentication authentication) {
        try {
            var actor = currentUserService.requireCurrentUser(authentication);
            RoomReservation reservation = reservationService.cancelReservation(
                    id, actor, currentUserService.canManageReservations(actor));
            return ResponseEntity.ok(ApiResponse.success("预约已取消", reservation));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}/confirm")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<ApiResponse<RoomReservation>> confirmReservation(@PathVariable Long id,
                                                                            Authentication authentication) {
        try {
            var actor = currentUserService.requireCurrentUser(authentication);
            RoomReservation reservation = reservationService.confirmReservation(id, actor);
            return ResponseEntity.ok(ApiResponse.success("预约已确认", reservation));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<ApiResponse<RoomReservation>> rejectReservation(@PathVariable Long id,
                                                                            @RequestParam String reason,
                                                                            Authentication authentication) {
        try {
            var actor = currentUserService.requireCurrentUser(authentication);
            return ResponseEntity.ok(ApiResponse.success("预约已驳回", reservationService.rejectReservation(id, actor, reason)));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}/leave")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<ApiResponse<RoomReservation>> leaveReservation(@PathVariable Long id,
                                                                          Authentication authentication) {
        try {
            var actor = currentUserService.requireCurrentUser(authentication);
            return ResponseEntity.ok(ApiResponse.success("已退出共同预约", reservationService.leaveReservation(id, actor)));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
