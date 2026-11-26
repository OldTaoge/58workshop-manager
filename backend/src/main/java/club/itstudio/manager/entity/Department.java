package club.itstudio.manager.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * 部门实体类
 */
@Data
@Entity
@org.hibernate.annotations.DynamicUpdate
@Table(name = "departments")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@EqualsAndHashCode(exclude = {"parentDepartment", "childDepartments", "users", "manager"})
@ToString(exclude = {"parentDepartment", "childDepartments", "users", "manager"})
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 部门编码，唯一标识
     */
    @Column(unique = true, nullable = false, length = 50)
    private String deptCode;

    /**
     * 部门名称
     */
    @Column(nullable = false, length = 100)
    private String deptName;

    /**
     * 部门描述
     */
    @Column(length = 255)
    private String description;

    /**
     * 部门层级（1为顶级部门）
     */
    @Column(nullable = false)
    private Integer level = 1;

    /**
     * 排序号
     */
    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    /**
     * 上级部门
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    @JsonIgnoreProperties({"childDepartments", "users"})
    private Department parentDepartment;

    /**
     * 子部门列表
     */
    @OneToMany(mappedBy = "parentDepartment", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"parentDepartment", "users"})
    private Set<Department> childDepartments = new HashSet<>();

    /**
     * 部门负责人
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    @JsonIgnoreProperties({"department", "managedRooms", "managedEquipment", "password"})
    private User manager;

    /**
     * 部门成员（多对多关系）
     */
    @ManyToMany(mappedBy = "departments", fetch = FetchType.LAZY)
    @JsonIgnore
    private Set<User> users = new HashSet<>();

    /**
     * 部门状态（true: 启用, false: 停用）
     */
    @Column(nullable = false)
    private Boolean active = true;

    /**
     * 联系电话
     */
    @Column(length = 20)
    private String phone;

    /**
     * 办公地址
     */
    @Column(length = 200)
    private String address;

    /**
     * 创建时间
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (sortOrder == null) {
            sortOrder = 0;
        }
        if (level == null) {
            level = 1;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * 添加子部门
     */
    public void addChildDepartment(Department child) {
        childDepartments.add(child);
        child.setParentDepartment(this);
        child.setLevel(this.level + 1);
    }

    /**
     * 移除子部门
     */
    public void removeChildDepartment(Department child) {
        childDepartments.remove(child);
        child.setParentDepartment(null);
    }

    /**
     * 添加部门成员（支持多部门）
     */
    public void addUser(User user) {
        users.add(user);
        if (user.getDepartments() == null) {
            user.setDepartments(new java.util.HashSet<>());
        }
        user.getDepartments().add(this);
    }

    /**
     * 移除部门成员（支持多部门）
     */
    public void removeUser(User user) {
        users.remove(user);
        if (user.getDepartments() != null) {
            user.getDepartments().remove(this);
        }
    }

    /**
     * 获取完整的部门路径（从根部门到当前部门）
     */
    @Transient
    public String getFullPath() {
        if (parentDepartment == null) {
            return deptName;
        }
        return parentDepartment.getFullPath() + " / " + deptName;
    }

    /**
     * 获取部门员工数量
     */
    @Transient
    public int getUserCount() {
        return users != null ? users.size() : 0;
    }

    /**
     * 获取子部门数量
     */
    @Transient
    public int getChildCount() {
        return childDepartments != null ? childDepartments.size() : 0;
    }
}
