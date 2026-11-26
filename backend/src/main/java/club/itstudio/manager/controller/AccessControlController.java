package club.itstudio.manager.controller;

import club.itstudio.manager.dto.ApiResponse;
import club.itstudio.manager.dto.CreateAccessControlRequest;
import club.itstudio.manager.dto.PersonalDoorGrantRequest;
import club.itstudio.manager.entity.AccessControl;
import club.itstudio.manager.service.AccessControlService;
import club.itstudio.manager.service.DoorAuthorizationService;
import club.itstudio.manager.service.CurrentUserService;
import org.springframework.security.core.Authentication;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/access-controls")
@CrossOrigin
public class AccessControlController {

    @Autowired
    private AccessControlService accessControlService;
    @Autowired private DoorAuthorizationService authorizations;
    @Autowired private CurrentUserService currentUser;

    @GetMapping
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> getAllAccessControls() {
        List<AccessControl> accessControls = accessControlService.findAll();
        return ResponseEntity.ok(ApiResponse.success("获取门禁列表成功", accessControls));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> getAccessControlById(@PathVariable Long id) {
        AccessControl accessControl = accessControlService.findById(id);
        return ResponseEntity.ok(ApiResponse.success("获取门禁详情成功", accessControl));
    }

    @GetMapping("/room/{roomId}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> getAccessControlsByRoom(@PathVariable Long roomId) {
        List<AccessControl> accessControls = accessControlService.findByRoomId(roomId);
        return ResponseEntity.ok(ApiResponse.success("获取房间门禁列表成功", accessControls));
    }

    @PostMapping
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> createAccessControl(@Valid @RequestBody CreateAccessControlRequest request) {
        AccessControl savedAccessControl = accessControlService.create(request);
        return ResponseEntity.ok(ApiResponse.success("创建门禁成功", savedAccessControl));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> updateAccessControl(@PathVariable Long id, @RequestBody AccessControl accessControl) {
        accessControl.setId(id);
        AccessControl updatedAccessControl = accessControlService.save(accessControl);
        return ResponseEntity.ok(ApiResponse.success("更新门禁成功", updatedAccessControl));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> deleteAccessControl(@PathVariable Long id) {
        accessControlService.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("删除门禁成功", null));
    }

    @PutMapping("/{id}/rooms")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> setRooms(@PathVariable Long id, @RequestBody Set<Long> roomIds) {
        AccessControl accessControl = accessControlService.addRooms(id, roomIds);
        return ResponseEntity.ok(ApiResponse.success("设置房间成功", accessControl));
    }

    @PutMapping("/{id}/departments")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> setDepartments(@PathVariable Long id, @RequestBody Set<Long> departmentIds) {
        AccessControl accessControl = accessControlService.addDepartments(id, departmentIds);
        return ResponseEntity.ok(ApiResponse.success("设置部门成功", accessControl));
    }

    @PostMapping("/{id}/users")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> addUsers(@PathVariable Long id, @RequestBody Set<Long> userIds, Authentication authentication) {
        AccessControl accessControl = authorizations.grant(id,
                new PersonalDoorGrantRequest(userIds, null, null, "管理员直接授权"), currentUser.requireCurrentUser(authentication).getId());
        return ResponseEntity.ok(ApiResponse.success("添加用户成功", accessControl));
    }

    @DeleteMapping("/{id}/users")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> removeUsers(@PathVariable Long id, @RequestBody Set<Long> userIds) {
        AccessControl accessControl = accessControlService.removeUsers(id, userIds);
        return ResponseEntity.ok(ApiResponse.success("移除用户成功", accessControl));
    }

    @GetMapping("/{id}/allowed-users")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> getAllowedUsers(@PathVariable Long id) {
        var users = accessControlService.getAllowedUsers(id);
        return ResponseEntity.ok(ApiResponse.success("获取用户列表成功", users));
    }

    @PostMapping("/{id}/personal-grants")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> personalGrant(@PathVariable Long id, @Valid @RequestBody PersonalDoorGrantRequest request, Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success("个人授权已保存", authorizations.grant(id, request, currentUser.requireCurrentUser(authentication).getId())));
    }

    @GetMapping("/{id}/personal-grants")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> personalGrants(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("获取个人授权成功", authorizations.personalGrants(id)));
    }

    @DeleteMapping("/{id}/personal-grants/{grantId}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> revokePersonalGrant(@PathVariable Long id, @PathVariable Long grantId) {
        authorizations.revokeGrant(id, grantId); return ResponseEntity.ok(ApiResponse.success("已撤销该条个人授权，其他有效来源继续保留", null));
    }

}
