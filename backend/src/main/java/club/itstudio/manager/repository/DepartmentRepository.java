package club.itstudio.manager.repository;

import club.itstudio.manager.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 部门数据访问接口
 */
@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    /**
     * 根据部门编码查找部门
     * @param deptCode 部门编码
     * @return 部门对象
     */
    Optional<Department> findByDeptCode(String deptCode);

    /**
     * 根据部门名称查找部门
     * @param deptName 部门名称
     * @return 部门对象
     */
    Optional<Department> findByDeptName(String deptName);

    /**
     * 检查部门编码是否存在
     * @param deptCode 部门编码
     * @return 是否存在
     */
    boolean existsByDeptCode(String deptCode);

    /**
     * 检查部门名称是否存在
     * @param deptName 部门名称
     * @return 是否存在
     */
    boolean existsByDeptName(String deptName);

    /**
     * 查找所有顶级部门（没有父部门的部门）
     * @return 顶级部门列表
     */
    @Query("SELECT d FROM Department d WHERE d.parentDepartment IS NULL ORDER BY d.sortOrder, d.id")
    List<Department> findRootDepartments();

    /**
     * 查找指定部门的直接子部门
     * @param parentId 父部门ID
     * @return 子部门列表
     */
    @Query("SELECT d FROM Department d WHERE d.parentDepartment.id = :parentId ORDER BY d.sortOrder, d.id")
    List<Department> findByParentDepartmentId(@Param("parentId") Long parentId);

    /**
     * 根据状态查找部门
     * @param active 状态
     * @return 部门列表
     */
    List<Department> findByActive(Boolean active);

    /**
     * 根据部门负责人ID查找部门
     * @param managerId 负责人ID
     * @return 部门列表
     */
    List<Department> findByManagerId(Long managerId);

    /**
     * 根据部门名称模糊查询
     * @param keyword 关键词
     * @return 部门列表
     */
    @Query("SELECT d FROM Department d WHERE d.deptName LIKE %:keyword% OR d.deptCode LIKE %:keyword% ORDER BY d.level, d.sortOrder")
    List<Department> searchByKeyword(@Param("keyword") String keyword);

    /**
     * 查找指定层级的部门
     * @param level 层级
     * @return 部门列表
     */
    List<Department> findByLevel(Integer level);

    /**
     * 获取部门树（包含所有层级关系）
     * @return 所有部门（带层级关系）
     */
    @Query("SELECT DISTINCT d FROM Department d LEFT JOIN FETCH d.childDepartments WHERE d.parentDepartment IS NULL")
    List<Department> findAllWithChildren();

    /**
     * 统计指定部门的子部门数量
     * @param parentId 父部门ID
     * @return 子部门数量
     */
    @Query("SELECT COUNT(d) FROM Department d WHERE d.parentDepartment.id = :parentId")
    Long countByParentDepartmentId(@Param("parentId") Long parentId);

    /**
     * 获取部门及其所有子部门ID
     * @param departmentId 部门ID
     * @return 部门及其子部门ID列表
     */
    @Query(value = "WITH RECURSIVE dept_tree AS (" +
            "  SELECT id FROM departments WHERE id = :deptId " +
            "  UNION ALL " +
            "  SELECT d.id FROM departments d " +
            "  INNER JOIN dept_tree dt ON d.parent_id = dt.id" +
            ") SELECT id FROM dept_tree", nativeQuery = true)
    List<Long> findDepartmentAndChildrenIds(@Param("deptId") Long departmentId);

    /**
     * 检查部门是否有子部门
     * @param departmentId 部门ID
     * @return 是否有子部门
     */
    @Query("SELECT CASE WHEN COUNT(d) > 0 THEN true ELSE false END FROM Department d WHERE d.parentDepartment.id = :deptId")
    boolean hasChildren(@Param("deptId") Long departmentId);

    /**
     * 检查部门是否有员工（支持多部门）
     * @param departmentId 部门ID
     * @return 是否有员工
     */
    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM User u JOIN u.departments d WHERE d.id = :deptId")
    boolean hasUsers(@Param("deptId") Long departmentId);
}