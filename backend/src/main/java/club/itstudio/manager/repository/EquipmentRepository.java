package club.itstudio.manager.repository;

import club.itstudio.manager.entity.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, Long> {

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("SELECT e FROM Equipment e WHERE e.id = :id")
    Optional<Equipment> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") Long id);

    Optional<Equipment> findByEquipmentCode(String equipmentCode);

    List<Equipment> findByStatus(String status);

    List<Equipment> findByCategory(String category);

    List<Equipment> findByEquipmentNameContaining(String keyword);

    List<Equipment> findByLocation(String location);

    @Query("SELECT DISTINCT e FROM Equipment e LEFT JOIN FETCH e.managers")
    List<Equipment> findAllWithManagers();
}
