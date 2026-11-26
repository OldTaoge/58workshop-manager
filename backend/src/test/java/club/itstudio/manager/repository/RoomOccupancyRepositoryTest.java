package club.itstudio.manager.repository;

import club.itstudio.manager.entity.Room;
import club.itstudio.manager.entity.RoomReservation;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.entity.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {"spring.jpa.hibernate.ddl-auto=create-drop", "spring.jpa.show-sql=false",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"}, showSql = false)
class RoomOccupancyRepositoryTest {
    @Autowired TestEntityManager entityManager;
    @Autowired RoomReservationRepository repository;

    @Test
    void overlappingWindowsIncludeCrossBoundaryReservationsAndExcludeAdjacentOrInactiveOnes() {
        Room room = new Room(); room.setRoomName("Test room"); room.setRoomNumber("TEST-UX"); room.setCapacity(10);
        entityManager.persist(room);
        User user = new User(); user.setUsername("ux-test"); user.setFullName("Test"); user.setPassword("unused"); user.setRole(UserRole.RESERVATION_USER);
        entityManager.persist(user);
        LocalDateTime day = LocalDateTime.of(2030, 1, 1, 0, 0);
        save(room, user, day.plusHours(8), day.plusHours(10), "IN_USE");
        save(room, user, day.plusHours(10), day.plusHours(11), "PENDING");
        save(room, user, day.plusHours(11), day.plusHours(12), "CONFIRMED");
        save(room, user, day.plusHours(9), day.plusHours(11), "CANCELLED");
        save(room, user, day.plusHours(9), day.plusHours(11), "COMPLETED");
        entityManager.flush();
        assertThat(repository.findOccupancy(day.plusHours(9), day.plusHours(11)))
                .extracting(RoomReservation::getStatus).containsExactly("IN_USE", "PENDING");
        assertThat(repository.findByDateRange(day.plusHours(9), day.plusHours(10)))
                .extracting(RoomReservation::getStatus).contains("IN_USE");
        assertThat(repository.findConflictingReservations(room.getId(), day.plusHours(12), day.plusHours(13))).isEmpty();
    }

    private void save(Room room, User user, LocalDateTime start, LocalDateTime end, String status) {
        RoomReservation reservation = new RoomReservation(); reservation.setRoom(room); reservation.setUser(user);
        reservation.setStartTime(start); reservation.setEndTime(end); reservation.setStatus(status);
        entityManager.persist(reservation);
    }
}
