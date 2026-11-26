package club.itstudio.manager.service;

import club.itstudio.manager.entity.Department;
import club.itstudio.manager.entity.Room;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.entity.Workstation;
import club.itstudio.manager.repository.DepartmentRepository;
import club.itstudio.manager.repository.RoomRepository;
import club.itstudio.manager.repository.UserRepository;
import club.itstudio.manager.repository.WorkstationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class WorkstationService {

    @Autowired
    private WorkstationRepository workstationRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private AccessControlService accessControlService;

    @Autowired
    private CurrentUserService currentUserService;

    public Page<Workstation> search(Long roomId, String status, Long assignedUserId,
                                    String keyword, Pageable pageable) {
        return workstationRepository.search(
                roomId,
                normalize(status),
                assignedUserId,
                normalize(keyword),
                pageable
        );
    }

    public List<Workstation> findByRoom(Long roomId) {
        return workstationRepository.findByRoomId(roomId);
    }

    @Transactional(readOnly = true)
    public Workstation findById(Long id) {
        return workstationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("工位不存在，ID：" + id));
    }

    public Workstation create(Workstation workstation) { return create(workstation, null); }
    public Workstation create(Workstation workstation, User actor) {
        validate(workstation);
        Room targetRoom = roomRepository.findById(workstation.getRoom().getId()).orElseThrow(() -> new RuntimeException("房间不存在"));
        if (actor != null && !currentUserService.canManageRoom(actor, targetRoom)) throw new org.springframework.security.access.AccessDeniedException("您没有管理该房间工位的权限");
        if (workstationRepository.existsByWorkstationCode(workstation.getWorkstationCode())) {
            throw new RuntimeException("工位编号已存在：" + workstation.getWorkstationCode());
        }
        applyRelations(workstation);
        normalizeAssignment(workstation);
        Workstation saved = workstationRepository.save(workstation);
        syncDoorAccess(saved);
        return saved;
    }

    public Workstation update(Long id, Workstation details) { return update(id, details, null); }
    public Workstation update(Long id, Workstation details, User actor) {
        Workstation workstation = workstationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("工位不存在，ID：" + id));
        if (actor != null && !currentUserService.canManageRoom(actor, workstation.getRoom())) throw new org.springframework.security.access.AccessDeniedException("您没有管理该房间工位的权限");

        validate(details);
        if (!workstation.getWorkstationCode().equals(details.getWorkstationCode())
                && workstationRepository.existsByWorkstationCode(details.getWorkstationCode())) {
            throw new RuntimeException("工位编号已存在：" + details.getWorkstationCode());
        }

        Long previousRoomId = workstation.getRoom() != null ? workstation.getRoom().getId() : null;
        Long previousAssignedUserId = workstation.getAssignedUser() != null
                ? workstation.getAssignedUser().getId() : null;

        workstation.setWorkstationCode(details.getWorkstationCode());
        workstation.setWorkstationName(details.getWorkstationName());
        workstation.setLocation(details.getLocation());
        workstation.setStatus(details.getStatus());
        workstation.setDescription(details.getDescription());
        applyRelations(workstation, details);
        normalizeAssignment(workstation);
        Workstation saved = workstationRepository.save(workstation);
        Long currentAssignedUserId = saved.getAssignedUser() != null
                ? saved.getAssignedUser().getId() : null;
        if (!java.util.Objects.equals(previousRoomId, saved.getRoom().getId())
                || !java.util.Objects.equals(previousAssignedUserId, currentAssignedUserId)) {
            syncDoorAccess(previousRoomId, saved);
        }
        return saved;
    }

    public Workstation assign(Long id, Long userId) { return assign(id, userId, null); }
    public Workstation assign(Long id, Long userId, User actor) {
        Workstation workstation = workstationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("工位不存在，ID：" + id));
        if (actor != null && !currentUserService.canManageRoom(actor, workstation.getRoom())) throw new org.springframework.security.access.AccessDeniedException("您没有管理该房间工位的权限");
        if ("MAINTENANCE".equals(workstation.getStatus()) || "UNAVAILABLE".equals(workstation.getStatus())) throw new IllegalStateException("维护或停用工位不能分配");
        Long previousUserId = workstation.getAssignedUser() != null ? workstation.getAssignedUser().getId() : null;
        workstation.setAssignedUser(requireUser(userId));
        workstation.setStatus("OCCUPIED");
        Workstation saved = workstationRepository.save(workstation);
        if (!java.util.Objects.equals(previousUserId, userId)) {
            syncDoorAccess(saved);
        }
        return saved;
    }

    public Workstation release(Long id) { return release(id, null); }
    public Workstation release(Long id, User actor) {
        Workstation workstation = workstationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("工位不存在，ID：" + id));
        if (actor != null && !currentUserService.canManageRoom(actor, workstation.getRoom())) throw new org.springframework.security.access.AccessDeniedException("您没有管理该房间工位的权限");
        workstation.setAssignedUser(null);
        if (!"MAINTENANCE".equals(workstation.getStatus()) && !"UNAVAILABLE".equals(workstation.getStatus())) workstation.setStatus("AVAILABLE");
        Workstation saved = workstationRepository.save(workstation);
        syncDoorAccess(saved);
        return saved;
    }

    public void delete(Long id) { delete(id, null); }
    public void delete(Long id, User actor) {
        Workstation workstation = workstationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("工位不存在，ID：" + id));
        if (actor != null && !currentUserService.canManageRoom(actor, workstation.getRoom())) throw new org.springframework.security.access.AccessDeniedException("您没有管理该房间工位的权限");
        Long roomId = workstation.getRoom() != null ? workstation.getRoom().getId() : null;
        workstationRepository.deleteById(id);
        if (roomId != null) {
            accessControlService.syncAccessControlsForRoom(roomId);
        }
    }

    private void applyRelations(Workstation workstation) {
        if (workstation.getRoom() == null || workstation.getRoom().getId() == null) {
            throw new RuntimeException("工位必须属于一个房间");
        }
        Room room = roomRepository.findById(workstation.getRoom().getId())
                .orElseThrow(() -> new RuntimeException("房间不存在，ID：" + workstation.getRoom().getId()));
        workstation.setRoom(room);
        if (workstation.getAssignedUser() != null && workstation.getAssignedUser().getId() != null) {
            workstation.setAssignedUser(requireUser(workstation.getAssignedUser().getId()));
        }
        if (workstation.getDepartment() != null && workstation.getDepartment().getId() != null) {
            Department department = departmentRepository.findById(workstation.getDepartment().getId())
                    .orElseThrow(() -> new RuntimeException("部门不存在，ID：" + workstation.getDepartment().getId()));
            workstation.setDepartment(department);
        }
    }

    private void applyRelations(Workstation workstation, Workstation details) {
        workstation.setRoom(null);
        workstation.setAssignedUser(null);
        workstation.setDepartment(null);
        workstation.setRoom(details.getRoom());
        workstation.setAssignedUser(details.getAssignedUser());
        workstation.setDepartment(details.getDepartment());
        applyRelations(workstation);
    }

    private void normalizeAssignment(Workstation workstation) {
        if (workstation.getAssignedUser() != null) {
            if ("MAINTENANCE".equals(workstation.getStatus()) || "UNAVAILABLE".equals(workstation.getStatus())) {
                throw new IllegalStateException("维护或停用工位不能保留使用人");
            }
            workstation.setStatus("OCCUPIED");
        } else if (workstation.getStatus() == null || "OCCUPIED".equals(workstation.getStatus())) {
            workstation.setStatus("AVAILABLE");
        }
    }

    private User requireUser(Long userId) {
        if (userId == null) {
            throw new RuntimeException("使用人不能为空");
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在，ID：" + userId));
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private void syncDoorAccess(Workstation workstation) {
        if (workstation == null || workstation.getRoom() == null) {
            return;
        }
        accessControlService.syncAccessControlsForRoom(workstation.getRoom().getId());
    }

    private void syncDoorAccess(Long roomId, Workstation workstation) {
        if (roomId != null) {
            accessControlService.syncAccessControlsForRoom(roomId);
        }
        syncDoorAccess(workstation);
    }

    private void validate(Workstation workstation) {
        if (workstation.getWorkstationCode() == null || workstation.getWorkstationCode().isBlank()) {
            throw new RuntimeException("工位编号不能为空");
        }
        if (workstation.getWorkstationName() == null || workstation.getWorkstationName().isBlank()) {
            throw new RuntimeException("工位名称不能为空");
        }
        if (workstation.getRoom() == null || workstation.getRoom().getId() == null) {
            throw new RuntimeException("工位必须属于一个房间");
        }
    }
}
