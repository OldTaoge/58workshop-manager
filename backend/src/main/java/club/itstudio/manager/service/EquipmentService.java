package club.itstudio.manager.service;

import club.itstudio.manager.entity.Equipment;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.entity.UserRole;
import club.itstudio.manager.repository.UserRepository;
import club.itstudio.manager.repository.EquipmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class EquipmentService {

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private CurrentUserService currentUserService;
    @Autowired private UserRepository userRepository;

    public List<Equipment> getAllEquipment() {
        return equipmentRepository.findAllWithManagers();
    }

    public Optional<Equipment> getEquipmentById(Long id) {
        return equipmentRepository.findById(id);
    }

    public Optional<Equipment> getEquipmentByCode(String equipmentCode) {
        return equipmentRepository.findByEquipmentCode(equipmentCode);
    }

    public List<Equipment> getEquipmentByStatus(String status) {
        return equipmentRepository.findByStatus(status);
    }

    public List<Equipment> getEquipmentByCategory(String category) {
        return equipmentRepository.findByCategory(category);
    }

    public List<Equipment> searchEquipmentByName(String keyword) {
        return equipmentRepository.findByEquipmentNameContaining(keyword);
    }

    public List<Equipment> getEquipmentByLocation(String location) {
        return equipmentRepository.findByLocation(location);
    }

    public Equipment createEquipment(Equipment equipment, User actor) {
        if (equipmentRepository.findByEquipmentCode(equipment.getEquipmentCode()).isPresent()) {
            throw new RuntimeException("设备编号已存在：" + equipment.getEquipmentCode());
        }
        Equipment saved = equipmentRepository.save(equipment);
        if (actor != null && actor.getRole() == UserRole.RESERVATION_MANAGER) {
            User manager = userRepository.findById(actor.getId()).orElseThrow(() -> new RuntimeException("用户不存在"));
            if (manager.getManagedEquipment() == null) manager.setManagedEquipment(new java.util.HashSet<>());
            manager.getManagedEquipment().add(saved);
            userRepository.save(manager);
        }
        return saved;
    }

    public Equipment updateEquipment(Long id, Equipment equipmentDetails, User actor) {
        Equipment equipment = equipmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("设备不存在，ID：" + id));
        if (!currentUserService.canManageEquipment(actor, equipment)) throw new org.springframework.security.access.AccessDeniedException("您没有管理该设备的权限");

        if (!equipment.getEquipmentCode().equals(equipmentDetails.getEquipmentCode())) {
            Optional<Equipment> existing = equipmentRepository.findByEquipmentCode(equipmentDetails.getEquipmentCode());
            if (existing.isPresent() && !existing.get().getId().equals(id)) {
                throw new RuntimeException("设备编号已存在：" + equipmentDetails.getEquipmentCode());
            }
        }

        equipment.setEquipmentCode(equipmentDetails.getEquipmentCode());
        equipment.setEquipmentName(equipmentDetails.getEquipmentName());
        equipment.setCategory(equipmentDetails.getCategory());
        equipment.setModel(equipmentDetails.getModel());
        equipment.setSpecifications(equipmentDetails.getSpecifications());
        equipment.setManufacturer(equipmentDetails.getManufacturer());
        equipment.setPurchaseDate(equipmentDetails.getPurchaseDate());
        equipment.setLocation(equipmentDetails.getLocation());
        equipment.setStatus(equipmentDetails.getStatus());
        equipment.setDescription(equipmentDetails.getDescription());

        return equipmentRepository.save(equipment);
    }

    public void deleteEquipment(Long id, User actor) {
        Equipment equipment = equipmentRepository.findById(id).orElseThrow(() -> new RuntimeException("设备不存在，ID：" + id));
        if (!currentUserService.canManageEquipment(actor, equipment)) throw new org.springframework.security.access.AccessDeniedException("您没有管理该设备的权限");
        equipmentRepository.deleteById(id);
    }

    public Equipment updateEquipmentStatus(Long id, String status, User actor) {
        Equipment equipment = equipmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("设备不存在，ID：" + id));
        if (!currentUserService.canManageEquipment(actor, equipment)) throw new org.springframework.security.access.AccessDeniedException("您没有管理该设备的权限");
        if ("IN_USE".equals(status) && !"IN_USE".equals(equipment.getStatus())) throw new IllegalStateException("设备状态不能直接改为使用中，请创建使用记录");

        equipment.setStatus(status);
        return equipmentRepository.save(equipment);
    }
}
