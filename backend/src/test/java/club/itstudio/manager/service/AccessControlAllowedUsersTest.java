package club.itstudio.manager.service;

import club.itstudio.manager.entity.AccessControl;
import club.itstudio.manager.entity.Department;
import club.itstudio.manager.entity.Room;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.entity.Workstation;
import club.itstudio.manager.entity.DoorPersonalGrant;
import club.itstudio.manager.repository.DoorPersonalGrantRepository;
import club.itstudio.manager.repository.RoomReservationRepository;
import club.itstudio.manager.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.test.util.ReflectionTestUtils;
import club.itstudio.manager.repository.AccessControlRepository;
import club.itstudio.manager.repository.WorkstationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccessControlAllowedUsersTest {

    @Mock
    private AccessControlRepository accessControlRepository;

    @Mock
    private WorkstationRepository workstationRepository;
    @Mock private RoomReservationRepository reservations;
    @Mock private DoorPersonalGrantRepository grants;
    @Mock private UserRepository users;
    @Mock private club.itstudio.manager.repository.DoorUserSyncRecordRepository syncRecords;
    @InjectMocks private DoorAuthorizationService authorizations;
    @BeforeEach void wireResolver() { ReflectionTestUtils.setField(accessControlService, "authorizationService", authorizations); }

    @InjectMocks
    private AccessControlService accessControlService;

    @Test
    void editingDeviceMetadataPreservesPermissionBindingsAndQueuedDirectoryIntent() {
        Department department = new Department(); department.setId(5L);
        AccessControl existing = new AccessControl(); existing.setId(1L);existing.setAccessName("Before");
        existing.setAllowedDepartments(Set.of(department));existing.setNeedSync(true);existing.setAuthorizationDirty(true);existing.setAuthorizationRevision(5);
        when(accessControlRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(existing));
        when(accessControlRepository.save(existing)).thenReturn(existing);
        AccessControl edit = new AccessControl();edit.setId(1L);edit.setAccessName("After");
        accessControlService.save(edit);
        assertThat(existing.getAllowedDepartments()).containsExactly(department);
        assertThat(existing.isAuthorizationDirty()).isTrue();assertThat(existing.getAuthorizationRevision()).isEqualTo(5);
        assertThat(existing.getAccessName()).isEqualTo("After");
    }

    @Test
    void disabledDepartmentGrantIsRemovedButAnIndependentPersonalGrantRemains() {
        Department department = new Department(); department.setId(5L); department.setActive(false);
        User active = new User(); active.setId(42L); active.setUsername("active");
        User disabled = new User(); disabled.setId(43L); disabled.setActive(false);
        department.setUsers(Set.of(active));
        AccessControl control = new AccessControl(); control.setId(1L);
        control.setAllowedDepartments(Set.of(department)); control.setAllowedUsers(Set.of(active, disabled));
        when(accessControlRepository.findById(1L)).thenReturn(Optional.of(control));
        DoorPersonalGrant grant = new DoorPersonalGrant(); grant.setId(7L); grant.setAccessControl(control); grant.setUser(active);
        when(grants.findByAccessControlIdAndRevokedAtIsNull(1L)).thenReturn(List.of(grant));
        var allowed = accessControlService.getAllowedUsers(1L);
        assertThat(allowed).hasSize(1);
        assertThat(allowed.get(0)).containsEntry("id",42L).containsEntry("authorizationSources",List.of("PERSONAL"));
        when(grants.findByAccessControlIdAndRevokedAtIsNull(1L)).thenReturn(List.of());
        assertThat(accessControlService.getAllowedUsers(1L)).isEmpty();
    }

    @Test
    void includesAssignedWorkstationUserAsDoorPerson() {
        Room room = new Room();
        room.setId(10L);
        room.setRoomNumber("R-10");
        room.setRoomName("Workshop");
        room.setCapacity(20);

        AccessControl accessControl = new AccessControl();
        accessControl.setId(1L);
        accessControl.setRooms(Set.of(room));

        User user = new User();
        user.setId(42L);
        user.setUsername("workstation-user");
        user.setFullName("Workstation User");
        user.setDepartments(Set.of());

        Workstation workstation = new Workstation();
        workstation.setId(100L);
        workstation.setWorkstationCode("WS-100");
        workstation.setWorkstationName("Desk 100");
        workstation.setRoom(room);
        workstation.setAssignedUser(user);
        workstation.setStatus("OCCUPIED");

        when(accessControlRepository.findById(1L)).thenReturn(Optional.of(accessControl));
        when(workstationRepository.findByRoomIdInAndAssignedUserIsNotNull(Set.of(10L)))
                .thenReturn(List.of(workstation));

        List<Map<String, Object>> allowedUsers = accessControlService.getAllowedUsers(1L);

        assertThat(allowedUsers).hasSize(1);
        assertThat(allowedUsers.get(0))
                .containsEntry("id", 42L)
                .containsEntry("isWorkstation", true)
                .containsEntry("authorizationSources", List.of("WORKSTATION"));
    }

    @Test
    void mergesDepartmentAndWorkstationSourcesWithoutDuplicatingUser() {
        Room room = new Room();
        room.setId(10L);
        room.setRoomNumber("R-10");
        room.setRoomName("Workshop");
        room.setCapacity(20);

        Department department = new Department();
        department.setId(5L);
        department.setDeptCode("D-5");
        department.setDeptName("Engineering");

        User user = new User();
        user.setId(42L);
        user.setUsername("workstation-user");
        user.setFullName("Workstation User");
        user.setDepartments(Set.of(department));
        department.setUsers(Set.of(user));

        AccessControl accessControl = new AccessControl();
        accessControl.setId(1L);
        accessControl.setRooms(Set.of(room));
        accessControl.setAllowedDepartments(Set.of(department));

        Workstation workstation = new Workstation();
        workstation.setId(100L);
        workstation.setWorkstationCode("WS-100");
        workstation.setWorkstationName("Desk 100");
        workstation.setRoom(room);
        workstation.setAssignedUser(user);
        workstation.setStatus("OCCUPIED");

        when(accessControlRepository.findById(1L)).thenReturn(Optional.of(accessControl));
        when(workstationRepository.findByRoomIdInAndAssignedUserIsNotNull(Set.of(10L)))
                .thenReturn(List.of(workstation));

        List<Map<String, Object>> allowedUsers = accessControlService.getAllowedUsers(1L);

        assertThat(allowedUsers).hasSize(1);
        assertThat(allowedUsers.get(0))
                .containsEntry("authorizationSource", "DEPARTMENT_AND_WORKSTATION")
                .containsEntry("authorizationSources", List.of("DEPARTMENT", "WORKSTATION"));
    }
}
