package club.itstudio.manager.dto;

import club.itstudio.manager.entity.AccessControl;
import jakarta.validation.constraints.*;
import java.util.Set;

/** Device information and permission rules are created in one transaction. */
public record CreateAccessControlRequest(
        @NotBlank(message = "请输入设备名称") @Size(max = 100, message = "设备名称最多100个字符") String accessName,
        @NotBlank(message = "请输入管理编号") @Size(max = 50, message = "管理编号最多50个字符") String accessCode,
        @Size(max = 100, message = "安装位置最多100个字符") String location,
        @Size(max = 50, message = "设备地址最多50个字符") String ipAddress,
        @Size(max = 500, message = "备注最多500个字符") String description,
        Boolean active,
        @Size(max = 500, message = "最多关联500个房间") Set<@NotNull @Positive Long> roomIds,
        @Size(max = 500, message = "最多选择500个部门") Set<@NotNull @Positive Long> departmentIds) {
    public CreateAccessControlRequest {
        accessName = clean(accessName);
        accessCode = clean(accessCode);
        location = clean(location);
        ipAddress = clean(ipAddress);
        description = clean(description);
        active = active == null ? true : active;
        roomIds = roomIds == null ? Set.of() : roomIds;
        departmentIds = departmentIds == null ? Set.of() : departmentIds;
    }

    private static String clean(String value) { return value == null ? "" : value.trim(); }

    public AccessControl toDevice() {
        AccessControl device = new AccessControl();
        device.setAccessName(accessName); device.setAccessCode(accessCode);
        device.setLocation(location); device.setIpAddress(ipAddress);
        device.setDescription(description); device.setActive(active);
        return device;
    }
}
