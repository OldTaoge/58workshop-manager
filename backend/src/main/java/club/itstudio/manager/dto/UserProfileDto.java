package club.itstudio.manager.dto;

import club.itstudio.manager.entity.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import club.itstudio.manager.entity.User;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserProfileDto {
    private Long id;
    private String username;
    private String oucId;
    private String fullName;
    private String email;
    private UserRole role;
    private Boolean active;
    private String avatarUrl;
    private String avatarSource;
    private String phone;
    private List<DepartmentSummary> departments;
    private String authProvider;

    public record DepartmentSummary(Long id, String deptName) {}

    public UserProfileDto(Long id, String username, String fullName, String email,
                          UserRole role, Boolean active, String avatarUrl, String avatarSource) {
        this(id, username, null, fullName, email, role, active, avatarUrl, avatarSource, null, List.of(), null);
    }

    public static UserProfileDto from(User user) {
        return new UserProfileDto(user.getId(), user.getUsername(), user.getOucId(), user.getFullName(), user.getEmail(),
                user.getRole(), user.getActive(), user.getAvatarUrl(), user.getAvatarSource(), user.getPhone(),
                user.getDepartments().stream().map(d -> new DepartmentSummary(d.getId(), d.getDeptName())).toList(), user.getAuthProvider());
    }
}

