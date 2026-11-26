package club.itstudio.manager.repository;

import club.itstudio.manager.entity.Consumable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsumableRepository extends JpaRepository<Consumable, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("SELECT c FROM Consumable c WHERE c.id = :id")
    java.util.Optional<Consumable> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") Long id);
}

