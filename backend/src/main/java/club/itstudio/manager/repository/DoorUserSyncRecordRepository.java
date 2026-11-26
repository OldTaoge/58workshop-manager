package club.itstudio.manager.repository;

import club.itstudio.manager.entity.DoorUserSyncRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoorUserSyncRecordRepository extends JpaRepository<DoorUserSyncRecord, Long> {
    @Query("SELECT r.accessControl.id FROM DoorUserSyncRecord r WHERE r.id = :id")
    Optional<Long> findControlId(@Param("id") Long id);

    /**
     * 根据门禁ID和用户ID查找记录
     */
    Optional<DoorUserSyncRecord> findByAccessControlIdAndUserId(Long accessControlId, Long userId);

    /**
     * 根据门禁ID查找所有记录
     */
    List<DoorUserSyncRecord> findByAccessControlId(Long accessControlId);

    /**
     * 根据门禁ID和同步状态查找记录
     */
    List<DoorUserSyncRecord> findByAccessControlIdAndSyncStatus(Long accessControlId, String syncStatus);

    /**
     * 根据用户ID查找所有记录
     */
    List<DoorUserSyncRecord> findByUserId(Long userId);

    /**
     * 统计用户的门禁同步记录数量
     */
    long countByUserId(Long userId);

    /**
     * 删除门禁的所有同步记录
     */
    @Modifying
    @Query("DELETE FROM DoorUserSyncRecord r WHERE r.accessControlId = :accessControlId")
    void deleteByAccessControlId(@Param("accessControlId") Long accessControlId);

    /**
     * 删除指定门禁和用户的同步记录
     */
    @Modifying
    @Query("DELETE FROM DoorUserSyncRecord r WHERE r.accessControlId = :accessControlId AND r.userId = :userId")
    void deleteByAccessControlIdAndUserId(@Param("accessControlId") Long accessControlId, @Param("userId") Long userId);

    /**
     * 统计门禁的同步状态
     */
    @Query("SELECT r.syncStatus, COUNT(r) FROM DoorUserSyncRecord r WHERE r.accessControlId = :accessControlId GROUP BY r.syncStatus")
    List<Object[]> countByAccessControlIdGroupByStatus(@Param("accessControlId") Long accessControlId);
}

