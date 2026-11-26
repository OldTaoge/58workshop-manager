package club.itstudio.manager.service;

import club.itstudio.manager.entity.*;
import club.itstudio.manager.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class EquipmentRepairService {
    private final EquipmentRepairTicketRepository tickets;
    private final EquipmentRepository equipmentRepository;
    private final UserRepository users;
    private final EquipmentUsageRecordRepository usageRecords;
    private final CurrentUserService currentUserService;

    public EquipmentRepairService(EquipmentRepairTicketRepository tickets, EquipmentRepository equipmentRepository,
                                  UserRepository users, EquipmentUsageRecordRepository usageRecords, CurrentUserService currentUserService) {
        this.tickets = tickets; this.equipmentRepository = equipmentRepository; this.users = users; this.usageRecords = usageRecords; this.currentUserService = currentUserService;
    }
    public List<EquipmentRepairTicket> list(String status, Long equipmentId, User actor) {
        if (equipmentId != null) return tickets.findByEquipmentIdOrderByCreatedAtDesc(equipmentId);
        return status == null || status.isBlank() ? tickets.findAll(org.springframework.data.domain.Sort.by("createdAt").descending()) : tickets.findByStatusOrderByCreatedAtDesc(status);
    }
    public EquipmentRepairTicket report(Long equipmentId, String issue, User actor, Long usageId) {
        if (issue == null || issue.isBlank()) throw new IllegalArgumentException("维修问题不能为空");
        Equipment equipment = equipmentRepository.findByIdForUpdate(equipmentId).orElseThrow(() -> new RuntimeException("设备不存在"));
        if (!currentUserService.canManageEquipment(actor, equipment) && usageId == null && !"IN_USE".equals(equipment.getStatus())) throw new AccessDeniedException("您没有为该设备报修的权限");
        EquipmentRepairTicket ticket = new EquipmentRepairTicket(); ticket.setEquipment(equipment); ticket.setReportedBy(actor); ticket.setIssue(issue.trim());
        if (usageId != null) {
            usageRecords.findById(usageId).ifPresent(ticket::setUsageRecord);
        }
        equipment.setStatus("MAINTENANCE"); equipmentRepository.save(equipment); return tickets.save(ticket);
    }
    public EquipmentRepairTicket update(Long id, String status, String resolution, String outcome, User actor) {
        EquipmentRepairTicket ticket = tickets.findById(id).orElseThrow(() -> new RuntimeException("维修工单不存在"));
        if (!currentUserService.canManageEquipment(actor, ticket.getEquipment())) throw new AccessDeniedException("您没有处理该设备维修的权限");
        if (!List.of("OPEN", "IN_PROGRESS", "CLOSED").contains(status)) throw new IllegalArgumentException("维修状态无效");
        ticket.setStatus(status); ticket.setResolution(resolution); ticket.setOutcome(outcome);
        Equipment equipment = equipmentRepository.findByIdForUpdate(ticket.getEquipment().getId()).orElseThrow();
        if ("CLOSED".equals(status)) {
            if (!List.of("RESTORED", "RETIRED").contains(outcome)) throw new IllegalArgumentException("关闭工单必须选择恢复使用或报废");
            ticket.setClosedAt(LocalDateTime.now()); equipment.setStatus("RESTORED".equals(outcome) ? "AVAILABLE" : "RETIRED"); equipmentRepository.save(equipment);
        }
        return tickets.save(ticket);
    }
}
