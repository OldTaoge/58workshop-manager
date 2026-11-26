package club.itstudio.manager.repository;

import club.itstudio.manager.dto.PersonalDoorGrantRequest;
import club.itstudio.manager.entity.*;
import club.itstudio.manager.service.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import java.time.LocalDateTime;
import java.util.*;
import static org.assertj.core.api.Assertions.*;

@DataJpaTest(properties={"spring.jpa.hibernate.ddl-auto=create-drop","spring.jpa.show-sql=false",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"},showSql=false)
@Import({AccessControlService.class,DoorAuthorizationService.class,RoomReservationService.class,DoorSyncService.class})
class DoorAuthorizationLifecycleTest {
    @Autowired UserRepository users;
    @Autowired RoomRepository rooms;
    @Autowired AccessControlRepository devices;
    @Autowired RoomReservationRepository reservations;
    @Autowired DepartmentRepository departments;
    @Autowired WorkstationRepository workstations;
    @Autowired DoorPersonalGrantRepository grants;
    @Autowired DoorUserSyncRecordRepository records;
    @Autowired AccessControlService access;
    @Autowired DoorAuthorizationService authorization;
    @Autowired RoomReservationService bookings;
    @Autowired DoorSyncService sync;
    @Autowired jakarta.persistence.EntityManager entityManager;
    User person,other; Room a,b; AccessControl door;

    @BeforeEach void fixtures() {
        person=user("main");other=user("other");a=room("A");b=room("B");
        door=new AccessControl();door.setAccessName("Synthetic shared door");door.setAccessCode("DOOR");door.setIpAddress("192.0.2.1");
        door.setAuthorizationModelVersion(2);door.setRooms(new HashSet<>(List.of(a,b)));door=devices.saveAndFlush(door);
    }
    User user(String name) {User u=new User();u.setUsername(name);u.setFullName(name);u.setPassword("unused");u.setRole(UserRole.RESERVATION_USER);return users.saveAndFlush(u);}
    Room room(String name) {Room r=new Room();r.setRoomName(name);r.setRoomNumber(name);r.setCapacity(10);return rooms.saveAndFlush(r);}
    RoomReservation reservation(Room room, LocalDateTime start, LocalDateTime end) {
        RoomReservation r=new RoomReservation();r.setRoom(room);r.setUser(person);r.setStatus("IN_USE");r.setStartTime(start);r.setEndTime(end);return reservations.saveAndFlush(r);
    }
    RoomReservation ongoing(Room room) {return reservation(room,LocalDateTime.now().minusHours(1),LocalDateTime.now().plusHours(1));}
    List<Map<String,Object>> allowed() {return access.getAllowedUsers(door.getId());}
    @SuppressWarnings("unchecked") List<Map<String,Object>> sources() {return (List<Map<String,Object>>)allowed().get(0).get("authorizationDetails");}
    PersonalDoorGrantRequest personal(LocalDateTime end) {return new PersonalDoorGrantRequest(Set.of(person.getId()),null,end,"Synthetic explicit grant");}

    @Test void cancelledReservationRevokesOnlyItsOwnAuthorityAndStoresSyncIntent() {
        var r=ongoing(a);assertThat(allowed()).hasSize(1);bookings.cancelReservation(r.getId(),person,false);
        assertThat(allowed()).isEmpty();assertThat(door.isAuthorizationDirty()).isTrue();assertThat(door.getAllowedUsers()).isEmpty();
    }
    @Test void endingRoomAReservationPreservesTheSamePersonsRoomBReservation() {
        reservation(a,LocalDateTime.now().minusHours(2),LocalDateTime.now().minusMinutes(1));var still=ongoing(b);
        bookings.refreshReservationStatuses();assertThat(allowed()).hasSize(1);
        assertThat(sources()).extracting(source->source.get("sourceId")).containsExactly(still.getId());
    }
    @Test void linkingRoomAfterReservationStartedImmediatelyIncludesParticipants() {
        ongoing(a);door.setRooms(new HashSet<>());devices.saveAndFlush(door);assertThat(allowed()).isEmpty();
        access.addRooms(door.getId(),Set.of(a.getId()));assertThat(allowed()).hasSize(1);
    }
    @Test void unlinkingRoomRemovesItsReservationButPreservesOtherRoom() {
        ongoing(a);ongoing(b);assertThat(sources()).hasSize(2);access.addRooms(door.getId(),Set.of(b.getId()));
        assertThat(allowed()).hasSize(1);assertThat(sources()).extracting(source->source.get("roomName")).containsExactly("B");
    }
    @Test void reservationCompletionCannotEraseIndependentPersonalAuthority() {
        authorization.grant(door.getId(),personal(null),other.getId());
        reservation(a,LocalDateTime.now().minusHours(2),LocalDateTime.now().minusMinutes(1));bookings.refreshReservationStatuses();
        assertThat(allowed()).hasSize(1);assertThat(allowed().get(0).get("authorizationSources")).isEqualTo(List.of("PERSONAL"));
        assertThat(grants.findByAccessControlIdAndRevokedAtIsNull(door.getId())).hasSize(1);
    }
    @Test void editingParticipantsAndMovingRoomRecalculatesBothDoorScopes() {
        var r=ongoing(a);r.setCoReservers(new HashSet<>(Set.of(other)));reservations.saveAndFlush(r);
        access.addRooms(door.getId(),Set.of(a.getId()));assertThat(allowed()).hasSize(2);
        RoomReservation details=new RoomReservation();details.setRoom(b);details.setUser(other);details.setCoReservers(Set.of());
        details.setStartTime(r.getStartTime());details.setEndTime(r.getEndTime());bookings.updateReservation(r.getId(),details);
        assertThat(allowed()).isEmpty();access.addRooms(door.getId(),Set.of(b.getId()));
        assertThat(allowed()).extracting(p->p.get("id")).containsExactly(other.getId());
    }
    @Test void deletingAnInUseReservationRecalculatesDoorAuthority() {
        var r=ongoing(a);assertThat(allowed()).hasSize(1);bookings.deleteReservation(r.getId());assertThat(allowed()).isEmpty();assertThat(door.isAuthorizationDirty()).isTrue();
    }
    @Test void clearingUnknownAssociationsPreservesAccountsAndExplicitPersonalGrants() {
        authorization.grant(door.getId(),personal(null),other.getId());
        door.setAllowedUsers(new HashSet<>(Set.of(person,other)));devices.saveAndFlush(door);
        assertThat(sync.clearUnknownUserLinks()).isEqualTo(2);devices.flush();
        assertThat(((Number)entityManager.createNativeQuery("SELECT COUNT(*) FROM access_control_users").getSingleResult()).longValue()).isZero();
        assertThat(door.getAllowedUsers()).isEmpty();assertThat(users.count()).isEqualTo(2);
        assertThat(grants.count()).isEqualTo(1);assertThat(allowed()).extracting(p->p.get("id")).containsExactly(person.getId());
        assertThat(records.findByAccessControlIdAndUserId(door.getId(),other.getId()).orElseThrow().getSyncStatus()).isEqualTo("REMOVED");
    }

    @Test void clearingUnknownAssociationPreservesIndependentReservationAccess() {
        ongoing(a);door.setAllowedUsers(new HashSet<>(Set.of(person)));devices.saveAndFlush(door);
        assertThat(sync.clearUnknownUserLinks()).isEqualTo(1);assertThat(allowed()).hasSize(1);assertThat(door.getAllowedUsers()).isEmpty();
        assertThat(sync.getPendingSyncTasks()).hasSize(1);
        assertThat(records.findByAccessControlId(door.getId()).get(0).getSyncStatus()).isEqualTo("PENDING");
    }

    @Test void reservationsUseHalfOpenTimeWindowsAndRequireConfirmation() {
        var start=LocalDateTime.now().withNano(0);var end=start.plusHours(1);var r=reservation(a,start,end);
        assertThat(authorization.resolve(door,start.minusNanos(1))).isEmpty();assertThat(authorization.resolve(door,start)).hasSize(1);
        assertThat(authorization.resolve(door,end)).isEmpty();r.setStatus("PENDING");reservations.saveAndFlush(r);
        assertThat(authorization.resolve(door,start)).isEmpty();r.setStatus("CONFIRMED");reservations.saveAndFlush(r);
        assertThat(authorization.resolve(door,start)).hasSize(1);
    }
    @Test void everyWorkstationAndDepartmentSourceIsRetainedWithoutDuplicatingPeople() {
        Department root=new Department();root.setDeptCode("ROOT");root.setDeptName("Root");root=departments.saveAndFlush(root);root.setUsers(new HashSet<>(Set.of(person)));
        person.setDepartments(new HashSet<>(Set.of(root)));users.saveAndFlush(person);door.setAllowedDepartments(new HashSet<>(Set.of(root)));devices.saveAndFlush(door);
        for(String code:List.of("W1","W2")){Workstation w=new Workstation();w.setWorkstationCode(code);w.setWorkstationName(code);w.setRoom(a);w.setAssignedUser(person);workstations.saveAndFlush(w);}
        ongoing(b);assertThat(allowed()).hasSize(1);assertThat(sources()).hasSize(4);
        assertThat(allowed().get(0).get("validUntil")).isNull();assertThat(allowed().get(0).get("authorizationSources")).isEqualTo(List.of("DEPARTMENT","RESERVATION","WORKSTATION"));
    }
    @Test void disabledAccountsAreExcludedFromAllSourcesIncludingPersonalAndCoReservation() {
        var r=ongoing(a);r.setCoReservers(new HashSet<>(Set.of(other)));reservations.saveAndFlush(r);
        authorization.grant(door.getId(),personal(null),other.getId());person.setActive(false);users.saveAndFlush(person);
        assertThat(allowed()).extracting(p->p.get("id")).containsExactly(other.getId());
    }
    @Test void workerDetectsAnExpiredPersonalGrantWithoutAnExternalMutationNotification() {
        var end=LocalDateTime.now().plusHours(1).withNano(0);authorization.grant(door.getId(),personal(end),other.getId());
        var tasks=sync.getPendingSyncTasks();assertThat(tasks).hasSize(1);
        var record=records.findByAccessControlId(door.getId()).get(0);sync.reportUserSyncResult(record.getId(),true,null,record.getSyncRevision());
        assertThat(sync.getPendingSyncTasks()).isEmpty();
        // Simulate the passage of its expiration boundary without queuing a business mutation.
        var grant=grants.findByAccessControlIdAndRevokedAtIsNull(door.getId()).get(0);grant.setValidUntil(LocalDateTime.now().minusMinutes(1));grants.saveAndFlush(grant);
        var deletes=sync.getPendingSyncTasks();assertThat(deletes).hasSize(1);assertThat(record.getSyncStatus()).isEqualTo("REMOVED");
    }
    @Test void taskCarriesCurrentReservationExpiryAndAStableIdentity() {
        var r=ongoing(a);var task=sync.getPendingSyncTasks().get(0);
        @SuppressWarnings("unchecked") var people=(List<Map<String,Object>>)task.get("users");
        @SuppressWarnings("unchecked") var valid=(Map<String,Object>)people.get(0).get("valid");
        assertThat(people.get(0).get("employeeNo")).isEqualTo(person.getId().toString());
        assertThat(valid.get("endTime")).isEqualTo(r.getEndTime().withNano(0).format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        assertThat(door.getAllowedUsers()).isEmpty();
    }
    @Test void legacyUpgradeQueuesUntrackedPeopleForRemovalOnlyOnce() {
        door.setAuthorizationModelVersion(0);door.setAllowedUsers(new HashSet<>(Set.of(person)));devices.saveAndFlush(door);
        assertThat(sync.getPendingSyncTasks()).hasSize(1);var record=records.findByAccessControlId(door.getId()).get(0);
        assertThat(record.getSyncStatus()).isEqualTo("REMOVED");sync.reportUserSyncResult(record.getId(),true,null,record.getSyncRevision());
        assertThat(sync.getPendingSyncTasks()).isEmpty();assertThat(door.getAllowedUsers()).isEmpty();
    }
    @Test void revokingOnePersonalRecordRetainsAnotherValidPersonalRecord() {
        authorization.grant(door.getId(),personal(null),other.getId());
        authorization.grant(door.getId(),personal(LocalDateTime.now().plusDays(1)),other.getId());
        var active=grants.findByAccessControlIdAndRevokedAtIsNull(door.getId());assertThat(active).hasSize(2);
        authorization.revokeGrant(door.getId(),active.get(0).getId());assertThat(allowed()).hasSize(1);
        assertThat(grants.findById(active.get(0).getId()).orElseThrow().getRevokedAt()).isNotNull();
        assertThat(sources()).hasSize(1);
    }
    @Test void futureAndExpiredPersonalRecordsAreVisibleButDoNotGrantAccessOutsideTheirWindows() {
        var start=LocalDateTime.now().plusHours(1).withNano(0);var end=start.plusHours(1);
        authorization.grant(door.getId(),new PersonalDoorGrantRequest(Set.of(person.getId()),start,end,"Future shift"),other.getId());
        assertThat(allowed()).isEmpty();assertThat(authorization.personalGrants(door.getId()).get(0).get("state")).isEqualTo("未开始");
        assertThat(authorization.resolve(door,start)).hasSize(1);assertThat(authorization.resolve(door,end)).isEmpty();
    }
    @Test void pausedOrUnaddressedDevicesAreCleanedWhileTheirRevocationTargetsRemainDurable() {
        door.setActive(false);door.setIpAddress("");door.setAllowedUsers(new HashSet<>(Set.of(person)));devices.saveAndFlush(door);
        assertThat(sync.clearUnknownUserLinks()).isEqualTo(1);assertThat(door.getAllowedUsers()).isEmpty();
        assertThat(sync.getPendingSyncTasks()).isEmpty();assertThat(records.findByAccessControlId(door.getId()).get(0).getSyncStatus()).isEqualTo("REMOVED");
        long revision=door.getAuthorizationRevision();assertThat(sync.clearUnknownUserLinks()).isZero();assertThat(door.getAuthorizationRevision()).isEqualTo(revision);
        door.setActive(true);door.setIpAddress("192.0.2.1");devices.saveAndFlush(door);assertThat(sync.getPendingSyncTasks()).hasSize(1);
    }

    @Test void clearingUnknownAccessDoesNotActivateOrEraseAnIndependentFuturePersonalGrant() {
        door.setAllowedUsers(new HashSet<>(Set.of(person)));devices.saveAndFlush(door);
        var start=LocalDateTime.now().plusDays(1);authorization.grant(door.getId(),new PersonalDoorGrantRequest(Set.of(person.getId()),start,start.plusDays(1),"Future shift"),other.getId());
        assertThat(sync.clearUnknownUserLinks()).isEqualTo(1);assertThat(allowed()).isEmpty();assertThat(sync.getPendingSyncTasks()).hasSize(1);
        assertThat(records.findByAccessControlId(door.getId()).get(0).getSyncStatus()).isEqualTo("REMOVED");
        assertThat(authorization.resolve(door,start)).hasSize(1);assertThat(grants.count()).isEqualTo(1);
    }


}
