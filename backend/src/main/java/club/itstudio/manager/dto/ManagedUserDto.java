package club.itstudio.manager.dto;

import club.itstudio.manager.entity.User;
import club.itstudio.manager.entity.UserRole;
import java.time.LocalDateTime;
import java.util.List;

public record ManagedUserDto(Long id, String username, String oucId, String fullName, String email, String phone,
        UserRole role, Boolean active, String authProvider, String avatarUrl, String avatarSource,
        LocalDateTime createdAt, LocalDateTime updatedAt, List<DepartmentRef> departments) {
    public record DepartmentRef(Long id, String deptName, String fullPath, Boolean active) {}
    public static ManagedUserDto from(User user) {
        return new ManagedUserDto(user.getId(), user.getUsername(), user.getOucId(), user.getFullName(), user.getEmail(),
                user.getPhone(), user.getRole(), user.getActive(), user.getAuthProvider(), user.getAvatarUrl(), user.getAvatarSource(),
                user.getCreatedAt(), user.getUpdatedAt(), user.getDepartments().stream()
                        .map(d -> new DepartmentRef(d.getId(), d.getDeptName(), d.getFullPath(), d.getActive()))
                        .sorted(java.util.Comparator.comparing(DepartmentRef::id)).toList());
    }
}
