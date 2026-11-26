package club.itstudio.manager.controller;

import club.itstudio.manager.dto.UpdateOwnProfileRequest;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.entity.UserRole;
import club.itstudio.manager.service.CurrentUserService;
import club.itstudio.manager.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@SpringJUnitConfig(OwnProfileAuthorizationTest.Config.class)
@TestPropertySource(properties = "app.upload.path=.")
class OwnProfileAuthorizationTest {
    @Configuration
    @EnableMethodSecurity
    static class Config {
        @Bean UserController controller() { return new UserController(); }
    }
    @Autowired UserController controller;
    @MockBean UserService users;
    @MockBean CurrentUserService current;
    @BeforeEach void resetMocks() { reset(users, current); }
    @AfterEach void clearContext() { SecurityContextHolder.clearContext(); }

    @ParameterizedTest
    @EnumSource(UserRole.class)
    void eachAuthenticatedRoleCanUpdateOnlyTheCurrentIdentity(UserRole role) {
        var authentication = new UsernamePasswordAuthenticationToken("demo", "unused",
                List.of(new SimpleGrantedAuthority("ROLE_" + role.name())));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        User actor = new User(); actor.setId(7L); actor.setRole(role);
        when(current.requireCurrentUser(authentication)).thenReturn(actor);
        var request = new UpdateOwnProfileRequest("Test", "test@example.com", "123");
        controller.updateOwnProfile(request, authentication);
        verify(users).updateOwnProfile(7L, request);
        verifyNoMoreInteractions(users);
    }

    @Test
    void selfServiceDoesNotOpenTheAdministratorUpdateEndpoint() {
        var authentication = new UsernamePasswordAuthenticationToken("demo", "unused",
                List.of(new SimpleGrantedAuthority("ROLE_RESERVATION_USER")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        assertThatThrownBy(() -> controller.updateUser(99L, null)).isInstanceOf(AccessDeniedException.class);
        verifyNoInteractions(users);
    }
}
