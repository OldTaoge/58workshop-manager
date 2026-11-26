package club.itstudio.manager.repository;

import club.itstudio.manager.entity.Room;
import club.itstudio.manager.entity.RoomReservation;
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
public interface RoomReservationRepository extends JpaRepository<RoomReservation, Long> {
    long countByCoReserversContaining(club.itstudio.manager.entity.User user);

    List<RoomReservation> findByRoom(Room room);

    List<RoomReservation> findByUser(User user);

    /**
     * 统计用户的预约数量
     */
    long countByUserId(Long userId);

    /**
     * 查找用户作为共同预约人的预约
     */
    List<RoomReservation> findByCoReserversContaining(User user);

    // 查询用户作为主预约人或共同预约人的所有预约
    @Query("SELECT DISTINCT r FROM RoomReservation r " +
           "LEFT JOIN r.coReservers c " +
           "WHERE r.user = :user OR c = :user")
    List<RoomReservation> findByUserOrCoReserver(@Param("user") User user);

    @Query("SELECT DISTINCT r FROM RoomReservation r LEFT JOIN r.coReservers c WHERE r.user = :user OR c = :user")
    Page<RoomReservation> findPageByUserOrCoReserver(@Param("user") User user, Pageable pageable);

    List<RoomReservation> findByStatus(String status);

    @Query("SELECT DISTINCT r FROM RoomReservation r LEFT JOIN FETCH r.coReservers " +
            "WHERE r.room.id IN :roomIds AND r.status IN ('CONFIRMED', 'IN_USE') " +
            "AND r.startTime <= :now AND r.endTime > :now")
    List<RoomReservation> findEffectiveDoorReservations(@Param("roomIds") java.util.Set<Long> roomIds,
                                                       @Param("now") LocalDateTime now);

    @Query("SELECT r FROM RoomReservation r WHERE r.room.id = :roomId " +
           "AND r.status NOT IN ('CANCELLED', 'COMPLETED') " +
           "AND r.startTime < :endTime AND r.endTime > :startTime")
    List<RoomReservation> findConflictingReservations(
            @Param("roomId") Long roomId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    @Query("SELECT r FROM RoomReservation r WHERE r.startTime < :endDate AND r.endTime > :startDate")
    List<RoomReservation> findByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    @Query("SELECT r FROM RoomReservation r WHERE r.status IN ('PENDING', 'CONFIRMED', 'IN_USE') " +
           "AND r.startTime < :endTime AND r.endTime > :startTime ORDER BY r.startTime")
    List<RoomReservation> findOccupancy(@Param("startTime") LocalDateTime startTime,
                                      @Param("endTime") LocalDateTime endTime);

    @Query("SELECT r FROM RoomReservation r WHERE r.status IN ('PENDING', 'CONFIRMED', 'IN_USE', 'COMPLETED') " +
           "AND r.startTime < :endTime AND r.endTime > :startTime ORDER BY r.startTime")
    List<RoomReservation> findSchedule(@Param("startTime") LocalDateTime startTime,
                                       @Param("endTime") LocalDateTime endTime);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM RoomReservation r WHERE r.id = :id")
    java.util.Optional<RoomReservation> findByIdForUpdate(@Param("id") Long id);
}
