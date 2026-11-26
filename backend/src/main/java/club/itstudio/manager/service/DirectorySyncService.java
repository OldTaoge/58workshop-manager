package club.itstudio.manager.service;

import club.itstudio.manager.entity.*;
import club.itstudio.manager.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

/** Store intent with the directory transaction; rebuild device tasks only after that commit is visible. */
@Service
@Transactional
public class DirectorySyncService {
    private final AccessControlRepository controls;
    private final DepartmentRepository departments;
    private final DoorUserSyncRecordRepository records;
    private final WorkstationRepository workstations;
    public DirectorySyncService(AccessControlRepository controls, DepartmentRepository departments,
            DoorUserSyncRecordRepository records, WorkstationRepository workstations) {
        this.controls = controls; this.departments = departments; this.records = records; this.workstations = workstations;
    }

    public void usersChanged(Set<Long> userIds, Set<Long> oldAndNewDepartmentIds) {
        Set<Long> scopes = new HashSet<>(oldAndNewDepartmentIds);
        for (Long id : oldAndNewDepartmentIds) {
            Department d = departments.findById(id).orElse(null);
            Set<Long> visited = new HashSet<>();
            while (d != null && visited.add(d.getId())) {
                scopes.add(d.getId()); d = d.getParentDepartment();
            }
        }
        Set<Long> deviceIds = new HashSet<>();
        Set<Long> roomIds = new HashSet<>();
        for (Long id : userIds) {
            records.findByUserId(id).forEach(r -> deviceIds.add(r.getAccessControlId()));
            workstations.findByAssignedUserId(id).forEach(w -> roomIds.add(w.getRoom().getId()));
        }
        for (AccessControl ac : controls.findAllForUpdate()) {
            if (deviceIds.contains(ac.getId())
                    || ac.getAllowedDepartments().stream().anyMatch(d -> scopes.contains(d.getId()))
                    || ac.getAllowedUsers().stream().anyMatch(u -> userIds.contains(u.getId()))
                    || ac.getRooms().stream().anyMatch(r -> roomIds.contains(r.getId()))) mark(ac);
        }
    }

    public void departmentsChanged() {
        // Include old and new ancestor grants after moves, including now disabled branches.
        controls.findAllForUpdate().stream().filter(ac -> !ac.getAllowedDepartments().isEmpty()).forEach(this::mark);
    }

    private void mark(AccessControl control) {
        control.setAuthorizationRevision(control.getAuthorizationRevision() + 1);
        control.setAuthorizationDirty(true);
        control.setNeedSync(true);
        controls.save(control);
    }
}
