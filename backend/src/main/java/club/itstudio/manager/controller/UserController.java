package club.itstudio.manager.controller;

import club.itstudio.manager.dto.ApiResponse;
import club.itstudio.manager.dto.UserProfileDto;
import club.itstudio.manager.dto.UpdateOwnProfileRequest;
import club.itstudio.manager.dto.ManageUserRequest;
import club.itstudio.manager.dto.PreprovisionOidcUserRequest;
import club.itstudio.manager.dto.UserSelectionDto;
import club.itstudio.manager.dto.ManagedUserDto;
import jakarta.validation.Valid;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.entity.UserRole;
import club.itstudio.manager.service.CurrentUserService;
import club.itstudio.manager.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private CurrentUserService currentUserService;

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

        try {
            // Resolve against the process working directory before passing the
            // file to Tomcat. MultipartFile.transferTo(File) treats relative
            // paths as relative to Tomcat's temp work directory.
            Path uploadRoot = Paths.get(uploadBasePath).toAbsolutePath().normalize();
            Path uploadDir = uploadRoot.resolve("avatars").normalize();
            if (!uploadDir.startsWith(uploadRoot)) {
                throw new RuntimeException("非法的上传目录");
            }
            Files.createDirectories(uploadDir);

            String ext = detectImageExtension(file);

            String filename = UUID.randomUUID() + ext;
            Path filePath = uploadDir.resolve(filename);
            file.transferTo(filePath);

            String avatarUrl = "/api/uploads/avatars/" + filename;

            String previousAvatarUrl = userService.getUserById(id)
                    .map(User::getAvatarUrl)
                    .orElse(null);
            User user = userService.updateAvatar(id, avatarUrl, "LOCAL");
            deletePreviousLocalAvatar(previousAvatarUrl, uploadRoot);
            return ResponseEntity.ok(ApiResponse.success("头像上传成功", user));
        } catch (IOException e) {
            logger.error("文件上传失败: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("文件上传失败: " + e.getMessage()));
        } catch (RuntimeException e) {
            logger.error("更新头像失败: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    private String detectImageExtension(MultipartFile file) throws IOException {
        byte[] header = new byte[12];
        int read;
        try (InputStream input = file.getInputStream()) {
            read = input.read(header);
        }
        if (read >= 8
                && (header[0] & 0xFF) == 0x89
                && header[1] == 0x50
                && header[2] == 0x4E
                && header[3] == 0x47
                && header[4] == 0x0D
                && header[5] == 0x0A
                && header[6] == 0x1A
                && header[7] == 0x0A) {
            return ".png";
        }
        if (read >= 3
                && (header[0] & 0xFF) == 0xFF
                && (header[1] & 0xFF) == 0xD8
                && (header[2] & 0xFF) == 0xFF) {
            return ".jpg";
        }
        if (read >= 6
                && header[0] == 'G'
                && header[1] == 'I'
                && header[2] == 'F'
                && header[3] == '8'
                && (header[4] == '7' || header[4] == '9')
                && header[5] == 'a') {
            return ".gif";
        }
        if (read >= 12
                && header[0] == 'R'
                && header[1] == 'I'
                && header[2] == 'F'
                && header[3] == 'F'
                && header[8] == 'W'
                && header[9] == 'E'
                && header[10] == 'B'
                && header[11] == 'P') {
            return ".webp";
        }
        throw new RuntimeException("只允许上传 JPG、PNG、GIF 或 WebP 图片");
    }

    private void deletePreviousLocalAvatar(String previousAvatarUrl, Path uploadRoot) {
        if (previousAvatarUrl == null || !previousAvatarUrl.startsWith("/api/uploads/avatars/")) {
            return;
        }
        String previousFilename = previousAvatarUrl.substring("/api/uploads/avatars/".length());
        Path previousFile = uploadRoot.resolve("avatars").resolve(previousFilename).normalize();
        Path avatarRoot = uploadRoot.resolve("avatars").normalize();
        if (!previousFile.startsWith(avatarRoot)) {
            logger.warn("拒绝删除越界的旧头像路径: {}", previousAvatarUrl);
            return;
        }
        try {
            Files.deleteIfExists(previousFile);
        } catch (IOException e) {
            logger.warn("旧头像文件删除失败，不影响本次上传: {}", previousFile, e);
        }
    }
}

