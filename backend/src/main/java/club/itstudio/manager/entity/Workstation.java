package club.itstudio.manager.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 工位实体。
 * 工位属于房间，第一版仅维护台账和当前使用人，不参与预约。
 */
@Data
@EqualsAndHashCode(exclude = {"room", "assignedUser", "department"})
@Entity
@Table(name = "workstations", indexes = {
        @Index(name = "idx_workstation_room", columnList = "room_id"),
        @Index(name = "idx_workstation_status", columnList = "status"),
        @Index(name = "idx_workstation_assigned_user", columnList = "assigned_user_id")
})
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Workstation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "workstation_code", nullable = false, unique = true, length = 50)
    private String workstationCode;

    @Column(name = "workstation_name", nullable = false, length = 100)
    private String workstationName;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "managers"})
    private Room room;

    @Column(length = 100)
    private String location;

    @Column(nullable = false, length = 50)
    private String status = "AVAILABLE"; // AVAILABLE, OCCUPIED, MAINTENANCE, UNAVAILABLE

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_user_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "managedRooms",
            "managedEquipment", "departments"})
    private User assignedUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "users", "parentDepartment",
            "childDepartments", "manager"})
    private Department department;

    @Column(length = 500)
    private String description;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
