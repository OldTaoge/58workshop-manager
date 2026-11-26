package club.itstudio.manager.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/** Explicit personal access. Reservation participants never write to this table. */
@Data
@Entity
@Table(name = "door_personal_grants", indexes = {
        @Index(name = "idx_personal_grant_device", columnList = "access_control_id"),
        @Index(name = "idx_personal_grant_user", columnList = "user_id")})
public class DoorPersonalGrant {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "access_control_id", nullable = false)
    private AccessControl accessControl;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "user_id", nullable = false)
    private User user;
    private LocalDateTime validFrom;
    private LocalDateTime validUntil;
    private LocalDateTime revokedAt;
    @Column(nullable = false) private LocalDateTime createdAt = LocalDateTime.now();
    private Long grantedBy;
    @Column(length = 500) private String reason;
}
