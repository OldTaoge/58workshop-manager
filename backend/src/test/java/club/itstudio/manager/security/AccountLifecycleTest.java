package club.itstudio.manager.security;

import club.itstudio.manager.entity.*;
import club.itstudio.manager.repository.UserRepository;
import club.itstudio.manager.service.CurrentUserService;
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
}
