package club.itstudio.manager.service;

import club.itstudio.manager.entity.*;
import club.itstudio.manager.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DirectoryDoorSyncTest {
    @Mock AccessControlRepository accessControlRepository;
    @Mock DoorUserSyncRecordRepository syncRecordRepository;
    @Mock UserRepository userRepository;
    @Mock DepartmentRepository departmentRepository;
    @Mock WorkstationRepository workstationRepository;
    @Mock AccessControlService accessControlService;
    @Mock RoomReservationService roomReservationService;
    @InjectMocks DoorSyncService service;

    AccessControl control() { AccessControl a=new AccessControl();a.setId(1L);a.setIpAddress("mock-device");a.setAuthorizationModelVersion(2);return a; }
    DoorUserSyncRecord record(AccessControl ac, long userId) {
        User u=new User();u.setId(userId);u.setUsername("u"+userId);u.setFullName("User");
        DoorUserSyncRecord r=new DoorUserSyncRecord();r.setId(userId);r.setUser(u);r.setUserId(userId);r.setAccessControl(ac);r.setAccessControlId(ac.getId());return r;
    }
    @Test void dirtyIntentSurvivesUntilWorkerBuildsTasksAndRecomputesRemovals() {
        AccessControl ac=control();ac.setNeedSync(true);ac.setAuthorizationDirty(true);ac.setAuthorizationRevision(5);
        DoorUserSyncRecord removed=record(ac,10), retained=record(ac,20);removed.setSyncStatus("SUCCESS");retained.setSyncStatus("SUCCESS");
        when(accessControlRepository.findAllForUpdate()).thenReturn(List.of(ac));when(accessControlRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(ac));
        when(accessControlService.getAllowedUsers(1L)).thenReturn(List.of(Map.of("id",20L)));
        when(syncRecordRepository.findByAccessControlId(1L)).thenReturn(List.of(removed,retained));
        var tasks=service.getPendingSyncTasks();
        assertThat(ac.isAuthorizationDirty()).isFalse();assertThat(tasks).hasSize(1);
        assertThat(removed.getSyncStatus()).isEqualTo("REMOVED");assertThat(retained.getSyncStatus()).isEqualTo("PENDING");
        assertThat(removed.getSyncRevision()).isEqualTo(5);assertThat(retained.getSyncRevision()).isEqualTo(5);
        @SuppressWarnings("unchecked") var users=(List<Map<String,Object>>)tasks.get(0).get("users");
        assertThat(users).extracting(user->user.get("operation")).containsExactly("DELETE","UPSERT");
        assertThat(users).allMatch(user->user.get("syncRevision").equals(5L));
    }
    @Test void oldAcknowledgementCannotMarkANewerTaskSuccessful() {
        AccessControl ac=control();DoorUserSyncRecord r=record(ac,10);r.setSyncRevision(3);
        when(syncRecordRepository.findControlId(10L)).thenReturn(Optional.of(1L));when(accessControlRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(ac));
        when(syncRecordRepository.findById(10L)).thenReturn(Optional.of(r));
        service.reportUserSyncResult(10L,true,null,2L);
        assertThat(r.getSyncStatus()).isEqualTo("PENDING");verify(syncRecordRepository,never()).save(any());
        ac.setAuthorizationDirty(true);service.reportUserSyncResult(10L,true,null,3L);
        assertThat(r.getSyncStatus()).isEqualTo("PENDING");
    }
    @Test void lastRemovalAcknowledgementCompletesAnEmptyDeviceRoster() {
        AccessControl ac=control();ac.setNeedSync(true);DoorUserSyncRecord r=record(ac,10);r.setSyncStatus("REMOVED");r.setSyncRevision(3);
        when(syncRecordRepository.findControlId(10L)).thenReturn(Optional.of(1L));when(accessControlRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(ac));
        when(syncRecordRepository.findById(10L)).thenReturn(Optional.of(r));
        service.reportUserSyncResult(10L,true,null,3L);
        verify(syncRecordRepository).delete(r);assertThat(ac.getNeedSync()).isFalse();assertThat(ac.getLastSyncTime()).isNotNull();
    }
    @Test void directoryMutationMarksOldRecordsAndNewAncestorGrantsButNotUnrelatedDevices() {
        Department root=new Department();root.setId(1L);Department child=new Department();child.setId(2L);child.setParentDepartment(root);
        AccessControl old=control(),next=control(),unrelated=control();old.setId(10L);next.setId(20L);unrelated.setId(30L);next.setAllowedDepartments(Set.of(root));
        DoorUserSyncRecord oldRecord=record(old,7L);
        when(syncRecordRepository.findByUserId(7L)).thenReturn(List.of(oldRecord));when(departmentRepository.findById(2L)).thenReturn(Optional.of(child));
        when(accessControlRepository.findAllForUpdate()).thenReturn(List.of(old,next,unrelated));
        var directory=new DirectorySyncService(accessControlRepository,departmentRepository,syncRecordRepository,workstationRepository);
        directory.usersChanged(Set.of(7L),Set.of(2L));
        assertThat(old.isAuthorizationDirty()).isTrue();assertThat(next.isAuthorizationDirty()).isTrue();assertThat(unrelated.isAuthorizationDirty()).isFalse();
        assertThat(next.getAuthorizationRevision()).isEqualTo(1);
    }

    @Test void legacyCompletionCannotBypassRevisionChecks() {
        AccessControl ac=control();ac.setAuthorizationRevision(3);ac.setNeedSync(true);
        when(accessControlRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(ac));
        assertThatThrownBy(()->service.markSyncComplete(1L)).hasMessageContaining("同步版本");
        verify(syncRecordRepository,never()).deleteAll(anyList());assertThat(ac.getNeedSync()).isTrue();
    }
}
