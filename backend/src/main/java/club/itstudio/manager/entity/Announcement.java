package club.itstudio.manager.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 公告实体类
 */
@Data
@Entity
@Table(name = "announcements")
public class Announcement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title; // 公告标题

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content; // 公告内容

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "managedRooms", "managedEquipment"})
    private User author; // 发布者

    @Column(length = 20)
    private String priority = "NORMAL"; // 优先级：HIGH, NORMAL, LOW

    @Column(length = 20)
    private String status = "PUBLISHED"; // 状态：PUBLISHED, DRAFT

    @Column(nullable = false)
    private LocalDateTime publishTime; // 发布时间

    @Column
    private LocalDateTime expireTime; // 过期时间（可选）

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (this.publishTime == null) {
            this.publishTime = LocalDateTime.now();
        }
    }
}

