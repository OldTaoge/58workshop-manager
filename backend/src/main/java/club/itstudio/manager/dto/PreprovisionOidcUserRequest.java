package club.itstudio.manager.dto;

import club.itstudio.manager.dto.ManageUserRequest.DepartmentId;
import club.itstudio.manager.entity.Department;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.entity.UserRole;
import club.itstudio.manager.security.AccountIdentity;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.HashSet;
import java.util.List;

public record PreprovisionOidcUserRequest(
        @NotBlank(message = "请输入学工号") @Size(max = 50, message = "学工号最多50个字符") String oucId,
        @NotBlank(message = "请输入姓名") @Size(max = 100, message = "姓名最多100个字符") String fullName,
        @Email(message = "请输入有效邮箱") @Size(max = 100, message = "邮箱最多100个字符") String email,
        @Size(max = 20, message = "电话最多20个字符") String phone,
        @NotNull(message = "请选择角色") UserRole role,
        @NotNull(message = "请选择账号状态") Boolean active,
        @NotNull(message = "请明确选择部门或空列表") @Size(max = 500, message = "一次最多选择500个部门") List<@NotNull @Valid DepartmentId> departments) {
    public PreprovisionOidcUserRequest {
        oucId = oucId == null ? null : oucId.trim();
        fullName = fullName == null ? null : fullName.trim();
        email = email == null ? "" : email.trim();
        phone = phone == null ? "" : phone.trim();
    }

    public User toUser() {
        User user = new User();
        String normalizedOucId = (oucId == null || oucId.isBlank()) ? null : oucId.trim();
        user.setOucId(normalizedOucId);
        user.setUsername(normalizedOucId);
        user.setFullName(fullName == null ? null : fullName.trim());
        user.setEmail(email == null ? "" : email.trim());
        user.setPhone(phone == null ? "" : phone.trim());
        user.setRole(role);
        user.setActive(active);
        user.setAuthProvider(AccountIdentity.OIDC_PENDING);
        user.setExternalId(null);
        user.setDepartments(new HashSet<>());
        if (departments != null) for (DepartmentId ref : departments) {
            Department department = new Department();
            department.setId(ref.id());
            user.getDepartments().add(department);
        }
        return user;
    }
}
