package club.itstudio.manager.dto;

import club.itstudio.manager.entity.User;
import club.itstudio.manager.entity.UserRole;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import java.util.HashSet;
import club.itstudio.manager.entity.Department;

public record ManageUserRequest(
        @NotBlank(message = "请输入用户名") @Size(max = 50, message = "用户名最多50个字符") String username,
        @NotBlank(message = "请输入姓名") @Size(max = 100, message = "姓名最多100个字符") String fullName,
        @Size(max = 50, message = "学工号最多50个字符") String oucId,
        @Size(max = 200, message = "密码最多200个字符") String password,
        @Email(message = "请输入有效邮箱") @Size(max = 100, message = "邮箱最多100个字符") String email,
        @Size(max = 20, message = "电话最多20个字符") String phone,
        @NotNull(message = "请选择角色") UserRole role,
        @NotNull(message = "请选择账号状态") Boolean active,
        @NotNull(message = "请明确选择部门或空列表") @Size(max = 500, message = "一次最多选择500个部门") List<@NotNull @Valid DepartmentId> departments) {
    public ManageUserRequest {
        username = username == null ? null : username.trim();
        fullName = fullName == null ? null : fullName.trim();
        oucId = (oucId == null || oucId.isBlank()) ? null : oucId.trim();
        email = email == null ? "" : email.trim();
        phone = phone == null ? "" : phone.trim();
    }
    public ManageUserRequest(String username, String fullName, String password, String email,
            String phone, UserRole role, Boolean active, List<DepartmentId> departments) {
        this(username, fullName, null, password, email, phone, role, active, departments);
    }
    public record DepartmentId(@NotNull @Positive Long id) {}

    public User toUser() {
        User user = new User();
        user.setUsername(username == null ? null : username.trim());
        user.setFullName(fullName == null ? null : fullName.trim());
        user.setOucId((oucId == null || oucId.isBlank()) ? null : oucId.trim());
        user.setPassword(password);
        user.setEmail(email == null ? "" : email.trim());
        user.setPhone(phone == null ? "" : phone.trim());
        user.setRole(role);
        user.setActive(active);
        user.setDepartments(new HashSet<>());
        if (departments != null) for (DepartmentId ref : departments) {
            Department department = new Department();
            department.setId(ref.id());
            user.getDepartments().add(department);
        }
        return user;
    }
}
