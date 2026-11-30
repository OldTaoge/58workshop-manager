package club.itstudio.manager.security;

import club.itstudio.manager.entity.*;
import club.itstudio.manager.repository.UserRepository;
import club.itstudio.manager.service.CurrentUserService;
import club.itstudio.manager.service.DirectorySyncService;
import org.junit.jupiter.api.*;
import org.springframework.mock.web.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccountLifecycleTest {
    UserRepository users=mock(UserRepository.class);
    User account() { User u=new User();u.setId(7L);u.setUsername("demo");u.setFullName("Demo");u.setPassword("hash");u.setRole(UserRole.SYSTEM_ADMIN);return u; }
    void authenticate(User user) { SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(new DomainUserDetails(user),null,List.of(new SimpleGrantedAuthority("ROLE_"+user.getRole().name())))); }
    @AfterEach void clear() { SecurityContextHolder.clearContext(); }

    @Test void unchangedAccountKeepsTheSessionAndDisabledAccountInvalidatesIt() throws Exception {
        User snapshot=account(), fresh=account();authenticate(snapshot);when(users.findById(7L)).thenReturn(Optional.of(fresh));
        var filter=new SessionAccountValidationFilter(users);
        MockHttpServletRequest first=new MockHttpServletRequest();MockHttpServletResponse ok=new MockHttpServletResponse();MockFilterChain chain=new MockFilterChain();
        filter.doFilter(first,ok,chain);assertThat(chain.getRequest()).isNotNull();
        fresh.setActive(false);MockHttpServletRequest second=new MockHttpServletRequest();MockHttpSession session=(MockHttpSession)second.getSession();
        MockHttpServletResponse rejected=new MockHttpServletResponse();filter.doFilter(second,rejected,new MockFilterChain());
        assertThat(rejected.getStatus()).isEqualTo(401);assertThat(session.isInvalid()).isTrue();assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }
    @Test void rolePasswordAndDeletionChangesAllRevokeExistingSessions() throws Exception {
        for (String change:List.of("role","password","deleted")) {
            User old=account(),fresh=account();authenticate(old);
            if(change.equals("role"))fresh.setRole(UserRole.RESERVATION_USER);
            if(change.equals("password"))fresh.setPassword("reset-hash");
            when(users.findById(7L)).thenReturn(change.equals("deleted")?Optional.empty():Optional.of(fresh));
            MockHttpServletResponse response=new MockHttpServletResponse();
            new SessionAccountValidationFilter(users).doFilter(new MockHttpServletRequest(),response,new MockFilterChain());
            assertThat(response.getStatus()).as(change).isEqualTo(401);
        }
    }
    @Test void currentUserIsReloadedInsteadOfUsingThePrincipalSnapshot() {
        User old=account(),fresh=account();fresh.setRole(UserRole.RESERVATION_USER);authenticate(old);
        when(users.findById(7L)).thenReturn(Optional.of(fresh));
        assertThat(new CurrentUserService(users).requireCurrentUser(SecurityContextHolder.getContext().getAuthentication())).isSameAs(fresh);
    }
    @Test void serviceCredentialsAreUnaffectedByHumanSessionValidation() throws Exception {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("door-service",null,List.of(new SimpleGrantedAuthority("ROLE_SYSTEM_ADMIN"))));
        MockFilterChain chain=new MockFilterChain();new SessionAccountValidationFilter(users).doFilter(new MockHttpServletRequest(),new MockHttpServletResponse(),chain);
        assertThat(chain.getRequest()).isNotNull();verifyNoInteractions(users);
    }
    @Test void oidcRejectsDisabledAccountsBeforeUpdatingIdentity() {
        User disabled=account();disabled.setActive(false);
        when(users.findByExternalIdAndAuthProvider("sub","oidc")).thenReturn(Optional.of(disabled));
        OidcUser identity=mock(OidcUser.class);when(identity.getSubject()).thenReturn("sub");
        var service=new CustomOidcUserService(users,mock(PasswordEncoder.class),"RESERVATION_USER");
        assertThatThrownBy(()->ReflectionTestUtils.invokeMethod(service,"synchronizeUser",identity,"oidc"))
                .isInstanceOf(OAuth2AuthenticationException.class).hasMessageContaining("停用");
        verify(users,never()).save(any());
    }
    @Test void oidcDoesNotLinkAnUnverifiedEmailAndLocalLoginRejectsOidcAccounts() {
        User user=account();when(users.findByEmail("demo@example.com")).thenReturn(Optional.of(user));
        OidcUser identity=mock(OidcUser.class);when(identity.getSubject()).thenReturn("sub");when(identity.getEmail()).thenReturn("demo@example.com");
        var service=new CustomOidcUserService(users,mock(PasswordEncoder.class),"RESERVATION_USER");
        assertThatThrownBy(()->ReflectionTestUtils.invokeMethod(service,"synchronizeUser",identity,"oidc")).hasMessageContaining("无法自动关联");
        user.setAuthProvider("oidc");when(users.findByUsername("demo")).thenReturn(Optional.of(user));
        assertThatThrownBy(()->new DomainUserDetailsService(users).loadUserByUsername("demo")).hasMessageContaining("统一身份认证");
    }

    @Test void preprovisionedOidcAccountRejectsLocalPasswordLogin() {
        User pending = account();
        pending.setAuthProvider(AccountIdentity.OIDC_PENDING);
        pending.setOucId("20260001");
        when(users.findByUsername("demo")).thenReturn(Optional.of(pending));
        assertThatThrownBy(() -> new DomainUserDetailsService(users).loadUserByUsername("demo"))
                .hasMessageContaining("统一身份认证");
    }

    @Test void oidcLoginClaimsPreprovisionedAccountByOucIdPreservingRoleAndLocalAvatar() {
        Department dept = new Department();
        dept.setId(9L);
        User pending = new User();
        pending.setId(42L);
        pending.setUsername("20260001");
        pending.setOucId("20260001");
        pending.setFullName("预置姓名");
        pending.setAuthProvider(AccountIdentity.OIDC_PENDING);
        pending.setRole(UserRole.RESERVATION_MANAGER);
        pending.setActive(true);
        pending.setAvatarUrl("/api/uploads/avatars/preset.jpg");
        pending.setAvatarSource("LOCAL");
        pending.setDepartments(Set.of(dept));

        when(users.findByExternalIdAndAuthProvider("sub-1", "oidc")).thenReturn(Optional.empty());
        when(users.findByOucIdForUpdate("20260001")).thenReturn(Optional.of(pending));
        when(users.existsByUsername("alice")).thenReturn(false);
        when(users.save(any())).thenAnswer(call -> call.getArgument(0));

        OidcUser identity = mock(OidcUser.class);
        when(identity.getSubject()).thenReturn("sub-1");
        when(identity.getEmail()).thenReturn("alice@example.com");
        when(identity.getFullName()).thenReturn("Alice");
        when(identity.getClaimAsString("preferred_username")).thenReturn("alice");
        when(identity.getClaimAsString("ouc_id")).thenReturn(" 20260001 ");
        when(identity.getClaimAsString("ouc_real_profile_picture")).thenReturn("https://sso.example/portal.jpg");

        DirectorySyncService sync = mock(DirectorySyncService.class);
        var service = new CustomOidcUserService(users, mock(PasswordEncoder.class), sync, "RESERVATION_USER");
        User claimed = ReflectionTestUtils.invokeMethod(service, "synchronizeUser", identity, "oidc");

        assertThat(claimed.getId()).isEqualTo(42L);
        assertThat(claimed.getRole()).isEqualTo(UserRole.RESERVATION_MANAGER);
        assertThat(claimed.getAuthProvider()).isEqualTo("oidc");
        assertThat(claimed.getExternalId()).isEqualTo("sub-1");
        assertThat(claimed.getUsername()).isEqualTo("alice");
        assertThat(claimed.getFullName()).isEqualTo("Alice");
        assertThat(claimed.getOucId()).isEqualTo("20260001");
        assertThat(claimed.getAvatarUrl()).isEqualTo("/api/uploads/avatars/preset.jpg");
        assertThat(claimed.getAvatarSource()).isEqualTo("LOCAL");
        verify(sync).usersChanged(Set.of(42L), Set.of(9L));
    }

    @Test void oidcLoginFillsPortalAvatarWhenUnsetAndRejectsDisabledPreprovisionedAccount() {
        User pending = new User();
        pending.setId(43L);
        pending.setUsername("20260003");
        pending.setOucId("20260003");
        pending.setFullName("Bob");
        pending.setAuthProvider(AccountIdentity.OIDC_PENDING);
        pending.setRole(UserRole.RESERVATION_USER);
        pending.setActive(true);

        when(users.findByExternalIdAndAuthProvider("sub-3", "oidc")).thenReturn(Optional.empty());
        when(users.findByOucIdForUpdate("20260003")).thenReturn(Optional.of(pending));
        when(users.save(any())).thenAnswer(call -> call.getArgument(0));

        OidcUser identity = mock(OidcUser.class);
        when(identity.getSubject()).thenReturn("sub-3");
        when(identity.getEmail()).thenReturn("bob@example.com");
        when(identity.getFullName()).thenReturn("Bob");
        when(identity.getClaimAsString("preferred_username")).thenReturn("20260003");
        when(identity.getClaimAsString("ouc_id")).thenReturn("20260003");
        when(identity.getClaimAsString("ouc_real_profile_picture")).thenReturn("https://sso.example/bob.jpg");

        DirectorySyncService sync = mock(DirectorySyncService.class);
        var service = new CustomOidcUserService(users, mock(PasswordEncoder.class), sync, "RESERVATION_USER");
        User claimed = ReflectionTestUtils.invokeMethod(service, "synchronizeUser", identity, "oidc");
        assertThat(claimed.getAvatarUrl()).isEqualTo("https://sso.example/bob.jpg");
        assertThat(claimed.getAvatarSource()).isEqualTo("OIDC");
        verify(sync).usersChanged(Set.of(43L), Set.of());

        User disabledPending = new User();
        disabledPending.setId(44L);
        disabledPending.setOucId("20260004");
        disabledPending.setAuthProvider(AccountIdentity.OIDC_PENDING);
        disabledPending.setActive(false);
        when(users.findByExternalIdAndAuthProvider("sub-4", "oidc")).thenReturn(Optional.empty());
        when(users.findByOucIdForUpdate("20260004")).thenReturn(Optional.of(disabledPending));
        OidcUser disabledIdentity = mock(OidcUser.class);
        when(disabledIdentity.getSubject()).thenReturn("sub-4");
        when(disabledIdentity.getClaimAsString("ouc_id")).thenReturn("20260004");
        assertThatThrownBy(() -> ReflectionTestUtils.invokeMethod(service, "synchronizeUser", disabledIdentity, "oidc"))
                .isInstanceOf(OAuth2AuthenticationException.class)
                .hasMessageContaining("停用");
    }

    @Test void existingBoundOidcAccountBackfillsOucIdOnLogin() {
        User bound = account();
        bound.setAuthProvider("oidc");
        bound.setExternalId("sub-2");
        bound.setOucId(null);
        when(users.findByExternalIdAndAuthProvider("sub-2", "oidc")).thenReturn(Optional.of(bound));
        when(users.findByOucId("20260002")).thenReturn(Optional.empty());
        when(users.save(any())).thenAnswer(call -> call.getArgument(0));

        OidcUser identity = mock(OidcUser.class);
        when(identity.getSubject()).thenReturn("sub-2");
        when(identity.getFullName()).thenReturn("Demo");
        when(identity.getClaimAsString("ouc_id")).thenReturn("20260002");

        var service = new CustomOidcUserService(users, mock(PasswordEncoder.class), "RESERVATION_USER");
        User updated = ReflectionTestUtils.invokeMethod(service, "synchronizeUser", identity, "oidc");
        assertThat(updated.getOucId()).isEqualTo("20260002");
    }
}
