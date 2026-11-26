package club.itstudio.manager.repository;

import club.itstudio.manager.entity.AccessControl;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.entity.Department;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AccessControlRepository extends JpaRepository<AccessControl, Long> {

    boolean existsByAccessCodeIgnoreCase(String accessCode);

    /**
     * 查找允许该用户通行的门禁
     */
    List<AccessControl> findByAllowedUsersContaining(User user);
    long countByAllowedDepartmentsContaining(Department department);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM AccessControl a ORDER BY a.id")
    List<AccessControl> findAllForUpdate();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM AccessControl a WHERE a.id = :id")
    Optional<AccessControl> findByIdForUpdate(@Param("id") Long id);
}

