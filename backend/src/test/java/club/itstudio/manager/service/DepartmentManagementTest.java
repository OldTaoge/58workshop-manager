package club.itstudio.manager.service;

import club.itstudio.manager.dto.DepartmentDto;
import club.itstudio.manager.entity.*;
import club.itstudio.manager.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DepartmentManagementTest {
    @Mock DepartmentRepository departmentRepository;
    @Mock UserRepository userRepository;
    @Mock DirectoryMutationLock directoryLock;
    @Mock DirectorySyncService directorySync;
    @Mock WorkstationRepository workstationRepository;
    @Mock ConsumableRecordRepository consumableRecordRepository;
    @Mock AccessControlRepository accessControlRepository;
    @InjectMocks DepartmentService service;

    Department department(long id, String name) {
        Department d = new Department(); d.setId(id); d.setDeptName(name); d.setDeptCode("D" + id); return d;
    }
    User user(long id) { User u = new User(); u.setId(id); u.setUsername("u"+id); u.setFullName("User "+id); return u; }
    void known(Department d) { when(departmentRepository.findById(d.getId())).thenReturn(Optional.of(d)); }

    @Test void treeDtoPreservesParentsAtEveryDepthAndOmitsRecursiveIdentities() {
        Department root=department(1,"Root"), child=department(2,"Child"), leaf=department(3,"Leaf");
        root.addChildDepartment(child); child.addChildDepartment(leaf);
        var json=new ObjectMapper().findAndRegisterModules().valueToTree(DepartmentDto.from(root,true));
        assertThat(json.get("childDepartments").get(0).get("parentId").asLong()).isEqualTo(1);
        assertThat(json.get("childDepartments").get(0).get("childDepartments").get(0).get("parentId").asLong()).isEqualTo(2);
        assertThat(json.toString()).doesNotContain("password", "externalId", "\"users\"");
    }
    @Test void editingDescriptionPreservesSelectedParentAndLevel() {
        Department root=department(1,"Root"), child=department(2,"Child");root.addChildDepartment(child);known(root);known(child);
        Department request=department(2,"Child");request.setParentDepartment(root);request.setDescription("Updated");
        when(departmentRepository.save(child)).thenReturn(child);
        service.updateDepartment(2L,request);
        assertThat(child.getParentDepartment()).isSameAs(root);assertThat(child.getLevel()).isEqualTo(2);
        assertThat(child.getDescription()).isEqualTo("Updated");
    }
    @Test void rootDuplicateNameIsRejected() {
        when(departmentRepository.findRootDepartments()).thenReturn(List.of(department(1,"Same")));
        assertThatThrownBy(()->service.createDepartment(department(2," Same "))).hasMessageContaining("同名");
        verify(departmentRepository,never()).save(any());
    }
    @Test void moveChecksFinalParentEvenWhenNameIsUnchanged() {
        Department a=department(1,"A"),b=department(2,"B"),moving=department(3,"Same");a.addChildDepartment(moving);known(b);known(moving);
        when(departmentRepository.findByParentDepartmentId(2L)).thenReturn(List.of(department(4,"Same")));
        Department request=department(3,"Same");request.setParentDepartment(b);
        assertThatThrownBy(()->service.updateDepartment(3L,request)).hasMessageContaining("同名");
        assertThat(moving.getParentDepartment()).isSameAs(a);
    }
    @Test void renameAndMoveDoesNotCheckTheOldParent() {
        Department old=department(1,"Old"),target=department(2,"Target"),moving=department(3,"Before");old.addChildDepartment(moving);known(target);known(moving);
        Department request=department(3,"After");request.setParentDepartment(target);
        service.updateDepartment(3L,request);
        assertThat(moving.getParentDepartment()).isSameAs(target);assertThat(moving.getDeptName()).isEqualTo("After");
        verify(departmentRepository).findByParentDepartmentId(2L);
        verify(departmentRepository,never()).findByParentDepartmentId(1L);
    }
    @Test void cannotMoveToSelfOrDescendant() {
        Department root=department(1,"Root"),child=department(2,"Child");root.addChildDepartment(child);known(root);known(child);
        Department request=department(1,"Root");request.setParentDepartment(child);
        assertThatThrownBy(()->service.updateDepartment(1L,request)).hasMessageContaining("自身或子部门");
        request.setParentDepartment(root);
        assertThatThrownBy(()->service.updateDepartment(1L,request)).hasMessageContaining("自身或子部门");
    }
    @Test void movingABranchUpdatesAllDescendantLevels() {
        Department target=department(1,"Target"),moving=department(2,"Moving"),child=department(3,"Child");
        target.setLevel(3);moving.addChildDepartment(child);known(target);known(moving);
        Department request=department(2,"Moving");request.setParentDepartment(target);
        service.updateDepartment(2L,request);
        assertThat(moving.getLevel()).isEqualTo(4);assertThat(child.getLevel()).isEqualTo(5);
    }
    @Test void bothStatusEntrypointsDisableTheWholeBranchAndEnableOnlyTheSelectedDepartment() {
        Department root=department(1,"Root"),child=department(2,"Child");root.addChildDepartment(child);known(root);known(child);
        Department request=department(1,"Root");request.setActive(false);
        service.updateDepartment(1L,request);assertThat(child.getActive()).isFalse();
        assertThatThrownBy(()->service.updateDepartmentStatus(2L,true)).hasMessageContaining("先启用上级");
        service.updateDepartmentStatus(1L,true);assertThat(child.getActive()).isFalse();
        service.updateDepartmentStatus(2L,true);service.updateDepartmentStatus(1L,false);
        assertThat(child.getActive()).isFalse();verify(directorySync,atLeastOnce()).departmentsChanged();
    }
    @Test void countsPeopleOnceAcrossParentAndSiblingMemberships() {
        Department root=department(1,"Root"),a=department(2,"A"),b=department(3,"B");root.addChildDepartment(a);root.addChildDepartment(b);
        User one=user(1),two=user(2);root.setUsers(Set.of(one));a.setUsers(Set.of(one,two));b.setUsers(Set.of(two));known(root);
        assertThat(service.getDepartmentStatistics(1L)).containsEntry("totalUserCount",2).containsEntry("userCount",1);
    }
    @Test void invalidBatchNeverPartiallySavesValidMembers() {
        Department d=department(1,"Dept");known(d);when(userRepository.findById(10L)).thenReturn(Optional.of(user(10)));
        assertThatThrownBy(()->service.moveUsersToDepartment(List.of(10L,999L),1L)).hasMessageContaining("999");
        verify(userRepository,never()).save(any());verifyNoInteractions(directorySync);
    }
    @Test void addAndRemovePreserveOtherDepartmentsAndReportIdempotentChanges() {
        Department a=department(1,"A"),b=department(2,"B");known(b);User u=user(10);u.setDepartments(new HashSet<>(Set.of(a)));
        when(userRepository.findById(10L)).thenReturn(Optional.of(u));
        assertThat(service.moveUsersToDepartment(List.of(10L,10L),2L)).containsEntry("changed",1).containsEntry("requested",1);
        assertThat(service.moveUsersToDepartment(List.of(10L),2L)).containsEntry("changed",0);
        service.removeUsersFromDepartment(List.of(10L),2L);
        assertThat(u.getDepartments()).containsExactly(a);
        verify(directorySync,times(2)).usersChanged(Set.of(10L),Set.of(2L));
    }
    @Test void disabledDepartmentsAndUsersCannotReceiveNewMemberships() {
        Department d=department(1,"Disabled");d.setActive(false);known(d);
        assertThatThrownBy(()->service.moveUsersToDepartment(List.of(10L),1L)).hasMessageContaining("停用部门");
        d.setActive(true);User u=user(10);u.setActive(false);when(userRepository.findById(10L)).thenReturn(Optional.of(u));
        assertThatThrownBy(()->service.moveUsersToDepartment(List.of(10L),1L)).hasMessageContaining("停用用户");
    }
    @Test void deletionPreflightIncludesWorkstationsHistoricalRecordsAndDoorBindings() {
        Department d=department(1,"Dept");known(d);
        when(workstationRepository.countByDepartmentId(1L)).thenReturn(2L);
        when(consumableRecordRepository.countByDepartmentId(1L)).thenReturn(3L);
        when(accessControlRepository.countByAllowedDepartmentsContaining(d)).thenReturn(1L);
        var check=service.getDeletionCheck(1L);assertThat(check.allowed()).isFalse();
        assertThat(check.dependencies()).extracting(dep->dep.label()).containsExactly("工位归属","耗材历史记录","门禁部门授权");
    }
}
