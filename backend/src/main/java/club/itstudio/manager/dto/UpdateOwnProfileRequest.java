package club.itstudio.manager.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateOwnProfileRequest(
        @NotBlank(message = "请输入姓名") @Size(max = 100, message = "姓名最多100个字符") String fullName,
        @Email(message = "请输入有效的邮箱") @Size(max = 100, message = "邮箱最多100个字符") String email,
        @Size(max = 20, message = "电话最多20个字符") String phone) {}
