package club.itstudio.manager.service;

import club.itstudio.manager.dto.DepartmentDto;
import club.itstudio.manager.dto.DeletionCheck;
import club.itstudio.manager.dto.DeletionCheck.Dependency;
import club.itstudio.manager.entity.Department;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@Transactional(isolation = org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
public class DepartmentService {
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private DirectoryMutationLock directoryLock;
    @Autowired private DirectorySyncService directorySync;
    @Autowired private WorkstationRepository workstationRepository;
    @Autowired private ConsumableRecordRepository consumableRecordRepository;
    @Autowired private AccessControlRepository accessControlRepository;

    public List<Department> getAllDepartments() { return departmentRepository.findAll(); }
    public Department getDepartmentById(Long id) {
        return departmentRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("部门不存在，ID：" + id));
    }
    public Optional<Department> getDepartmentByCode(String code) { return departmentRepository.findByDeptCode(code); }
    public List<Department> getDepartmentTree() { return departmentRepository.findRootDepartments(); }
    public List<Department> getChildDepartments(Long id) { return departmentRepository.findByParentDepartmentId(id); }
    public List<Department> searchDepartments(String keyword) { return departmentRepository.searchByKeyword(keyword.trim()); }

    @Transactional(readOnly = true)
    public List<DepartmentDto> getDirectory(boolean tree) {
        return (tree ? getDepartmentTree() : getAllDepartments()).stream().map(d -> DepartmentDto.from(d, tree)).toList();
    }
    @Transactional(readOnly = true)
    public DepartmentDto getDepartmentView(Long id) { return DepartmentDto.from(getDepartmentById(id), false); }

    public Department createDepartment(Department request) {
        directoryLock.lock();
        normalize(request);
        Department parent = resolveParent(null, request.getParentDepartment());
        validateUnique(null, request.getDeptCode(), request.getDeptName(), parent);
        Department d = new Department();
        copyFields(d, request);
        d.setParentDepartment(parent);
        d.setLevel(parent == null ? 1 : parent.getLevel() + 1);
        d.setManager(resolveManager(request.getManager(), null));
        setStatus(d, request.getActive());
        Department saved = departmentRepository.save(d);
        directorySync.departmentsChanged();
        return saved;
    }

    public Department updateDepartment(Long id, Department request) {
        directoryLock.lock();
        Department d = getDepartmentById(id);
        normalize(request);
        Department parent = resolveParent(id, request.getParentDepartment());
        validateUnique(id, request.getDeptCode(), request.getDeptName(), parent);
        User manager = resolveManager(request.getManager(), d.getManager());
        copyFields(d, request);
        d.setParentDepartment(parent);
        d.setLevel(parent == null ? 1 : parent.getLevel() + 1);
        updateChildrenLevels(d);
        d.setManager(manager);
        setStatus(d, request.getActive());
        Department saved = departmentRepository.save(d);
        directorySync.departmentsChanged();
        return saved;
    }

    public void deleteDepartment(Long id) {
        directoryLock.lock();
        Department d = getDepartmentById(id);
        DeletionCheck check = getDeletionCheck(id);
        if (!check.allowed()) throw new IllegalArgumentException(check.message());
        departmentRepository.delete(d);
        directorySync.departmentsChanged();
    }

    @Transactional(readOnly = true)
    public DeletionCheck getDeletionCheck(Long id) {
        Department d = getDepartmentById(id);
        return DeletionCheck.of(List.of(
                new Dependency("直属子部门", departmentRepository.countByParentDepartmentId(id), "/users?tab=departments", "先调整子部门上级"),
                new Dependency("部门成员", d.getUserCount(), "/users?tab=departments", "先从本部门移除成员，其他部门归属不受影响"),
                new Dependency("工位归属", workstationRepository.countByDepartmentId(id), "/workstations", "先调整工位所属部门"),
                new Dependency("耗材历史记录", consumableRecordRepository.countByDepartmentId(id), "/equipment", "保留历史，建议停用部门"),
                new Dependency("门禁部门授权", accessControlRepository.countByAllowedDepartmentsContaining(d), "/access-controls", "先解除门禁部门绑定并完成同步")
        ));
    }

    public Department updateDepartmentStatus(Long id, boolean active) {
        directoryLock.lock();
        Department d = getDepartmentById(id);
        setStatus(d, active);
        departmentRepository.save(d);
        directorySync.departmentsChanged();
        return d;
    }

    public Department setDepartmentManager(Long departmentId, Long managerId) {
        directoryLock.lock();
        Department d = getDepartmentById(departmentId);
        User ref = null;
        if (managerId != null) { ref = new User(); ref.setId(managerId); }
        d.setManager(resolveManager(ref, d.getManager()));
        return departmentRepository.save(d);
    }

    public List<User> getDepartmentUsers(Long id) { return new ArrayList<>(getDepartmentById(id).getUsers()); }
    public User moveUserToDepartment(Long userId, Long departmentId) {
        moveUsersToDepartment(List.of(userId), departmentId);
        return userRepository.findById(userId).orElseThrow();
    }
    public Map<String, Integer> moveUsersToDepartment(List<Long> userIds, Long departmentId) {
        return updateMembership(userIds, departmentId, true);
    }
    public Map<String, Integer> removeUsersFromDepartment(List<Long> userIds, Long departmentId) {
        return updateMembership(userIds, departmentId, false);
    }
    private Map<String, Integer> updateMembership(List<Long> userIds, Long departmentId, boolean add) {
        directoryLock.lock();
        if (userIds == null || userIds.isEmpty() || userIds.size() > 500
                || userIds.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new IllegalArgumentException("请选择1至500个有效用户");
        }
        Department d = getDepartmentById(departmentId);
        if (add && !DirectoryRules.enabled(d)) throw new IllegalArgumentException("不能向已停用部门添加成员，请先启用上级和当前部门");
        Set<Long> ids = new LinkedHashSet<>(userIds);
        List<User> users = ids.stream().map(id -> userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在，ID：" + id))).toList();
        if (add && users.stream().anyMatch(u -> !Boolean.TRUE.equals(u.getActive()))) {
            throw new IllegalArgumentException("不能添加已停用用户，所有成员均未变更");
        }
        int changed = 0;
        for (User user : users) {
            if (user.getDepartments() == null) user.setDepartments(new HashSet<>());
            boolean belongs = user.getDepartments().stream().anyMatch(dept -> dept.getId().equals(departmentId));
            if (belongs == add) continue;
            if (add) user.getDepartments().add(d);
            else user.getDepartments().removeIf(dept -> dept.getId().equals(departmentId));
            userRepository.save(user);
            changed++;
        }
        if (changed > 0) directorySync.usersChanged(ids, Set.of(departmentId));
        return Map.of("requested", ids.size(), "changed", changed, "unchanged", ids.size() - changed);
    }

    public Map<String, Object> getDepartmentStatistics(Long id) {
        Department d = getDepartmentById(id);
        Set<Long> userIds = new HashSet<>();
        collectUsers(d, userIds);
        return Map.of("departmentName", d.getDeptName(), "userCount", d.getUserCount(),
                "childDepartmentCount", d.getChildCount(), "level", d.getLevel(), "active", d.getActive(),
                "fullPath", d.getFullPath(), "totalUserCount", userIds.size());
    }
    private void collectUsers(Department d, Set<Long> userIds) {
        d.getUsers().forEach(u -> userIds.add(u.getId()));
        d.getChildDepartments().forEach(child -> collectUsers(child, userIds));
    }

    private Department resolveParent(Long id, Department ref) {
        if (ref == null) return null;
        if (ref.getId() == null) throw new IllegalArgumentException("请选择有效上级部门");
        Department parent = getDepartmentById(ref.getId());
        Set<Long> visited = new HashSet<>();
        for (Department ancestor = parent; ancestor != null; ancestor = ancestor.getParentDepartment()) {
            if (Objects.equals(id, ancestor.getId()) || !visited.add(ancestor.getId())) {
                throw new IllegalArgumentException("不能选择自身或子部门作为上级部门");
            }
        }
        return parent;
    }
    private void validateUnique(Long id, String code, String name, Department parent) {
        departmentRepository.findByDeptCode(code).filter(d -> !Objects.equals(id, d.getId()))
                .ifPresent(d -> { throw new IllegalArgumentException("部门编码已存在：" + code); });
        List<Department> siblings = parent == null ? departmentRepository.findRootDepartments()
                : departmentRepository.findByParentDepartmentId(parent.getId());
        if (siblings.stream().anyMatch(d -> !Objects.equals(id, d.getId()) && name.equalsIgnoreCase(d.getDeptName().trim()))) {
            throw new IllegalArgumentException("所选上级下已有同名部门：" + name);
        }
    }
    private User resolveManager(User ref, User existing) {
        if (ref == null) return null;
        if (ref.getId() == null) throw new IllegalArgumentException("请选择有效负责人");
        User manager = userRepository.findById(ref.getId()).orElseThrow(() -> new IllegalArgumentException("负责人不存在"));
        if (!Boolean.TRUE.equals(manager.getActive()) && (existing == null || !existing.getId().equals(manager.getId()))) {
            throw new IllegalArgumentException("不能选择已停用用户作为负责人");
        }
        return manager;
    }
    private void setStatus(Department d, Boolean active) {
        if (active == null) throw new IllegalArgumentException("请选择部门状态");
        if (active && d.getParentDepartment() != null && !DirectoryRules.enabled(d.getParentDepartment())) {
            throw new IllegalArgumentException("请先启用上级部门，再启用当前部门");
        }
        d.setActive(active);
        if (!active) for (Department child : d.getChildDepartments()) {
            setStatus(child, false); departmentRepository.save(child);
        }
    }
    private void updateChildrenLevels(Department d) {
        for (Department child : d.getChildDepartments()) {
            child.setLevel(d.getLevel() + 1); departmentRepository.save(child); updateChildrenLevels(child);
        }
    }
    private void normalize(Department d) {
        d.setDeptCode(DirectoryRules.required(d.getDeptCode(), 50, "部门编码"));
        d.setDeptName(DirectoryRules.required(d.getDeptName(), 100, "部门名称"));
        d.setDescription(DirectoryRules.optional(d.getDescription(), 255, "部门描述"));
        d.setPhone(DirectoryRules.optional(d.getPhone(), 20, "电话"));
        d.setAddress(DirectoryRules.optional(d.getAddress(), 200, "地址"));
        if (d.getSortOrder() == null) d.setSortOrder(0);
        if (d.getSortOrder() < 0 || d.getSortOrder() > 999) throw new IllegalArgumentException("排序号必须在0至999之间");
    }
    private void copyFields(Department target, Department request) {
        target.setDeptCode(request.getDeptCode()); target.setDeptName(request.getDeptName());
        target.setDescription(request.getDescription()); target.setSortOrder(request.getSortOrder());
        target.setPhone(request.getPhone()); target.setAddress(request.getAddress());
    }
}
