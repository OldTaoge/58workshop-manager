package club.itstudio.manager.repository;

import club.itstudio.manager.dto.CreateAccessControlRequest;
import club.itstudio.manager.entity.*;
import club.itstudio.manager.service.AccessControlService;
import club.itstudio.manager.service.DoorAuthorizationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.DeserializationFeature;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import java.util.Set;
import static org.assertj.core.api.Assertions.*;

@DataJpaTest(properties = {"spring.jpa.hibernate.ddl-auto=create-drop", "spring.jpa.show-sql=false",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"}, showSql = false)
@Import({AccessControlService.class, DoorAuthorizationService.class})
class AccessControlCreationTest {
    @Autowired AccessControlRepository devices;
    @Autowired RoomRepository rooms;
    @Autowired DepartmentRepository departments;
    @Autowired AccessControlService service;

    Room room() {
        Room room = new Room(); room.setRoomName("Workshop"); room.setRoomNumber("R1"); room.setCapacity(10);
        return rooms.saveAndFlush(room);
    }

    Department department(String code, Department parent, boolean active) {
        Department department = new Department(); department.setDeptCode(code); department.setDeptName(code);
        department.setParentDepartment(parent); department.setActive(active);
        return departments.saveAndFlush(department);
    }

    CreateAccessControlRequest request(Set<Long> roomIds, Set<Long> departmentIds) {
        return new CreateAccessControlRequest(" Main door ", " AC-1 ", " Entrance ", " 192.0.2.1 ", " Note ", true, roomIds, departmentIds);
    }

    @Test void completeSetupPersistsBindingsAndPendingSyncInOneCreation() {
        Room room = room(); Department department = department("RD", null, true);
        AccessControl device = service.create(request(Set.of(room.getId()), Set.of(department.getId())));
        devices.flush();
        assertThat(devices.count()).isEqualTo(1);
        assertThat(device.getAccessName()).isEqualTo("Main door");
        assertThat(device.getAccessCode()).isEqualTo("AC-1");
        assertThat(device.getRooms()).containsExactly(room);
        assertThat(device.getAllowedDepartments()).containsExactly(department);
        assertThat(device.getNeedSync()).isTrue(); assertThat(device.isAuthorizationDirty()).isTrue();
        assertThat(device.getAuthorizationRevision()).isEqualTo(1);
        assertThat(device.getLastSyncTime()).isNull();
    }

    @Test void missingPermissionTargetDoesNotLeaveAPartiallyCreatedDevice() {
        Room room = room();
        assertThatThrownBy(() -> service.create(request(Set.of(room.getId()), Set.of(99999L))))
                .hasMessageContaining("部门已不存在");
        assertThat(devices.count()).isZero();
    }

    @Test void departmentUnderDisabledAncestorCannotBeGranted() {
        Department parent = department("DISABLED", null, false);
        Department child = department("CHILD", parent, true);
        assertThatThrownBy(() -> service.create(request(Set.of(), Set.of(child.getId()))))
                .hasMessageContaining("上级已停用");
        assertThat(devices.count()).isZero();
    }

    @Test void duplicateManagementCodeIsRejectedWithReadableMessage() {
        service.create(request(Set.of(), Set.of())); devices.flush();
        var duplicate = new CreateAccessControlRequest("Other door", " ac-1 ", null, null, null, false, null, null);
        assertThatThrownBy(() -> service.create(duplicate)).hasMessageContaining("管理编号已被使用");
        assertThat(devices.count()).isEqualTo(1);
    }

    @Test void olderBasicPayloadStillCreatesAnUnconfiguredDeviceAndInternalFieldsAreIgnored() throws Exception {
        var mapper = new ObjectMapper().disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        var request = mapper.readValue("""
                {"accessName":"Later","accessCode":"AC-2","active":false,
                 "id":99,"authorizationRevision":999,"lastSyncTime":"2020-01-01T00:00:00",
                 "allowedUsers":[{"id":1}],"rooms":[{"id":1}]}
                """, CreateAccessControlRequest.class);
        var device = service.create(request); devices.flush();
        assertThat(device.getId()).isNotEqualTo(99L);
        assertThat(device.getActive()).isFalse(); assertThat(device.getIpAddress()).isEmpty();
        assertThat(device.getRooms()).isEmpty(); assertThat(device.getAllowedUsers()).isEmpty();
        assertThat(device.getAuthorizationRevision()).isEqualTo(1); assertThat(device.getLastSyncTime()).isNull();
    }

    @Test void requestValidationRejectsBlankNamesOversizedFieldsAndInvalidIds() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var request = new CreateAccessControlRequest(" ", " ", null, "x".repeat(51), null, true, Set.of(-1L), Set.of());
            assertThat(factory.getValidator().validate(request)).extracting(error -> error.getPropertyPath().toString())
                    .anyMatch(path -> path.startsWith("roomIds"))
                    .contains("accessName", "accessCode", "ipAddress");
        }
    }
}
