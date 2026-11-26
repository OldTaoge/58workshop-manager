package club.itstudio.manager.service;

import club.itstudio.manager.entity.AccessControl;
import club.itstudio.manager.entity.AccessEvent;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.repository.AccessControlRepository;
import club.itstudio.manager.repository.AccessEventRepository;
import club.itstudio.manager.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccessEventServiceTest {

    @Mock
    private AccessEventRepository accessEventRepository;

    @Mock
    private AccessControlRepository accessControlRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AccessEventService accessEventService;

    @Test
    void resolvesEmployeeNumberToApplicationUser() {
        AccessControl control = new AccessControl();
        control.setId(1L);
        User user = new User();
        user.setId(42L);

        when(accessControlRepository.findById(1L)).thenReturn(Optional.of(control));
        when(userRepository.findById(42L)).thenReturn(Optional.of(user));
        when(accessEventRepository.save(any(AccessEvent.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Optional<AccessEvent> saved = accessEventService.createEvent(Map.of(
                "accessControlId", 1L,
                "employeeNo", "42",
                "eventTime", "2026-10-01T10:00:00",
                "deviceEventKey", "serial:100"
        ));

        assertThat(saved).isPresent();
        assertThat(saved.get().getUser()).isSameAs(user);
        assertThat(saved.get().getEmployeeNo()).isEqualTo("42");
    }
}
