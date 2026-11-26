package club.itstudio.manager.controller;

import club.itstudio.manager.dto.ApiResponse;
import club.itstudio.manager.entity.Department;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.service.DepartmentService;
import club.itstudio.manager.dto.DepartmentDto;
import club.itstudio.manager.dto.ManageDepartmentRequest;
import club.itstudio.manager.dto.ManagedUserDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 部门管理控制器
 */
@RestController
@RequestMapping("/departments")
@CrossOrigin
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    /**
     * 获取所有部门列表
     * @return 部门列表
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<?> getAllDepartments() {
        try {
            var departments = departmentService.getDirectory(false);
            return ResponseEntity.ok(ApiResponse.success("获取部门列表成功", departments));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("获取部门列表失败: " + e.getMessage()));
        }
    }

    /**
     * 获取部门树形结构
     * @return 树形结构的部门列表
     */
    @GetMapping("/tree")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<?> getDepartmentTree() {
        try {
            var tree = departmentService.getDirectory(true);
            return ResponseEntity.ok(ApiResponse.success("获取部门树成功", tree));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("获取部门树失败: " + e.getMessage()));
        }
    }

    /**
     * 根据ID获取部门详情
     * @param id 部门ID
     * @return 部门详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<?> getDepartmentById(@PathVariable Long id) {
        try {
            var department = departmentService.getDepartmentView(id);
            return ResponseEntity.ok(ApiResponse.success("获取部门详情成功", department));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("获取部门详情失败: " + e.getMessage()));
        }
    }

    /**
     * 获取部门的子部门
     * @param parentId 父部门ID
     * @return 子部门列表
     */
    @GetMapping("/{parentId}/children")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<?> getChildDepartments(@PathVariable Long parentId) {
        try {
            var children = departmentService.getChildDepartments(parentId).stream().map(d -> DepartmentDto.from(d, false)).toList();
            return ResponseEntity.ok(ApiResponse.success("获取子部门成功", children));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("获取子部门失败: " + e.getMessage()));
        }
    }

    /**
     * 获取部门下的用户
     * @param id 部门ID
     * @return 用户列表
     */
    @GetMapping("/{id}/users")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<?> getDepartmentUsers(@PathVariable Long id) {
        try {
            var users = departmentService.getDepartmentUsers(id).stream().map(ManagedUserDto::from).toList();
            return ResponseEntity.ok(ApiResponse.success("获取部门用户成功", users));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("获取部门用户失败: " + e.getMessage()));
        }
    }

    /**
     * 获取部门统计信息
     * @param id 部门ID
     * @return 统计信息
     */
    @GetMapping("/{id}/statistics")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<?> getDepartmentStatistics(@PathVariable Long id) {
        try {
            Map<String, Object> stats = departmentService.getDepartmentStatistics(id);
            return ResponseEntity.ok(ApiResponse.success("获取部门统计成功", stats));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("获取部门统计失败: " + e.getMessage()));
        }
    }

    /**
     * 搜索部门
     * @param keyword 搜索关键词
     * @return 部门列表
     */
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN', 'RESERVATION_MANAGER')")
    public ResponseEntity<?> searchDepartments(@RequestParam String keyword) {
        try {
            var departments = departmentService.searchDepartments(keyword).stream().map(d -> DepartmentDto.from(d, false)).toList();
            return ResponseEntity.ok(ApiResponse.success("搜索部门成功", departments));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("搜索部门失败: " + e.getMessage()));
        }
    }

    /**
     * 创建新部门
     * @param department 部门信息
     * @return ���建的部门
     */
    @PostMapping
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> createDepartment(@Valid @RequestBody ManageDepartmentRequest request) {
        try {
            Department createdDepartment = departmentService.createDepartment(request.toDepartment());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("创建部门成功", DepartmentDto.from(createdDepartment, false)));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("创建部门失败: " + e.getMessage()));
        }
    }

    /**
     * 更新部门信息
     * @param id 部门ID
     * @param department 更新的部门信息
     * @return 更新后的部门
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> updateDepartment(@PathVariable Long id, @Valid @RequestBody ManageDepartmentRequest request) {
        try {
            Department updatedDepartment = departmentService.updateDepartment(id, request.toDepartment());
            return ResponseEntity.ok(ApiResponse.success("更新部门成功", DepartmentDto.from(updatedDepartment, false)));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("更新部门失败: " + e.getMessage()));
        }
    }

    /**
     * 更新部门状态
     * @param id 部门ID
     * @param active 状态
     * @return 更新后的部门
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> updateDepartmentStatus(@PathVariable Long id, @RequestParam boolean active) {
        try {
            Department updatedDepartment = departmentService.updateDepartmentStatus(id, active);
            return ResponseEntity.ok(ApiResponse.success("更新部门状态成功", DepartmentDto.from(updatedDepartment, false)));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("更新部门状态失败: " + e.getMessage()));
        }
    }

    /**
     * 设置部门负责人
     * @param id 部门ID
     * @param managerId 负责人ID
     * @return 更新后的部门
     */
    @PutMapping("/{id}/manager")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> setDepartmentManager(@PathVariable Long id, @RequestParam(required = false) Long managerId) {
        try {
            Department updatedDepartment = departmentService.setDepartmentManager(id, managerId);
            return ResponseEntity.ok(ApiResponse.success("设置部门负责人成功", DepartmentDto.from(updatedDepartment, false)));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("设置部门负责人失败: " + e.getMessage()));
        }
    }

    /**
     * 移动用户到部门
     * @param departmentId 部门ID
     * @param userId 用户ID
     * @return 更新后的用户
     */
    @PutMapping("/{departmentId}/users/{userId}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> moveUserToDepartment(@PathVariable Long departmentId, @PathVariable Long userId) {
        try {
            User user = departmentService.moveUserToDepartment(userId, departmentId);
            return ResponseEntity.ok(ApiResponse.success("添加成员成功，其他部门归属已保留", user));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("移动用户到部门失败: " + e.getMessage()));
        }
    }

    /**
     * 批量移动用户到部门
     * @param departmentId 部门ID
     * @param userIds 用户ID列表
     * @return 操作结果
     */
    @PutMapping("/{departmentId}/users/batch")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> moveUsersToDepartment(@PathVariable Long departmentId, @RequestBody List<Long> userIds) {
        try {
            var result = departmentService.moveUsersToDepartment(userIds, departmentId);
            return ResponseEntity.ok(ApiResponse.success("添加成员完成，其他部门归属已保留", result));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("批量移动用户到部门失败: " + e.getMessage()));
        }
    }

    /**
     * 从部门批量移除用户
     * @param departmentId 部门ID
     * @param userIds 用户ID列表
     * @return 操作结果
     */
    @DeleteMapping("/{departmentId}/users/batch")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> removeUsersFromDepartment(@PathVariable Long departmentId, @RequestBody List<Long> userIds) {
        try {
            var result = departmentService.removeUsersFromDepartment(userIds, departmentId);
            return ResponseEntity.ok(ApiResponse.success("从本部门移除完成，其他部门归属已保留", result));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("批量移除用户失败: " + e.getMessage()));
        }
    }

    /**
     * 删除部门
     * @param id 部门ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> deleteDepartment(@PathVariable Long id) {
        try {
            departmentService.deleteDepartment(id);
            return ResponseEntity.ok(ApiResponse.success("删除部门成功", null));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("删除部门失败: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}/deletion-check")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<?> deletionCheck(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(departmentService.getDeletionCheck(id)));
    }
}
