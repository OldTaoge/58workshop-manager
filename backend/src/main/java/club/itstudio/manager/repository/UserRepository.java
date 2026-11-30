package club.itstudio.manager.repository;

import club.itstudio.manager.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    Optional<User> findByOucId(String oucId);
    Optional<User> findByExternalIdAndAuthProvider(String externalId, String authProvider);
    boolean existsByUsername(String username);
    boolean existsByOucId(String oucId);
    List<User> findByFullName(String fullName);
    List<User> findByFullNameAndActiveTrue(String fullName);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM User u WHERE u.oucId = :oucId")
    Optional<User> findByOucIdForUpdate(@Param("oucId") String oucId);

    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM User u JOIN u.managedRooms r WHERE u.id = :userId AND r.id = :roomId")
    boolean hasManagedRoom(@Param("userId") Long userId, @Param("roomId") Long roomId);

    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM User u JOIN u.managedEquipment e WHERE u.id = :userId AND e.id = :equipmentId")
    boolean hasManagedEquipment(@Param("userId") Long userId, @Param("equipmentId") Long equipmentId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM User u WHERE u.role = club.itstudio.manager.entity.UserRole.SYSTEM_ADMIN AND u.active = true ORDER BY u.id")
    List<User> findEnabledAdministratorsForUpdate();
}

