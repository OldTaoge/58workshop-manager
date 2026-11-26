package club.itstudio.manager.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@EqualsAndHashCode(exclude = {"managers"})
@Entity
@Table(name = "equipment")
public class Equipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String equipmentCode;

    @Column(nullable = false, length = 100)
    private String equipmentName;

    @Column(length = 100)
    private String category;

    @Column(length = 100)
    private String model;

    @Column(length = 500)
    private String specifications;

    @Column(length = 100)
    private String manufacturer;

    private LocalDateTime purchaseDate;

    @Column(length = 100)
    private String location;

    @Column(length = 50)
    private String status = "AVAILABLE"; // AVAILABLE, IN_USE, MAINTENANCE, DAMAGED, RETIRED

    @Column(length = 500)
    private String description;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @ManyToMany(mappedBy = "managedEquipment")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "managedRooms", "managedEquipment", "password"})
    private Set<User> managers;
}
