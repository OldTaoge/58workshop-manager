package club.itstudio.manager.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 耗材借用记录实体类
 */
@Data
@Entity
@Table(name = "consumable_records")
public class ConsumableRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consumable_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Consumable consumable;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Department department;

    @Column(nullable = false)
    private Integer quantity; // 借用数量

    @Column
    private Integer returnedQuantity = 0;

    @Column(length = 500)
    private String purpose; // 用途

    @Column(nullable = false)
    private LocalDateTime startTime; // 借用开始时间

    @Column
    private LocalDateTime endTime; // 归还时间

    @Column(length = 50)
    private String status = "BORROWED"; // BORROWED, PARTIAL_RETURN, RETURNED, CONSUMED

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

}
