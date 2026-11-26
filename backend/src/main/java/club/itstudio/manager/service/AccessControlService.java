package club.itstudio.manager.service;

import club.itstudio.manager.dto.CreateAccessControlRequest;
import club.itstudio.manager.dto.PersonalDoorGrantRequest;
import club.itstudio.manager.entity.*;
import club.itstudio.manager.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional(isolation = Isolation.READ_COMMITTED)
public class AccessControlService {
    @Autowired private AccessControlRepository accessControlRepository;
    @Autowired private RoomRepository roomRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private DoorAuthorizationService authorizationService;
    @Autowired private DoorPersonalGrantRepository personalGrants;

    public List<AccessControl> findAll() { return accessControlRepository.findAll(); }
    public AccessControl findById(Long id) {
        return accessControlRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("门禁不存在，ID：" + id));
    }
    private AccessControl locked(Long id) {
        return accessControlRepository.findByIdForUpdate(id).orElseThrow(() -> new IllegalArgumentException("门禁不存在"));
    }

    public AccessControl create(CreateAccessControlRequest request) {
        if (request.accessName().isBlank() || request.accessCode().isBlank()) throw new IllegalArgumentException("请填写设备名称和管理编号");
        if (accessControlRepository.existsByAccessCodeIgnoreCase(request.accessCode())) throw new IllegalArgumentException("管理编号已被使用，请换一个编号");
        Set<Room> rooms = new HashSet<>();
        for (Long id : request.roomIds()) rooms.add(roomRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("所选房间已不存在，请重新选择")));
        Set<Department> departments = new HashSet<>();
        for (Long id : request.departmentIds()) {
            Department department = departmentRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("所选部门已不存在，请重新选择"));
            if (!DirectoryRules.enabled(department)) throw new IllegalArgumentException("部门“" + department.getDeptName() + "”或其上级已停用，请重新选择");
            departments.add(department);
        }
        AccessControl device = request.toDevice(); device.setRooms(rooms); device.setAllowedDepartments(departments);
        device.setAuthorizationModelVersion(2); mark(device); return accessControlRepository.save(device);
    }

    public AccessControl save(AccessControl details) {
        if (details.getId() == null) {
            details.setAllowedUsers(new HashSet<>()); details.setAuthorizationModelVersion(2); mark(details);
            return accessControlRepository.save(details);
        }
        AccessControl current = locked(details.getId());
        boolean targetChanged = !Objects.equals(current.getIpAddress(), details.getIpAddress())
                || (!Boolean.TRUE.equals(current.getActive()) && Boolean.TRUE.equals(details.getActive()));
        current.setAccessCode(details.getAccessCode()); current.setAccessName(details.getAccessName());
        current.setDescription(details.getDescription()); current.setLocation(details.getLocation());
        current.setIpAddress(details.getIpAddress()); current.setActive(details.getActive());
        if (targetChanged) mark(current);
        return accessControlRepository.save(current);
    }

    public void deleteById(Long id) {
        if (personalGrants.countByAccessControlId(id) > 0) throw new IllegalArgumentException("门禁存在个人授权历史，请保留设备记录并暂停同步");
        accessControlRepository.deleteById(id);
    }

    public AccessControl addRooms(Long id, Set<Long> ids) {
        AccessControl control = locked(id); validateIds(ids);
        Set<Room> rooms = new HashSet<>();
        for (Long roomId : ids) rooms.add(roomRepository.findById(roomId).orElseThrow(() -> new IllegalArgumentException("房间不存在，ID：" + roomId)));
        control.setRooms(rooms); mark(control); return accessControlRepository.save(control);
    }

    public AccessControl addDepartments(Long id, Set<Long> ids) {
        AccessControl control = locked(id); validateIds(ids);
        Set<Long> existing = new HashSet<>(); control.getAllowedDepartments().forEach(d -> existing.add(d.getId()));
        Set<Department> departments = new HashSet<>();
        for (Long departmentId : ids) {
            Department department = departmentRepository.findById(departmentId).orElseThrow(() -> new IllegalArgumentException("部门不存在，ID：" + departmentId));
            if (!existing.contains(departmentId) && !DirectoryRules.enabled(department)) throw new IllegalArgumentException("停用部门不能新增通行授权");
            departments.add(department);
        }
        control.setAllowedDepartments(departments); mark(control); return accessControlRepository.save(control);
    }

    /** Explicit personal grants only. Reservations never mutate them. */
    public AccessControl addUsers(Long id, Set<Long> ids) {
        return authorizationService.grant(id, new PersonalDoorGrantRequest(ids, null, null, "管理员直接授权"), null);
    }
    public AccessControl removeUsers(Long id, Set<Long> ids) { return authorizationService.revoke(id, ids); }
    public List<AccessControl> findByRoomId(Long roomId) {
        return accessControlRepository.findAll().stream().filter(c -> c.getRooms().stream().anyMatch(r -> r.getId().equals(roomId))).toList();
    }
    public List<Map<String, Object>> getAllowedUsers(Long id) {
        return authorizationService.resolve(findById(id), LocalDateTime.now());
    }

    public void syncAccessControlsForRoom(Long roomId) {
        if (roomId != null) syncAccessControlsForRooms(Set.of(roomId));
    }
    /** Durable intent committed atomically with reservation/workstation mutations. */
    public void syncAccessControlsForRooms(Set<Long> roomIds) {
        for (AccessControl control : accessControlRepository.findAllForUpdate()) {
            if (control.getRooms().stream().anyMatch(room -> roomIds.contains(room.getId()))) { mark(control); accessControlRepository.save(control); }
        }
    }
    private void mark(AccessControl control) {
        control.setAuthorizationRevision(control.getAuthorizationRevision() + 1); control.setAuthorizationDirty(true); control.setNeedSync(true);
    }
    private void validateIds(Set<Long> ids) {
        if (ids == null || ids.size() > 500 || ids.stream().anyMatch(id -> id == null || id <= 0)) throw new IllegalArgumentException("关联对象格式错误，最多选择500项");
    }
}
