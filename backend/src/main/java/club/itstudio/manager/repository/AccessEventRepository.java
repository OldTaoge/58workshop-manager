package club.itstudio.manager.repository;

import club.itstudio.manager.entity.AccessEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface AccessEventRepository extends JpaRepository<AccessEvent, Long> {
    long countByUserId(Long userId);

    /**
     * 幂等判断设备事件是否已入库。
     */
    boolean existsByAccessControlIdAndDeviceEventKey(Long accessControlId, String deviceEventKey);

    /**
     * 查询某门禁当前最大的事件时间，供采集端回退和补采。
     */
    @Query("SELECT MAX(e.eventTime) FROM AccessEvent e WHERE e.accessControlId = :accessControlId")
    LocalDateTime findMaxEventTimeByAccessControlId(@Param("accessControlId") Long accessControlId);

    /**
     * 根据门禁ID查询事件
     */
    Page<AccessEvent> findByAccessControlIdOrderByEventTimeDesc(Long accessControlId, Pageable pageable);

    /**
     * 根据员工编号查询事件
     */
    Page<AccessEvent> findByEmployeeNoOrderByEventTimeDesc(String employeeNo, Pageable pageable);

    /**
     * 根据系统用户查询事件
     */
    Page<AccessEvent> findByUserIdOrderByEventTimeDesc(Long userId, Pageable pageable);

    /**
     * 根据时间范围查询事件
     */
    @Query("SELECT e FROM AccessEvent e WHERE e.eventTime BETWEEN :startTime AND :endTime ORDER BY e.eventTime DESC")
    Page<AccessEvent> findByEventTimeBetween(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable
    );

    /**
     * 根据门禁ID和时间范围查询事件
     */
    @Query("SELECT e FROM AccessEvent e WHERE e.accessControlId = :accessControlId " +
           "AND e.eventTime BETWEEN :startTime AND :endTime ORDER BY e.eventTime DESC")
    Page<AccessEvent> findByAccessControlIdAndEventTimeBetween(
            @Param("accessControlId") Long accessControlId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable
    );

    /**
     * 根据事件类型查询
     */
    Page<AccessEvent> findByEventTypeOrderByEventTimeDesc(String eventType, Pageable pageable);

    /**
     * 统计指定时间范围内的事件数量
     */
    @Query("SELECT COUNT(e) FROM AccessEvent e WHERE e.eventTime BETWEEN :startTime AND :endTime")
    Long countByEventTimeBetween(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
}

