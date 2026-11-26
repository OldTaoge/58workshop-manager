package club.itstudio.manager.controller;

import club.itstudio.manager.dto.ApiResponse;
import club.itstudio.manager.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/equipment-repairs")
public class EquipmentRepairController {
    private final EquipmentRepairService service; private final CurrentUserService users;
    public EquipmentRepairController(EquipmentRepairService service, CurrentUserService users) { this.service = service; this.users = users; }
    @GetMapping @PreAuthorize("hasAnyRole('SYSTEM_ADMIN','RESERVATION_MANAGER')")
    public ResponseEntity<?> list(@RequestParam(required=false) String status, @RequestParam(required=false) Long equipmentId, Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(service.list(status, equipmentId, users.requireCurrentUser(auth))));
    }
    @PostMapping @PreAuthorize("hasAnyRole('SYSTEM_ADMIN','RESERVATION_MANAGER','RESERVATION_USER')")
    public ResponseEntity<?> report(@RequestParam Long equipmentId, @RequestParam String issue, @RequestParam(required=false) Long usageId, Authentication auth) {
        try { return ResponseEntity.ok(ApiResponse.success("维修工单已创建", service.report(equipmentId, issue, users.requireCurrentUser(auth), usageId))); }
        catch (RuntimeException e) { return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage())); }
    }
    @PutMapping("/{id}") @PreAuthorize("hasAnyRole('SYSTEM_ADMIN','RESERVATION_MANAGER')")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestParam String status, @RequestParam(required=false) String resolution, @RequestParam(required=false) String outcome, Authentication auth) {
        try { return ResponseEntity.ok(ApiResponse.success("维修工单已更新", service.update(id, status, resolution, outcome, users.requireCurrentUser(auth)))); }
        catch (RuntimeException e) { return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage())); }
    }
}
