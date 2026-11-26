package club.itstudio.manager.service;

import club.itstudio.manager.entity.Room;
import club.itstudio.manager.entity.RoomReservation;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.repository.RoomRepository;
import club.itstudio.manager.repository.RoomReservationRepository;
import club.itstudio.manager.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationLifecycleTest {
    @Mock RoomReservationRepository reservations;
    @Mock RoomRepository rooms;
    @Mock UserRepository users;
    @Mock AccessControlService access;
    @InjectMocks RoomReservationService service;

    @Test void pendingReservationExpiresAtStartInsteadOfBecomingCompleted() {
        Room room = new Room(); room.setId(1L); room.setStatus("AVAILABLE");
        RoomReservation reservation = new RoomReservation(); reservation.setId(2L); reservation.setRoom(room);
        reservation.setStatus("PENDING"); reservation.setStartTime(LocalDateTime.now().minusMinutes(2)); reservation.setEndTime(LocalDateTime.now().plusMinutes(30));
        when(reservations.findAll()).thenReturn(List.of(reservation));
        when(reservations.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        service.refreshReservationStatuses();
        assertThat(reservation.getStatus()).isEqualTo("EXPIRED");
        verify(access).syncAccessControlsForRoom(1L);
    }

    @Test void maintenanceRoomRejectsNewReservationBeforeConflictLookup() {
        Room room = new Room(); room.setId(1L); room.setStatus("MAINTENANCE");
        when(rooms.findByIdForUpdate(1L)).thenReturn(Optional.of(room));
        RoomReservation request = new RoomReservation(); request.setRoom(room);
        request.setStartTime(LocalDateTime.now().plusHours(1)); request.setEndTime(LocalDateTime.now().plusHours(2));
        assertThatThrownBy(() -> service.createReservation(request, user(7L), false))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("维护");
        verifyNoInteractions(reservations);
    }

    @Test void coReserverCanLeaveWithoutCancellingTheReservation() {
        User owner = user(1L), participant = user(2L); Room room = new Room(); room.setId(4L);
        RoomReservation reservation = new RoomReservation(); reservation.setId(3L); reservation.setRoom(room); reservation.setUser(owner);
        reservation.setCoReservers(new HashSet<>(List.of(participant))); reservation.setStatus("CONFIRMED");
        when(reservations.findByIdForUpdate(3L)).thenReturn(Optional.of(reservation));
        when(reservations.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        service.leaveReservation(3L, participant);
        assertThat(reservation.getStatus()).isEqualTo("CONFIRMED");
        assertThat(reservation.getCoReservers()).isEmpty();
        verify(access).syncAccessControlsForRoom(4L);
    }

    @Test void confirmationCannotResurrectAnExpiredPendingReservation() {
        Room room = new Room(); room.setId(8L); room.setStatus("AVAILABLE");
        RoomReservation reservation = new RoomReservation(); reservation.setId(9L); reservation.setRoom(room); reservation.setStatus("PENDING");
        reservation.setStartTime(LocalDateTime.now().minusMinutes(1)); reservation.setEndTime(LocalDateTime.now().plusMinutes(20));
        when(reservations.findByIdForUpdate(9L)).thenReturn(Optional.of(reservation));
        when(reservations.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        assertThatThrownBy(() -> service.confirmReservation(9L, user(1L))).isInstanceOf(RuntimeException.class);
        assertThat(reservation.getStatus()).isEqualTo("EXPIRED");
    }

    private User user(long id) { User user = new User(); user.setId(id); user.setUsername("u" + id); user.setActive(true); return user; }
}
