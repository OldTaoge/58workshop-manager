package club.itstudio.manager.repository;

import club.itstudio.manager.entity.Workstation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface WorkstationRepository extends JpaRepository<Workstation, Long> {

    Optional<Workstation> findByWorkstationCode(String workstationCode);

    Optional<Workstation> findById(Long id);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("SELECT w FROM Workstation w WHERE w.id = :id")
    Optional<Workstation> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") Long id);

    boolean existsByWorkstationCode(String workstationCode);

    boolean existsByRoomId(Long roomId);

    List<Workstation> findByRoomId(Long roomId);

    List<Workstation> findByRoomIdInAndAssignedUserIsNotNull(Set<Long> roomIds);

    List<Workstation> findByStatus(String status);

    List<Workstation> findByAssignedUserId(Long userId);
    long countByAssignedUserId(Long userId);
    long countByDepartmentId(Long departmentId);

    @Query("""
            SELECT w FROM Workstation w
            WHERE (:roomId IS NULL OR w.room.id = :roomId)
              AND (:status IS NULL OR w.status = :status)
              AND (:assignedUserId IS NULL OR w.assignedUser.id = :assignedUserId)
              AND (:keyword IS NULL OR LOWER(w.workstationCode) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(w.workstationName) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY w.workstationCode ASC
            """)
    Page<Workstation> search(
            @Param("roomId") Long roomId,
            @Param("status") String status,
            @Param("assignedUserId") Long assignedUserId,
            @Param("keyword") String keyword,
            Pageable pageable);
}
