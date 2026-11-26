package club.itstudio.manager.controller;

import club.itstudio.manager.dto.ApiResponse;
import club.itstudio.manager.dto.ConsumableBorrowRequest;
import club.itstudio.manager.entity.Consumable;
import club.itstudio.manager.entity.ConsumableRecord;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.service.ConsumableService;
import club.itstudio.manager.service.CurrentUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/consumables")
@CrossOrigin
public class ConsumableController {

    @Autowired
    private ConsumableService consumableService;

    @Autowired
    private CurrentUserService currentUserService;

    @GetMapping("/my-records")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<?> ownRecords(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success(consumableService.findOwnRecords(
                currentUserService.requireCurrentUser(authentication))));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<?> getAllConsumables() {
        List<Consumable> consumables = consumableService.findAll();
        return ResponseEntity.ok(ApiResponse.success("获取耗材列表成功", consumables));
    }

    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<?> getConsumablePage(@RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success("获取耗材分页成功", consumableService.findPage(
                org.springframework.data.domain.PageRequest.of(page, Math.min(size, 100), org.springframework.data.domain.Sort.by("name").ascending()))));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<?> getConsumableById(@PathVariable Long id) {
        Consumable consumable = consumableService.findById(id);
        return ResponseEntity.ok(ApiResponse.success("获取耗材详情成功", consumable));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<?> createConsumable(@RequestBody Consumable consumable) {
        Consumable savedConsumable = consumableService.save(consumable);
        return ResponseEntity.ok(ApiResponse.success("新增耗材成功", savedConsumable));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<?> updateConsumable(@PathVariable Long id, @RequestBody Consumable consumable) {
        consumable.setId(id);
        Consumable updatedConsumable = consumableService.save(consumable);
        return ResponseEntity.ok(ApiResponse.success("更新耗材成功", updatedConsumable));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<?> deleteConsumable(@PathVariable Long id) {
        consumableService.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("删除耗材成功", null));
    }

    @PostMapping("/{id}/borrow")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<?> borrowConsumable(@PathVariable Long id,
                                              @RequestBody ConsumableBorrowRequest request,
                                              Authentication authentication) {
        try {
            User actor = currentUserService.requireCurrentUser(authentication);
            boolean canManage = currentUserService.canManageReservations(actor);
            Long borrowerUserId = canManage && request.getUserId() != null
                    ? request.getUserId()
                    : actor.getId();
            ConsumableRecord record = consumableService.borrowConsumable(
                    id,
                    borrowerUserId,
                    request.getDepartmentId(),
                    request.getQuantity(),
                    request.getPurpose()
            );
            return ResponseEntity.ok(ApiResponse.success("耗材借用成功", record));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/records/{recordId}/return")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<?> returnConsumable(@PathVariable Long recordId,
                                              @RequestParam(defaultValue = "0") int quantity,
                                              Authentication authentication) {
        try {
            User actor = currentUserService.requireCurrentUser(authentication);
            ConsumableRecord record = consumableService.returnConsumable(
                    recordId, quantity, actor, currentUserService.canManageReservations(actor));
            return ResponseEntity.ok(ApiResponse.success("耗材归还成功", record));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{id}/records")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<?> getConsumableRecords(@PathVariable Long id) {
        List<ConsumableRecord> records = consumableService.findRecordsByConsumableId(id);
        return ResponseEntity.ok(ApiResponse.success("获取耗材借用记录成功", records));
    }
}

