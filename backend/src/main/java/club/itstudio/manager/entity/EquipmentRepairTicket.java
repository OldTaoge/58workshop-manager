package club.itstudio.manager.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "equipment_repair_tickets", indexes = {
        @Index(name = "idx_repair_equipment_status", columnList = "equipment_id,status")
})
public class EquipmentRepairTicket {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipment_id", nullable = false)
    @JsonIgnoreProperties({"managers", "hibernateLazyInitializer", "handler"})
    private Equipment equipment;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usage_record_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private EquipmentUsageRecord usageRecord;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reported_by", nullable = false)
    @JsonIgnoreProperties({"password", "departments", "managedRooms", "managedEquipment"})
    private User reportedBy;
    @Column(nullable = false, length = 50)
    private String status = "OPEN"; // OPEN, IN_PROGRESS, CLOSED
    @Column(nullable = false, length = 500)
    private String issue;
    @Column(length = 500)
    private String resolution;
    @Column(length = 50)
    private String outcome; // RESTORED, RETIRED
    @CreationTimestamp @Column(updatable = false)
    private LocalDateTime createdAt;
    @UpdateTimestamp private LocalDateTime updatedAt;
    private LocalDateTime closedAt;
}
