package club.itstudio.manager.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 门禁用户同步记录实体
 * 记录每个用户在门禁设备上的同步状态
 */
@Data
@Entity
@Table(name = "door_user_sync_records", indexes = {
    @Index(name = "idx_access_control_user", columnList = "access_control_id,user_id", unique = true),
    @Index(name = "idx_sync_status", columnList = "sync_status"),
    @Index(name = "idx_user_id", columnList = "user_id")
})
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class DoorUserSyncRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 关联的门禁设备
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "access_control_id", nullable = false)
    @JsonIgnoreProperties({"rooms", "allowedDepartments", "allowedUsers"})
    private AccessControl accessControl;

    @Column(name = "access_control_id", insertable = false, updatable = false)
    private Long accessControlId;

    /**
     * 关联的用户
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnoreProperties({"password", "managedRooms", "managedEquipment", "departments"})
    private User user;

    @Column(name = "user_id", insertable = false, updatable = false)
    private Long userId;

    /**
     * 同步状态
     * PENDING: 待同步
     * SYNCING: 同步中
     * SUCCESS: 同步成功
     * FAILED: 同步失败
     * REMOVED: 已移除（用户不再有权限）
     */
    @Column(name = "sync_status", nullable = false, length = 20)
    private String syncStatus = "PENDING";

    @Column(nullable = false, columnDefinition = "bigint default 0")
    private long syncRevision = 0;

    @Column(length = 64)
    private String authorizationKey;
    private LocalDateTime authorizationStart;
    private LocalDateTime authorizationEnd;

    /**
     * 同步错误信息
     */
    @Column(name = "error_message", length = 500)
    private String errorMessage;

    /**
     * 最后同步时间
     */
    @Column(name = "last_sync_time")
    private LocalDateTime lastSyncTime;

    /**
     * 同步尝试次数
     */
    @Column(name = "retry_count")
    private Integer retryCount = 0;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

