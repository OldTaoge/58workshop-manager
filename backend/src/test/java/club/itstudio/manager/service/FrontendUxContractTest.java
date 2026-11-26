package club.itstudio.manager.service;

import club.itstudio.manager.dto.RoomOccupancyDto;
import club.itstudio.manager.dto.UpdateOwnProfileRequest;
import club.itstudio.manager.entity.*;
import club.itstudio.manager.repository.RoomReservationRepository;
import club.itstudio.manager.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.DeserializationFeature;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FrontendUxContractTest {
    @Mock RoomReservationRepository reservationRepository;
    @Mock UserRepository userRepository;
    @Mock DirectorySyncService directorySync;
    @InjectMocks RoomReservationService reservations;
    @InjectMocks UserService users;

    @Test
    void occupancyIncludesOtherParticipantsWithoutExposingTheirIdentity() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        Room room = new Room(); room.setId(5L);
        RoomReservation active = new RoomReservation(); active.setRoom(room);
        active.setStartTime(now.minusMinutes(30)); active.setEndTime(now.plusHours(1)); active.setStatus("CONFIRMED");
        User owner = new User(); owner.setFullName("Private Name"); owner.setPhone("Private Phone");
        active.setUser(owner); active.setPurpose("Private Purpose");
        RoomReservation pending = new RoomReservation(); pending.setRoom(room);
        pending.setStartTime(now.plusHours(2)); pending.setEndTime(now.plusHours(3)); pending.setStatus("PENDING");
        when(reservationRepository.findOccupancy(any(), any())).thenReturn(List.of(active, pending));
        List<RoomOccupancyDto> result = reservations.getOccupancy(now.minusHours(1), now.plusDays(1));
        assertThat(result).extracting(RoomOccupancyDto::status).containsExactly("IN_USE", "PENDING");
        var json = new ObjectMapper().findAndRegisterModules().valueToTree(result.get(0));
        assertThat(json.properties()).extracting(java.util.Map.Entry::getKey)
                .containsExactlyInAnyOrder("roomId", "startTime", "endTime", "status");
        assertThat(json.toString()).doesNotContain("Private");
    }

    @Test
    void invalidOccupancyWindowDoesNotQueryTheDatabase() {
        LocalDateTime start = LocalDateTime.now();
        assertThatThrownBy(() -> reservations.getOccupancy(start, start)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> reservations.getOccupancy(start, start.plusDays(32))).isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(reservationRepository);
    }

    @Test
    void selfProfileIgnoresPrivilegedAndOtherUserFields() throws Exception {
        User user = new User(); user.setId(7L); user.setUsername("original"); user.setRole(UserRole.RESERVATION_USER);
        user.setActive(true); user.setPassword("unchanged-hash"); user.setDepartments(Set.of());
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(userRepository.save(any())).thenAnswer(call -> call.getArgument(0));
        var request = new ObjectMapper().disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).readValue(
                "{\"id\":99,\"role\":\"SYSTEM_ADMIN\",\"active\":false,\"password\":\"new-password\",\"fullName\":\" Updated \",\"email\":\"a@example.com\",\"phone\":\"123\"}", UpdateOwnProfileRequest.class);
        var profile = users.updateOwnProfile(7L, request);
        assertThat(profile.getId()).isEqualTo(7L);
        assertThat(profile.getFullName()).isEqualTo("Updated");
        assertThat(profile.getPhone()).isEqualTo("123");
        assertThat(user.getUsername()).isEqualTo("original");
        assertThat(user.getRole()).isEqualTo(UserRole.RESERVATION_USER);
        assertThat(user.getActive()).isTrue();
        assertThat(user.getPassword()).isEqualTo("unchanged-hash");
        verify(userRepository, never()).findById(99L);
    }

    @Test
    void oidcIdentityRemainsManagedByTheProviderWhilePhoneCanBeUpdated() {
        User user = new User(); user.setId(7L); user.setAuthProvider("oidc");
        user.setFullName("SSO Name"); user.setEmail("sso@example.com"); user.setDepartments(Set.of());
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(userRepository.save(any())).thenAnswer(call -> call.getArgument(0));
        var result = users.updateOwnProfile(7L, new UpdateOwnProfileRequest("Other", "other@example.com", "123"));
        assertThat(result.getFullName()).isEqualTo("SSO Name");
        assertThat(result.getEmail()).isEqualTo("sso@example.com");
        assertThat(result.getPhone()).isEqualTo("123");
    }
}
