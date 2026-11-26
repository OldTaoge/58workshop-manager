package club.itstudio.manager.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 门禁事件实体类
 * 用于记录门禁系统的访问事件
 */
@Data
@Entity
@Table(name = "access_events", indexes = {
    @Index(name = "idx_access_control_id", columnList = "access_control_id"),
    @Index(name = "idx_employee_no", columnList = "employee_no"),
    @Index(name = "idx_access_event_user_id", columnList = "user_id"),
    @Index(name = "idx_event_time", columnList = "event_time"),
    @Index(name = "uk_access_control_device_event", columnList = "access_control_id,device_event_key", unique = true)
})
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class AccessEvent {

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
     * 门禁编号
     */
    @Column(length = 50)
    private String accessCode;

    /**
     * 员工编号（用户名）
     */
    @Column(name = "employee_no", length = 50, nullable = false)
    private String employeeNo;

    /**
     * 门禁人员对应的系统用户。
     * 设备端 employeeNo 使用 users.id，无法匹配时保留原始员工号。
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private User user;

    @Column(name = "user_id", insertable = false, updatable = false)
    private Long userId;

    /**
     * 用户姓名
     */
    @Column(length = 100)
    private String name;

    /**
     * 事件时间
     */
    @Column(name = "event_time", nullable = false)
    private LocalDateTime eventTime;

    /**
     * 事件类型
     * 例如: entry, exit, denied, etc.
     */
    @Column(name = "event_type", length = 50)
    private String eventType;

    /**
     * 门号
     */
    @Column(name = "door_no", length = 50)
    private String doorNo;

    /**
     * 事件结果
     * 例如: success, denied, error
     */
    @Column(length = 50)
    private String result;

    /**
     * 备注信息
     */
    @Column(length = 500)
    private String remark;

    /**
     * 记录创建时间
     */
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * 设备侧事件唯一键，用于重复轮询时的幂等去重。
     * 优先使用设备返回的 serialNo；没有时由采集端生成稳定摘要。
     */
    @Column(name = "device_event_key", length = 160)
    private String deviceEventKey;
}

