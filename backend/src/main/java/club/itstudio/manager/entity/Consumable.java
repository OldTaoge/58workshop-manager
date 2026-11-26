package club.itstudio.manager.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 耗材实体类 (支持借用/归还)
 */
@Data
@Entity
@Table(name = "consumables")
public class Consumable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String itemCode; // 物品编码

    @Column(nullable = false, length = 100)
    private String name; // 物品名称

    @Column(length = 100)
    private String category; // 分类

    @Column(length = 100)
    private String model; // 型号

    @Column(length = 500)
    private String specifications; // 规格

    @Column(length = 20)
    private String unit; // 单位（如：个、包、盒）

    @Column(nullable = false)
    private Integer totalQuantity; // 总库存数量

    @Column(nullable = false)
    private Integer availableQuantity; // 可用数量

    @Column(nullable = false)
    private Integer warningStock; // 预警库存

    @Column(length = 20)
    private String inventoryMode = "RETURNABLE"; // CONSUMABLE 领用，RETURNABLE 借还

    @Column(length = 100)
    private String location; // 存放位置

    @Column(length = 500)
    private String description; // 描述

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (this.availableQuantity == null) {
            this.availableQuantity = this.totalQuantity;
        }
    }
}
