package club.itstudio.manager.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * 门禁实体类
 */
@Data
@EqualsAndHashCode(exclude = {"rooms", "allowedDepartments", "allowedUsers"})
@Entity
@org.hibernate.annotations.DynamicUpdate
@Table(name = "access_controls")
public class AccessControl {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String accessCode; // 门禁编号

    @Column(nullable = false, length = 100)
    private String accessName; // 门禁名称

    @Column(length = 500)
    private String description; // 描述

    @Column(length = 100)
    private String location; // 位置

    @Column(length = 50)
    private String ipAddress; // IP地址

    @Column(nullable = false)
    private Boolean active = true; // 是否启用

    /**
     * 是否需要同步到门禁设备
     */
    @Column(nullable = false)
    private Boolean needSync = false; // 是否需要同步

    /** Persistent outbox marker; the worker rebuilds permissions in a fresh transaction. */
    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean authorizationDirty = false;

    @Column(nullable = false, columnDefinition = "bigint default 0")
    private long authorizationRevision = 0;

    /** 0 = legacy mixed user list; 2 = independent sources with ambiguous links cleared. */
    @Column(nullable = false, columnDefinition = "integer default 0")
    private int authorizationModelVersion = 0;

    /**
     * 最后同步时间
     */
    @Column(name = "last_sync_time")
    private LocalDateTime lastSyncTime;

    /**
     * 最后一条已成功采集的开门事件时间。
     * 与 lastSyncTime 分开，避免用户同步和事件采集互相推进游标。
     */
    @Column(name = "last_event_time")
    private LocalDateTime lastEventTime;

    /**
     * 关联的房间（多对多）
     */
    @ManyToMany
    @JoinTable(
            name = "access_control_rooms",
            joinColumns = @JoinColumn(name = "access_control_id"),
            inverseJoinColumns = @JoinColumn(name = "room_id")
    )
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "managers"})
    private Set<Room> rooms = new HashSet<>();

    /**
     * 允许访问的部门（多对多）
     */
    @ManyToMany
    @JoinTable(
            name = "access_control_departments",
            joinColumns = @JoinColumn(name = "access_control_id"),
            inverseJoinColumns = @JoinColumn(name = "department_id")
    )
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "parentDepartment", "childDepartments", "manager"})
    private Set<Department> allowedDepartments = new HashSet<>();

    /**
     * Legacy mixed list. Cleared after recording device targets; never grants access.
     */
    @ManyToMany
    @JoinTable(
            name = "access_control_users",
            joinColumns = @JoinColumn(name = "access_control_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "managedRooms", "managedEquipment"})
    private Set<User> allowedUsers = new HashSet<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}

