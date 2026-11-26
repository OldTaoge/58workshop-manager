package club.itstudio.manager.repository;

import club.itstudio.manager.entity.ConsumableRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsumableRecordRepository extends JpaRepository<ConsumableRecord, Long> {
    java.util.List<ConsumableRecord> findByConsumableId(Long consumableId);
    java.util.List<ConsumableRecord> findByUserIdOrderByStartTimeDesc(Long userId);

    /**
     * 统计用户的耗材借用记录数量
     */
    long countByUserId(Long userId);
    long countByDepartmentId(Long departmentId);
}

