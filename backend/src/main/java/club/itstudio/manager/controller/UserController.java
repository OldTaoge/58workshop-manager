package club.itstudio.manager.controller;

import club.itstudio.manager.dto.ApiResponse;
import club.itstudio.manager.dto.BatchPreprovisionResultDto;
import club.itstudio.manager.dto.UserProfileDto;
import club.itstudio.manager.dto.UpdateOwnProfileRequest;
import club.itstudio.manager.dto.ManageUserRequest;
import club.itstudio.manager.dto.PreprovisionOidcUserRequest;
import club.itstudio.manager.dto.UserSelectionDto;
import club.itstudio.manager.dto.ManagedUserDto;
import jakarta.validation.Valid;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.entity.UserRole;
import club.itstudio.manager.service.AvatarStorageHelper;
import club.itstudio.manager.service.CurrentUserService;
import club.itstudio.manager.service.UserBatchImportService;
import club.itstudio.manager.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private CurrentUserService currentUserService;

    @Autowired
    private UserBatchImportService userBatchImportService;

    @Value("${app.upload.path}")
    private String uploadBasePath;

    @GetMapping("/me/profile")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<UserProfileDto>> ownProfile(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success(userService.getOwnProfile(
                currentUserService.requireCurrentUser(authentication).getId())));
    }

    @PutMapping("/me/profile")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<UserProfileDto>> updateOwnProfile(
            @Valid @RequestBody UpdateOwnProfileRequest request, Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success("个人资料已保存", userService.updateOwnProfile(
                currentUserService.requireCurrentUser(authentication).getId(), request)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<ApiResponse<List<ManagedUserDto>>> getAllUsers() {
        var users = userService.getAllUsers().stream().map(ManagedUserDto::from).toList();
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<UserSelectionDto>>> searchUsers(@RequestParam String fullName) {
        List<UserSelectionDto> users = userService.searchByFullName(fullName).stream().map(UserSelectionDto::from).toList();
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<ApiResponse<ManagedUserDto>> getUserById(@PathVariable Long id) {
        return userService.getUserById(id)
                .map(user -> ResponseEntity.ok(ApiResponse.success(ManagedUserDto.from(user))))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("用户不存在")));
    }

    @PostMapping
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<ManagedUserDto>> createUser(@Valid @RequestBody ManageUserRequest request) {
        try {
            User createdUser = userService.createUser(request.toUser());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("用户创建成功", ManagedUserDto.from(createdUser)));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/preprovision-oidc")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<ManagedUserDto>> preprovisionOidcUser(
            @Valid @RequestBody PreprovisionOidcUserRequest request) {
        try {
            User createdUser = userService.createPreprovisionedOidcUser(request.toUser());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("预置统一认证用户创建成功", ManagedUserDto.from(createdUser)));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping(value = "/preprovision-oidc/template", produces = "text/csv;charset=UTF-8")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<byte[]> downloadPreprovisionTemplate() {
        byte[] content = userBatchImportService.buildCsvTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(new MediaType("text", "csv", StandardCharsets.UTF_8));
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("preprovision-users-template.csv", StandardCharsets.UTF_8)
                .build());
        return ResponseEntity.ok().headers(headers).body(content);
    }

    @PostMapping(value = "/preprovision-oidc/batch", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<BatchPreprovisionResultDto>> batchPreprovisionOidcUsers(
            @RequestParam("csv") MultipartFile csv,
            @RequestParam(value = "photos", required = false) List<MultipartFile> photos,
            @RequestParam(value = "photosZip", required = false) MultipartFile photosZip,
            @RequestParam(value = "defaultRole", required = false) UserRole defaultRole,
            @RequestParam(value = "defaultDepartmentIds", required = false) List<Long> defaultDepartmentIds) {
        BatchPreprovisionResultDto result = userBatchImportService.importPreprovisionedUsers(
                csv, photos, photosZip, defaultRole, defaultDepartmentIds);
        String summaryMsg = String.format("批量导入完成：新增 %d 人，跳过 %d 条，失败 %d 条",
                result.createdCount(), result.skippedCount(), result.failedCount());
        return ResponseEntity.ok(ApiResponse.success(summaryMsg, result));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<ManagedUserDto>> updateUser(@PathVariable Long id, @Valid @RequestBody ManageUserRequest request) {
        try {
            User updatedUser = userService.updateUser(id, request.toUser());
            return ResponseEntity.ok(ApiResponse.success("用户更新成功", ManagedUserDto.from(updatedUser)));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<ManagedUserDto>> updateUserStatus(@PathVariable Long id, @RequestParam boolean active) {
        try {
            User updatedUser = userService.updateUserStatus(id, active);
            return ResponseEntity.ok(ApiResponse.success("用户状态更新成功", ManagedUserDto.from(updatedUser)));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}/managed-rooms")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<User>> assignManagedRooms(
            @PathVariable Long id,
            @RequestBody List<Long> roomIds) {
        try {
            User user = userService.assignManagedRooms(id, roomIds);
            return ResponseEntity.ok(ApiResponse.success("房间指派成功", user));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}/managed-equipment")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<User>> assignManagedEquipment(
            @PathVariable Long id,
            @RequestBody List<Long> equipmentIds) {
        try {
            User user = userService.assignManagedEquipment(id, equipmentIds);
            return ResponseEntity.ok(ApiResponse.success("设备指派成功", user));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok(ApiResponse.success("用户删除成功", null));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{id}/deletion-check")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> deletionCheck(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(userService.getDeletionCheck(id)));
    }

    @PostMapping("/{id}/avatar")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<User>> uploadAvatar(@PathVariable Long id,
                                                          @RequestParam("file") MultipartFile file,
                                                          Authentication authentication) {
        if (file.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("上传文件为空"));
        }

        // 权限检查：只允许用户上传自己的头像，或者系统管理员上传任何人的头像
        User currentUser = currentUserService.requireCurrentUser(authentication);
        boolean isSystemAdmin = currentUser.getRole() == UserRole.SYSTEM_ADMIN;
        boolean isOwnAvatar = currentUser.getId().equals(id);

        if (!isSystemAdmin && !isOwnAvatar) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("无权限上传其他用户的头像"));
        }

        AvatarStorageHelper.StoredAvatar stored = null;
        try {
            if (file.getSize() > AvatarStorageHelper.MAX_AVATAR_BYTES) {
                throw new IllegalArgumentException("图片大小不能超过 5MB");
            }
            Path uploadRoot = AvatarStorageHelper.resolveUploadRoot(uploadBasePath);
            stored = AvatarStorageHelper.storeAvatarBytes(uploadBasePath, file.getBytes());

            String previousAvatarUrl = userService.getUserById(id)
                    .map(User::getAvatarUrl)
                    .orElse(null);
            User user = userService.updateAvatar(id, stored.avatarUrl(), "LOCAL");
            AvatarStorageHelper.deletePreviousLocalAvatar(previousAvatarUrl, uploadRoot);
            return ResponseEntity.ok(ApiResponse.success("头像上传成功", user));
        } catch (IOException e) {
            if (stored != null) {
                AvatarStorageHelper.deleteQuietly(stored.filePath());
            }
            logger.error("文件上传失败: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("文件上传失败: " + e.getMessage()));
        } catch (RuntimeException e) {
            if (stored != null) {
                AvatarStorageHelper.deleteQuietly(stored.filePath());
            }
            logger.error("更新头像失败: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}

