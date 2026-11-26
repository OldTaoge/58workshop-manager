package club.itstudio.manager.repository;

import club.itstudio.manager.entity.EquipmentRepairTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EquipmentRepairTicketRepository extends JpaRepository<EquipmentRepairTicket, Long> {
    List<EquipmentRepairTicket> findByStatusOrderByCreatedAtDesc(String status);
    List<EquipmentRepairTicket> findByEquipmentIdOrderByCreatedAtDesc(Long equipmentId);
    boolean existsByEquipmentIdAndStatusIn(Long equipmentId, List<String> statuses);
}
