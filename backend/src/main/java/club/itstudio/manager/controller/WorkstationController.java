package club.itstudio.manager.controller;

import club.itstudio.manager.dto.ApiResponse;
import club.itstudio.manager.entity.Workstation;
import club.itstudio.manager.service.WorkstationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import org.springframework.security.core.Authentication;
import club.itstudio.manager.service.CurrentUserService;

@RestController
@RequestMapping("/workstations")
@CrossOrigin
public class WorkstationController {

    @Autowired
    private WorkstationService workstationService;
    @Autowired private CurrentUserService currentUserService;

    @GetMapping
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<?> search(
            @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long assignedUserId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<Workstation> result = workstationService.search(
                roomId,
                status,
                assignedUserId,
                keyword,
                PageRequest.of(page, size, Sort.by("workstationCode").ascending())
        );
        return ResponseEntity.ok(ApiResponse.success("获取工位列表成功", result));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER')")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(ApiResponse.success(workstationService.findById(id)));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<?> create(@RequestBody Workstation workstation, Authentication authentication) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("工位创建成功", workstationService.create(workstation, currentUserService.requireCurrentUser(authentication))));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Workstation workstation, Authentication authentication) {
        try {
            return ResponseEntity.ok(ApiResponse.success(
                    "工位更新成功", workstationService.update(id, workstation, currentUserService.requireCurrentUser(authentication))));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<?> assign(@PathVariable Long id, @RequestBody Map<String, Object> body, Authentication authentication) {
        try {
            Long userId = Long.valueOf(body.get("userId").toString());
            return ResponseEntity.ok(ApiResponse.success("工位分配成功", workstationService.assign(id, userId, currentUserService.requireCurrentUser(authentication))));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/{id}/release")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<?> release(@PathVariable Long id, Authentication authentication) {
        try {
            return ResponseEntity.ok(ApiResponse.success("工位已释放", workstationService.release(id, currentUserService.requireCurrentUser(authentication))));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<?> delete(@PathVariable Long id, Authentication authentication) {
        try {
            workstationService.delete(id, currentUserService.requireCurrentUser(authentication));
            return ResponseEntity.ok(ApiResponse.success("工位删除成功", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
