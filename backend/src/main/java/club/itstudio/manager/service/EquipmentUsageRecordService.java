package club.itstudio.manager.service;

import club.itstudio.manager.entity.Equipment;
import club.itstudio.manager.entity.EquipmentUsageRecord;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.repository.EquipmentRepository;
import club.itstudio.manager.repository.EquipmentUsageRecordRepository;
import club.itstudio.manager.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class EquipmentUsageRecordService {

    @Autowired
    private EquipmentUsageRecordRepository usageRecordRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EquipmentRepairService repairService;

    @Autowired
    private CurrentUserService currentUserService;

    public List<EquipmentUsageRecord> getAllUsageRecords(User actor, boolean canManage) {
        return filterAccessibleRecords(usageRecordRepository.findAll(), actor, canManage);
    }

    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<EquipmentUsageRecord> getUsagePage(User actor, boolean canManage, org.springframework.data.domain.Pageable pageable) {
        return canManage ? usageRecordRepository.findAll(pageable) : usageRecordRepository.findByUser(actor, pageable);
    }

    public Optional<EquipmentUsageRecord> getUsageRecordById(Long id, User actor, boolean canManage) {
        return usageRecordRepository.findById(id)
                .filter(record -> canManage || record.getUser().getId().equals(actor.getId()));
    }

    public List<EquipmentUsageRecord> getUsageRecordsByEquipment(Long equipmentId, User actor, boolean canManage) {
        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new RuntimeException("设备不存在，ID：" + equipmentId));
        return filterAccessibleRecords(usageRecordRepository.findByEquipment(equipment), actor, canManage);
    }

    public List<EquipmentUsageRecord> getUsageRecordsByUser(Long userId, User actor, boolean canManage) {
        if (!canManage && !actor.getId().equals(userId)) {
            throw new AccessDeniedException("You can only view your own usage records");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在，ID：" + userId));
        return usageRecordRepository.findByUser(user);
    }

    public List<EquipmentUsageRecord> getUsageRecordsByDepartment(String department, User actor, boolean canManage) {
        return filterAccessibleRecords(usageRecordRepository.findByUserDepartment(department), actor, canManage);
    }

    public List<EquipmentUsageRecord> getUsageRecordsByDateRange(LocalDateTime startDate, LocalDateTime endDate,
                                                                  User actor, boolean canManage) {
        return filterAccessibleRecords(usageRecordRepository.findByDateRange(startDate, endDate), actor, canManage);
    }

    public List<EquipmentUsageRecord> getActiveUsageRecords(Long equipmentId, User actor, boolean canManage) {
        return filterAccessibleRecords(usageRecordRepository.findActiveUsageByEquipment(equipmentId), actor, canManage);
    }

    public EquipmentUsageRecord createUsageRecord(EquipmentUsageRecord usageRecord, User actor, boolean canManage) {
        // 验证设备是否存在
        Equipment equipment = equipmentRepository.findByIdForUpdate(usageRecord.getEquipment().getId())
                .orElseThrow(() -> new RuntimeException("设备不存在，ID：" + usageRecord.getEquipment().getId()));
        if (canManage && !currentUserService.canManageEquipment(actor, equipment)) throw new AccessDeniedException("您没有管理该设备的权限");

        // 检查设备是否可用
        if (!"AVAILABLE".equals(equipment.getStatus())) {
            throw new RuntimeException("设备当前不可用，状态：" + equipment.getStatus());
        }

        // 检查是否有正在进行的使用记录
        List<EquipmentUsageRecord> activeRecords = usageRecordRepository.findActiveUsageByEquipment(equipment.getId());
        if (!activeRecords.isEmpty()) {
            throw new RuntimeException("该设备当前正在使用中");
        }

        Long requestedUserId = usageRecord.getUser() != null ? usageRecord.getUser().getId() : null;
        Long userId = canManage && requestedUserId != null ? requestedUserId : actor.getId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在，ID：" + userId));
        if (Boolean.FALSE.equals(user.getActive())) {
            throw new RuntimeException("用户已被停用，无法创建使用记录");
        }

        usageRecord.setEquipment(equipment);
        usageRecord.setUser(user);
        usageRecord.setStatus("IN_PROGRESS");

        // 更新设备状态
        equipment.setStatus("IN_USE");
        equipmentRepository.save(equipment);

        return usageRecordRepository.save(usageRecord);
    }

    public EquipmentUsageRecord updateUsageRecord(Long id, EquipmentUsageRecord recordDetails) { return updateUsageRecord(id, recordDetails, null); }
    public EquipmentUsageRecord updateUsageRecord(Long id, EquipmentUsageRecord recordDetails, User actor) {
        EquipmentUsageRecord record = usageRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("使用记录不存在，ID：" + id));
        if (actor != null && !currentUserService.canManageEquipment(actor, record.getEquipment())) throw new AccessDeniedException("您没有管理该设备使用记录的权限");

        if (recordDetails.getUser() != null && recordDetails.getUser().getId() != null) {
            User user = userRepository.findById(recordDetails.getUser().getId())
                    .orElseThrow(() -> new RuntimeException("用户不存在，ID：" + recordDetails.getUser().getId()));
            if (Boolean.FALSE.equals(user.getActive())) {
                throw new RuntimeException("用户已被停用，无法更新使用记录");
            }
            record.setUser(user);
        }

        record.setStartTime(recordDetails.getStartTime());
        record.setEndTime(recordDetails.getEndTime());
        record.setUsagePurpose(recordDetails.getUsagePurpose());
        record.setStatus(recordDetails.getStatus());
        record.setUsageNotes(recordDetails.getUsageNotes());
        record.setIssues(recordDetails.getIssues());

        return usageRecordRepository.save(record);
    }

    public void deleteUsageRecord(Long id) { deleteUsageRecord(id, null); }
    public void deleteUsageRecord(Long id, User actor) {
        EquipmentUsageRecord record = usageRecordRepository.findById(id).orElseThrow(() -> new RuntimeException("使用记录不存在，ID：" + id));
        if (actor != null && !currentUserService.canManageEquipment(actor, record.getEquipment())) throw new AccessDeniedException("您没有管理该设备使用记录的权限");
        usageRecordRepository.deleteById(id);
    }

    public EquipmentUsageRecord completeUsageRecord(Long id, String usageNotes, String issues,
                                                     User actor, boolean canManage) {
        EquipmentUsageRecord record = usageRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("使用记录不存在，ID：" + id));

        if (!canManage && !record.getUser().getId().equals(actor.getId())) {
            throw new AccessDeniedException("You can only complete your own usage records");
        }
        if (canManage && !currentUserService.canManageEquipment(actor, record.getEquipment())) throw new AccessDeniedException("您没有管理该设备的权限");
        if (!"IN_PROGRESS".equals(record.getStatus())) {
            throw new RuntimeException("Only in-progress usage records can be completed");
        }

        record.setEndTime(LocalDateTime.now());
        record.setStatus(issues != null && !issues.trim().isEmpty() ? "ABNORMAL" : "COMPLETED");
        record.setUsageNotes(usageNotes);
        record.setIssues(issues);

        // 更新设备状态
        Equipment equipment = record.getEquipment();
        if (issues != null && !issues.trim().isEmpty()) {
            equipment.setStatus("MAINTENANCE");
        } else {
            equipment.setStatus("AVAILABLE");
        }
        equipmentRepository.save(equipment);
        if (issues != null && !issues.trim().isEmpty()) {
            repairService.report(equipment.getId(), issues, actor, record.getId());
        }

        return usageRecordRepository.save(record);
    }

    private List<EquipmentUsageRecord> filterAccessibleRecords(List<EquipmentUsageRecord> records,
                                                                User actor, boolean canManage) {
        if (canManage) {
            return records;
        }
        return records.stream()
                .filter(record -> record.getUser().getId().equals(actor.getId()))
                .toList();
    }
}
