package club.itstudio.manager.dto;

import club.itstudio.manager.entity.Department;
import club.itstudio.manager.entity.User;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

public record ManageDepartmentRequest(
        @NotBlank(message = "请输入部门编码") @Size(max = 50, message = "部门编码最多50个字符") String deptCode,
        @NotBlank(message = "请输入部门名称") @Size(max = 100, message = "部门名称最多100个字符") String deptName,
        @JsonProperty(required = true) @Positive Long parentId,
        @Positive Long managerId,
        @Size(max = 255, message = "部门描述最多255个字符") String description,
        @Min(value = 0, message = "排序号不能为负数") @Max(value = 999, message = "排序号最多999") Integer sortOrder,
        @Size(max = 20, message = "电话最多20个字符") String phone,
        @Size(max = 200, message = "地址最多200个字符") String address,
        @NotNull(message = "请选择部门状态") Boolean active) {
    public ManageDepartmentRequest {
        deptCode = deptCode == null ? null : deptCode.trim();
        deptName = deptName == null ? null : deptName.trim();
        phone = phone == null ? "" : phone.trim();
        address = address == null ? "" : address.trim();
        description = description == null ? "" : description.trim();
    }
    public Department toDepartment() {
        Department d = new Department();
        d.setDeptCode(deptCode == null ? null : deptCode.trim());
        d.setDeptName(deptName == null ? null : deptName.trim());
        d.setDescription(description == null ? "" : description.trim());
        d.setSortOrder(sortOrder == null ? 0 : sortOrder);
        d.setPhone(phone == null ? "" : phone.trim());
        d.setAddress(address == null ? "" : address.trim());
        d.setActive(active);
        if (parentId != null) { Department p = new Department(); p.setId(parentId); d.setParentDepartment(p); }
        if (managerId != null) { User u = new User(); u.setId(managerId); d.setManager(u); }
        return d;
    }
}
