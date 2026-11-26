package club.itstudio.manager.repository;

import club.itstudio.manager.entity.Equipment;
import club.itstudio.manager.entity.EquipmentUsageRecord;
import club.itstudio.manager.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface EquipmentUsageRecordRepository extends JpaRepository<EquipmentUsageRecord, Long> {

    List<EquipmentUsageRecord> findByEquipment(Equipment equipment);

    List<EquipmentUsageRecord> findByUser(User user);
    Page<EquipmentUsageRecord> findByUser(User user, Pageable pageable);

    /**
     * 统计用户的设备使用记录数量
     */
    long countByUserId(Long userId);

    List<EquipmentUsageRecord> findByStatus(String status);

    @Query("SELECT DISTINCT r FROM EquipmentUsageRecord r JOIN r.user.departments d WHERE d.deptName = :department")
    List<EquipmentUsageRecord> findByUserDepartment(@Param("department") String department);

    @Query("SELECT r FROM EquipmentUsageRecord r WHERE r.equipment.id = :equipmentId " +
           "AND r.status = 'IN_PROGRESS'")
    List<EquipmentUsageRecord> findActiveUsageByEquipment(@Param("equipmentId") Long equipmentId);

    @Query("SELECT r FROM EquipmentUsageRecord r WHERE r.startTime >= :startDate AND r.startTime <= :endDate")
    List<EquipmentUsageRecord> findByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}
