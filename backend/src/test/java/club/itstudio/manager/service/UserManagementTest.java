package club.itstudio.manager.service;

import club.itstudio.manager.entity.*;
import club.itstudio.manager.repository.*;
import club.itstudio.manager.security.AccountIdentity;
import club.itstudio.manager.security.DomainUserDetails;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserManagementTest {
    @Mock UserRepository userRepository;
    @Mock DepartmentRepository departmentRepository;
    @Mock RoomReservationRepository roomReservationRepository;
    @Mock ConsumableRecordRepository consumableRecordRepository;
    @Mock EquipmentUsageRecordRepository equipmentUsageRecordRepository;
    @Mock DoorUserSyncRecordRepository doorUserSyncRecordRepository;
    @Mock DoorPersonalGrantRepository doorPersonalGrantRepository;
    @Mock AnnouncementRepository announcementRepository;
    @Mock AccessControlRepository accessControlRepository;
    @Mock WorkstationRepository workstationRepository;
    @Mock AccessEventRepository accessEventRepository;
    @Mock DirectoryMutationLock directoryLock;
    @Mock DirectorySyncService directorySync;
    @Mock PasswordEncoder passwordEncoder;
    @InjectMocks UserService service;
    User user(long id,UserRole role) { User u=new User();u.setId(id);u.setUsername("u"+id);u.setFullName("User "+id);u.setRole(role);return u; }
    @AfterEach void clear() { SecurityContextHolder.clearContext(); }

    @Test void lastEnabledAdministratorCannotBeDisabledDemotedOrDeleted() {
        User admin=user(1,UserRole.SYSTEM_ADMIN);when(userRepository.findById(1L)).thenReturn(Optional.of(admin));when(directoryLock.lock()).thenReturn(List.of(admin));
        assertThatThrownBy(()->service.updateUserStatus(1L,false)).hasMessageContaining("至少一位");
        assertThatThrownBy(()->service.updateUser(1L,user(1,UserRole.RESERVATION_USER))).hasMessageContaining("至少一位");
        assertThatThrownBy(()->service.deleteUser(1L)).hasMessageContaining("至少一位");
        verify(userRepository,never()).save(any());verify(userRepository,never()).delete(any());
    }
    @Test void currentAccountCannotDisableOrDeleteItselfEvenWithAnotherAdministrator() {
        User admin=user(1,UserRole.SYSTEM_ADMIN);when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(new DomainUserDetails(admin),null,List.of()));
        assertThatThrownBy(()->service.updateUserStatus(1L,false)).hasMessageContaining("当前登录账号");
        assertThatThrownBy(()->service.deleteUser(1L)).hasMessageContaining("当前登录账号");
    }
    @Test void oidcIdentityAndPasswordCannotBeOverriddenByTheAdminForm() {
        User oidc=user(2,UserRole.RESERVATION_USER);oidc.setAuthProvider("oidc");when(userRepository.findById(2L)).thenReturn(Optional.of(oidc));
        User identity=user(2,UserRole.RESERVATION_USER);identity.setFullName("Other");
        assertThatThrownBy(()->service.updateUser(2L,identity)).hasMessageContaining("认证平台维护");
        User password=user(2,UserRole.RESERVATION_USER);password.setPassword("new-password");
        assertThatThrownBy(()->service.updateUser(2L,password)).hasMessageContaining("认证平台修改密码");
    }
    @Test void editingDepartmentsQueuesBothOldAndNewAuthorizationScopes() {
        Department a=new Department();a.setId(1L);Department b=new Department();b.setId(2L);
        User existing=user(10,UserRole.RESERVATION_USER);existing.setDepartments(new HashSet<>(Set.of(a)));
        User request=user(10,UserRole.RESERVATION_USER);request.setDepartments(Set.of(b));
        when(userRepository.findById(10L)).thenReturn(Optional.of(existing));when(departmentRepository.findById(2L)).thenReturn(Optional.of(b));
        when(userRepository.save(any())).thenAnswer(call->call.getArgument(0));
        service.updateUser(10L,request);
        verify(directorySync).usersChanged(Set.of(10L),Set.of(1L,2L));
    }
    @Test void deletePreflightIncludesWorkstationsAndAccessEventsWithoutDeletingHistory() {
        User user=user(10,UserRole.RESERVATION_USER);when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(workstationRepository.countByAssignedUserId(10L)).thenReturn(1L);when(accessEventRepository.countByUserId(10L)).thenReturn(4L);
        var check=service.getDeletionCheck(10L);
        assertThat(check.allowed()).isFalse();assertThat(check.dependencies()).extracting(dep->dep.label()).containsExactly("工位分配","门禁事件");
        assertThatThrownBy(()->service.deleteUser(10L)).hasMessageContaining("建议停用");
        verify(userRepository,never()).delete(any());
    }
    @Test void usernamesAndRequiredPasswordsCannotContainOnlyWhitespace() {
        User user=user(1,UserRole.RESERVATION_USER);user.setUsername(" ");user.setPassword("x");
        assertThatThrownBy(()->service.createUser(user)).hasMessageContaining("用户名");
        user.setUsername("valid");user.setPassword(" ");
        assertThatThrownBy(()->service.createUser(user)).hasMessageContaining("密码不能为空");
    }

    @Test void deletingACoReserverCannotEraseTheirHistoricalParticipation() {
        User user=user(10,UserRole.RESERVATION_USER);when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(roomReservationRepository.countByCoReserversContaining(user)).thenReturn(2L);
        assertThatThrownBy(()->service.deleteUser(10L)).hasMessageContaining("共同预约记录");
        verify(userRepository,never()).delete(any());
        verify(roomReservationRepository,never()).findByCoReserversContaining(any());
    }

    @Test void preprovisionOidcUserSetsPendingStateAndRejectsDuplicateOucId() {
        User request = new User();
        request.setOucId("20260001");
        request.setFullName("张同学");
        request.setRole(UserRole.RESERVATION_MANAGER);
        request.setActive(true);
        when(userRepository.existsByOucId("20260001")).thenReturn(false);
        when(userRepository.existsByUsername("20260001")).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("random-hash");
        when(userRepository.save(any())).thenAnswer(call -> {
            User saved = call.getArgument(0);
            saved.setId(15L);
            return saved;
        });

        User saved = service.createPreprovisionedOidcUser(request);
        assertThat(saved.getAuthProvider()).isEqualTo(AccountIdentity.OIDC_PENDING);
        assertThat(saved.getExternalId()).isNull();
        assertThat(saved.getOucId()).isEqualTo("20260001");
        assertThat(saved.getUsername()).isEqualTo("20260001");
        assertThat(saved.getRole()).isEqualTo(UserRole.RESERVATION_MANAGER);
        verify(directorySync).usersChanged(Set.of(15L), Set.of());

        when(userRepository.existsByOucId("20260001")).thenReturn(true);
        assertThatThrownBy(() -> service.createPreprovisionedOidcUser(request)).hasMessageContaining("学工号已存在");
    }

    @Test void pendingOidcUserCanBeEditedBeforeActivationButCannotSetPassword() {
        User pending = user(20, UserRole.RESERVATION_USER);
        pending.setAuthProvider(AccountIdentity.OIDC_PENDING);
        pending.setOucId("20260001");
        pending.setUsername("20260001");
        when(userRepository.findById(20L)).thenReturn(Optional.of(pending));
        when(userRepository.existsByOucId("20260009")).thenReturn(false);
        when(userRepository.existsByUsername("20260009")).thenReturn(false);
        when(userRepository.save(any())).thenAnswer(call -> call.getArgument(0));

        User update = user(20, UserRole.RESERVATION_MANAGER);
        update.setOucId("20260009");
        update.setUsername("20260009");
        update.setFullName("新姓名");
        User saved = service.updateUser(20L, update);
        assertThat(saved.getOucId()).isEqualTo("20260009");
        assertThat(saved.getUsername()).isEqualTo("20260009");
        assertThat(saved.getFullName()).isEqualTo("新姓名");
        assertThat(saved.getRole()).isEqualTo(UserRole.RESERVATION_MANAGER);

        User withPassword = user(20, UserRole.RESERVATION_MANAGER);
        withPassword.setPassword("secret");
        assertThatThrownBy(() -> service.updateUser(20L, withPassword)).hasMessageContaining("认证平台修改密码");
    }
}
