package club.itstudio.manager.service;

import club.itstudio.manager.entity.Consumable;
import club.itstudio.manager.entity.ConsumableRecord;
import club.itstudio.manager.entity.Department;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.repository.ConsumableRecordRepository;
import club.itstudio.manager.repository.ConsumableRepository;
import club.itstudio.manager.repository.DepartmentRepository;
import club.itstudio.manager.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ConsumableService {

    @Autowired
    private ConsumableRepository consumableRepository;

    @Autowired
    private ConsumableRecordRepository consumableRecordRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    public List<Consumable> findAll() {
        return consumableRepository.findAll();
    }

    public org.springframework.data.domain.Page<Consumable> findPage(org.springframework.data.domain.Pageable pageable) {
        return consumableRepository.findAll(pageable);
    }

    public Consumable findById(Long id) {
        return consumableRepository.findById(id).orElseThrow(() -> new RuntimeException("Consumable not found"));
    }

    public Consumable save(Consumable consumable) {
        if (consumable.getInventoryMode() == null || consumable.getInventoryMode().isBlank()) consumable.setInventoryMode("RETURNABLE");
        if (consumable.getAvailableQuantity() == null) {
            consumable.setAvailableQuantity(consumable.getTotalQuantity());
        } else if (consumable.getAvailableQuantity() > consumable.getTotalQuantity()) {
            consumable.setAvailableQuantity(consumable.getTotalQuantity());
        } else if (consumable.getAvailableQuantity() < 0) {
            consumable.setAvailableQuantity(0);
        }
        return consumableRepository.save(consumable);
    }

    public void deleteById(Long id) {
        consumableRepository.deleteById(id);
    }

    @Transactional
    public ConsumableRecord borrowConsumable(Long consumableId, Long userId, Long departmentId, int quantity, String purpose) {
        Consumable consumable = consumableRepository.findByIdForUpdate(consumableId)
                .orElseThrow(() -> new RuntimeException("Consumable not found"));
        if (quantity <= 0) {
            throw new RuntimeException("Quantity must be greater than zero");
        }

        User user = null;
        Department department = null;

        if (userId != null) {
            user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        }
        if (departmentId != null) {
            department = departmentRepository.findById(departmentId).orElseThrow(() -> new RuntimeException("Department not found"));
        }

        if (user == null && department == null) {
            throw new RuntimeException("Either user or department must be provided");
        }

        if (consumable.getAvailableQuantity() < quantity) {
            throw new RuntimeException("Insufficient stock");
        }

        consumable.setAvailableQuantity(consumable.getAvailableQuantity() - quantity);
        if ("CONSUMABLE".equals(consumable.getInventoryMode())) consumable.setTotalQuantity(consumable.getTotalQuantity() - quantity);
        consumableRepository.save(consumable);

        ConsumableRecord record = new ConsumableRecord();
        record.setConsumable(consumable);
        record.setUser(user);
        record.setDepartment(department);
        record.setQuantity(quantity);
        record.setPurpose(purpose);
        record.setReturnedQuantity(0);
        record.setStatus("CONSUMABLE".equals(consumable.getInventoryMode()) ? "CONSUMED" : "BORROWED");
        record.setStartTime(LocalDateTime.now());
        return consumableRecordRepository.save(record);
    }

    @Transactional
    public ConsumableRecord returnConsumable(Long recordId, int requestedQuantity, User actor, boolean canManage) {
        ConsumableRecord record = consumableRecordRepository.findById(recordId)
                .orElseThrow(() -> new RuntimeException("Record not found"));

        if (!canManage && (record.getUser() == null || !record.getUser().getId().equals(actor.getId()))) {
            throw new AccessDeniedException("You can only return consumables borrowed by yourself");
        }

        if (!"BORROWED".equals(record.getStatus()) && !"PARTIAL_RETURN".equals(record.getStatus())) {
            throw new RuntimeException("This item has already been returned.");
        }

        Consumable consumable = consumableRepository.findByIdForUpdate(record.getConsumable().getId())
                .orElseThrow(() -> new RuntimeException("Consumable not found"));
        int outstanding = record.getQuantity() - (record.getReturnedQuantity() == null ? 0 : record.getReturnedQuantity());
        int returned = requestedQuantity <= 0 ? outstanding : requestedQuantity;
        if (returned > outstanding) throw new IllegalArgumentException("归还数量不能超过未归还数量");
        consumable.setAvailableQuantity(consumable.getAvailableQuantity() + returned);
        consumableRepository.save(consumable);

        record.setReturnedQuantity((record.getReturnedQuantity() == null ? 0 : record.getReturnedQuantity()) + returned);
        record.setStatus(record.getReturnedQuantity().equals(record.getQuantity()) ? "RETURNED" : "PARTIAL_RETURN");
        record.setEndTime(LocalDateTime.now());
        return consumableRecordRepository.save(record);
    }

    public List<ConsumableRecord> findRecordsByConsumableId(Long consumableId) {
        return consumableRecordRepository.findByConsumableId(consumableId);
    }

    public List<ConsumableRecord> findOwnRecords(User actor) {
        return consumableRecordRepository.findByUserIdOrderByStartTimeDesc(actor.getId());
    }
}

