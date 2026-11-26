package club.itstudio.manager.controller;

import club.itstudio.manager.dto.ApiResponse;
import club.itstudio.manager.entity.Equipment;
import club.itstudio.manager.service.EquipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import club.itstudio.manager.service.CurrentUserService;

import java.util.List;

@RestController
@RequestMapping("/equipment")
public class EquipmentController {

    @Autowired
    private EquipmentService equipmentService;
    @Autowired private CurrentUserService currentUserService;

    @GetMapping
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<ApiResponse<List<Equipment>>> getAllEquipment() {
        List<Equipment> equipmentList = equipmentService.getAllEquipment();
        return ResponseEntity.ok(ApiResponse.success(equipmentList));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<ApiResponse<Equipment>> getEquipmentById(@PathVariable Long id) {
        return equipmentService.getEquipmentById(id)
                .map(equipment -> ResponseEntity.ok(ApiResponse.success(equipment)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("设备不存在")));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<ApiResponse<List<Equipment>>> getEquipmentByStatus(@PathVariable String status) {
        List<Equipment> equipmentList = equipmentService.getEquipmentByStatus(status);
        return ResponseEntity.ok(ApiResponse.success(equipmentList));
    }

    @GetMapping("/category/{category}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<ApiResponse<List<Equipment>>> getEquipmentByCategory(@PathVariable String category) {
        List<Equipment> equipmentList = equipmentService.getEquipmentByCategory(category);
        return ResponseEntity.ok(ApiResponse.success(equipmentList));
    }

    @GetMapping("/location/{location}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<ApiResponse<List<Equipment>>> getEquipmentByLocation(@PathVariable String location) {
        List<Equipment> equipmentList = equipmentService.getEquipmentByLocation(location);
        return ResponseEntity.ok(ApiResponse.success(equipmentList));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<ApiResponse<List<Equipment>>> searchEquipmentByName(@RequestParam String keyword) {
        List<Equipment> equipmentList = equipmentService.searchEquipmentByName(keyword);
        return ResponseEntity.ok(ApiResponse.success(equipmentList));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<ApiResponse<Equipment>> createEquipment(@RequestBody Equipment equipment, Authentication authentication) {
        try {
            Equipment createdEquipment = equipmentService.createEquipment(equipment, currentUserService.requireCurrentUser(authentication));
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("设备创建成功", createdEquipment));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<ApiResponse<Equipment>> updateEquipment(
            @PathVariable Long id,
            @RequestBody Equipment equipment, Authentication authentication) {
        try {
            Equipment updatedEquipment = equipmentService.updateEquipment(id, equipment, currentUserService.requireCurrentUser(authentication));
            return ResponseEntity.ok(ApiResponse.success("设备更新成功", updatedEquipment));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<ApiResponse<Equipment>> updateEquipmentStatus(
            @PathVariable Long id,
            @RequestParam String status, Authentication authentication) {
        try {
            Equipment equipment = equipmentService.updateEquipmentStatus(id, status, currentUserService.requireCurrentUser(authentication));
            return ResponseEntity.ok(ApiResponse.success("设备状态更新成功", equipment));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<ApiResponse<Void>> deleteEquipment(@PathVariable Long id, Authentication authentication) {
        try {
            equipmentService.deleteEquipment(id, currentUserService.requireCurrentUser(authentication));
            return ResponseEntity.ok(ApiResponse.success("设备删除成功", null));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}
