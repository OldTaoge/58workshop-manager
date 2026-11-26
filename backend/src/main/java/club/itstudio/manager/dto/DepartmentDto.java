package club.itstudio.manager.dto;

import club.itstudio.manager.entity.Department;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public record DepartmentDto(Long id, String deptCode, String deptName, String description,
        Integer level, Integer sortOrder, Long parentId, DepartmentRef parentDepartment,
        ManagerRef manager, Boolean active, String phone, String address, String fullPath,
        int userCount, int childCount, LocalDateTime createdAt, LocalDateTime updatedAt,
        List<DepartmentDto> childDepartments) {
    public record DepartmentRef(Long id, String deptName) {}
    public record ManagerRef(Long id, String username, String fullName, Boolean active) {}
    public static DepartmentDto from(Department d, boolean tree) {
        var parent = d.getParentDepartment();
        var manager = d.getManager();
        List<DepartmentDto> children = tree ? d.getChildDepartments().stream()
                .sorted(Comparator.comparing(Department::getSortOrder, Comparator.nullsFirst(Integer::compareTo))
                        .thenComparing(Department::getId))
                .map(child -> from(child, true)).toList() : List.of();
        return new DepartmentDto(d.getId(), d.getDeptCode(), d.getDeptName(), d.getDescription(),
                d.getLevel(), d.getSortOrder(), parent == null ? null : parent.getId(),
                parent == null ? null : new DepartmentRef(parent.getId(), parent.getDeptName()),
                manager == null ? null : new ManagerRef(manager.getId(), manager.getUsername(), manager.getFullName(), manager.getActive()),
                d.getActive(), d.getPhone(), d.getAddress(), d.getFullPath(), d.getUserCount(), d.getChildCount(),
                d.getCreatedAt(), d.getUpdatedAt(), children);
    }
}
