package club.itstudio.manager.service;

import club.itstudio.manager.entity.AccessControl;
import club.itstudio.manager.dto.UserProfileDto;
import club.itstudio.manager.dto.UpdateOwnProfileRequest;
import club.itstudio.manager.dto.DeletionCheck;
import club.itstudio.manager.dto.DeletionCheck.Dependency;
import club.itstudio.manager.security.AccountIdentity;
import club.itstudio.manager.repository.WorkstationRepository;
import club.itstudio.manager.repository.AccessEventRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import club.itstudio.manager.entity.Department;
import club.itstudio.manager.entity.Equipment;
import club.itstudio.manager.entity.Room;
import club.itstudio.manager.entity.RoomReservation;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.entity.UserRole;
import club.itstudio.manager.repository.AccessControlRepository;
import club.itstudio.manager.repository.AnnouncementRepository;
import club.itstudio.manager.repository.ConsumableRecordRepository;
import club.itstudio.manager.repository.DepartmentRepository;
import club.itstudio.manager.repository.DoorUserSyncRecordRepository;
import club.itstudio.manager.repository.EquipmentRepository;
import club.itstudio.manager.repository.EquipmentUsageRecordRepository;
import club.itstudio.manager.repository.RoomRepository;
import club.itstudio.manager.repository.RoomReservationRepository;
import club.itstudio.manager.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(isolation = org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private RoomReservationRepository roomReservationRepository;

    @Autowired
    private ConsumableRecordRepository consumableRecordRepository;

    @Autowired
    private EquipmentUsageRecordRepository equipmentUsageRecordRepository;

    @Autowired
    private DoorUserSyncRecordRepository doorUserSyncRecordRepository;
    @Autowired private club.itstudio.manager.repository.DoorPersonalGrantRepository doorPersonalGrantRepository;

    @Autowired
    private AnnouncementRepository announcementRepository;

    @Autowired
    private AccessControlRepository accessControlRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired private DirectoryMutationLock directoryLock;
    @Autowired private DirectorySyncService directorySync;
    @Autowired private WorkstationRepository workstationRepository;
    @Autowired private AccessEventRepository accessEventRepository;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public UserProfileDto getOwnProfile(Long userId) {
        return UserProfileDto.from(userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("当前用户不存在")));
    }

    public UserProfileDto updateOwnProfile(Long userId, UpdateOwnProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("当前用户不存在"));
        // OIDC refreshes these identity fields at every login; do not offer a temporary local edit.
        if (user.getAuthProvider() == null || user.getAuthProvider().isBlank()
                || "LOCAL".equalsIgnoreCase(user.getAuthProvider())) {
            user.setFullName(request.fullName().trim());
            user.setEmail(request.email() == null ? "" : request.email().trim());
        }
        user.setPhone(request.phone() == null ? "" : request.phone().trim());
        User saved = userRepository.save(user);
        directorySync.usersChanged(Set.of(userId), departmentIds(saved));
        return UserProfileDto.from(saved);
    }

    public List<User> searchByFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return List.of();
        }
        return userRepository.findByFullNameAndActiveTrue(fullName.trim());
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public User createUser(User user) {
        directoryLock.lock();
        normalizeIdentity(user);
        String oucId = normalizeOucId(user.getOucId());
        if (user.getRole() == null) throw new IllegalArgumentException("请选择角色");
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("用户名已存在：" + user.getUsername());
        }
        if (oucId != null && userRepository.existsByOucId(oucId)) {
            throw new IllegalArgumentException("学工号已存在：" + oucId);
        }
        if (user.getActive() == null) {
            user.setActive(true);
        }
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new RuntimeException("密码不能为空");
        }
        if (user.getPassword().length() > 200) throw new IllegalArgumentException("密码最多200个字符");
        user.setId(null);
        user.setOucId(oucId);
        user.setAuthProvider("LOCAL");
        user.setExternalId(null);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setDepartments(resolveDepartments(user.getDepartments(), Set.of()));

        User saved = userRepository.save(user);
        directorySync.usersChanged(Set.of(saved.getId()), departmentIds(saved));
        return saved;
    }

    public User createPreprovisionedOidcUser(User user) {
        directoryLock.lock();
        String oucId = DirectoryRules.required(user.getOucId(), 50, "学工号");
        user.setOucId(oucId);
        if (user.getUsername() == null || user.getUsername().isBlank()) {
            user.setUsername(oucId);
        }
        normalizeIdentity(user);
        if (user.getRole() == null) throw new IllegalArgumentException("请选择角色");
        if (userRepository.existsByOucId(oucId)) {
            throw new IllegalArgumentException("学工号已存在：" + oucId);
        }
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("用户名已存在：" + user.getUsername());
        }
        if (user.getActive() == null) {
            user.setActive(true);
        }
        user.setId(null);
        user.setAuthProvider(AccountIdentity.OIDC_PENDING);
        user.setExternalId(null);
        user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
        user.setDepartments(resolveDepartments(user.getDepartments(), Set.of()));

        User saved = userRepository.save(user);
        directorySync.usersChanged(Set.of(saved.getId()), departmentIds(saved));
        return saved;
    }

    public User updateUser(Long id, User userDetails) {
        List<User> administrators = directoryLock.lock();
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在，ID：" + id));
        normalizeIdentity(userDetails);
        String normalizedOucId = normalizeOucId(userDetails.getOucId());
        if (userDetails.getRole() == null) throw new IllegalArgumentException("请选择角色");
        Boolean active = userDetails.getActive() == null ? user.getActive() : userDetails.getActive();
        protectAdministrator(user, userDetails.getRole(), active, administrators);
        Set<Long> oldDepartmentIds = departmentIds(user);

        if (AccountIdentity.isPendingOidc(user)) {
            if (userDetails.getPassword() != null && !userDetails.getPassword().isEmpty()) {
                throw new IllegalArgumentException("统一认证账号请到认证平台修改密码");
            }
            String nextOucId = DirectoryRules.required(
                    normalizedOucId != null ? normalizedOucId : userDetails.getUsername(), 50, "学工号");
            if (!Objects.equals(user.getOucId(), nextOucId)
                    && userRepository.existsByOucId(nextOucId)) {
                throw new IllegalArgumentException("学工号已存在：" + nextOucId);
            }
            if (!Objects.equals(user.getUsername(), nextOucId)
                    && userRepository.existsByUsername(nextOucId)) {
                throw new RuntimeException("用户名已存在：" + nextOucId);
            }
            user.setOucId(nextOucId);
            user.setUsername(nextOucId);
        } else if (!AccountIdentity.isLocal(user)) {
            if (!Objects.equals(user.getUsername(), userDetails.getUsername())
                    || !Objects.equals(user.getFullName(), userDetails.getFullName())
                    || !DirectoryRules.optional(user.getEmail(), 100, "邮箱").equals(userDetails.getEmail())
                    || (normalizedOucId != null && !Objects.equals(user.getOucId(), normalizedOucId))) {
                throw new IllegalArgumentException("统一认证账号的用户名、姓名和邮箱由认证平台维护");
            }
            if (userDetails.getPassword() != null && !userDetails.getPassword().isEmpty()) {
                throw new IllegalArgumentException("统一认证账号请到认证平台修改密码");
            }
        } else {
            if (normalizedOucId != null
                    && !Objects.equals(user.getOucId(), normalizedOucId)
                    && userRepository.existsByOucId(normalizedOucId)) {
                throw new IllegalArgumentException("学工号已存在：" + normalizedOucId);
            }
            if (!user.getUsername().equals(userDetails.getUsername())
                    && userRepository.existsByUsername(userDetails.getUsername())) {
                throw new RuntimeException("用户名已存在：" + userDetails.getUsername());
            }
            user.setUsername(userDetails.getUsername());
            user.setOucId(normalizedOucId);
            if (userDetails.getPassword() != null && !userDetails.getPassword().isEmpty()) {
                if (userDetails.getPassword().isBlank() || userDetails.getPassword().length() > 200) {
                    throw new IllegalArgumentException("密码不能为空白，且最多200个字符");
                }
                user.setPassword(passwordEncoder.encode(userDetails.getPassword()));
            }
        }

        user.setFullName(userDetails.getFullName());
        user.setEmail(userDetails.getEmail());
        user.setPhone(userDetails.getPhone());
        user.setDepartments(resolveDepartments(userDetails.getDepartments(), oldDepartmentIds));
        user.setRole(userDetails.getRole());
        user.setActive(active);

        User saved = userRepository.save(user);
        oldDepartmentIds.addAll(departmentIds(saved));
        directorySync.usersChanged(Set.of(id), oldDepartmentIds);
        return saved;
    }

    public void deleteUser(Long id) {
        List<User> administrators = directoryLock.lock();
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在，ID：" + id));
        rejectSelf(id, "不能删除当前登录账号，请由其他管理员处理");
        protectAdministrator(user, user.getRole(), false, administrators);
        DeletionCheck check = getDeletionCheck(id);
        if (!check.allowed()) throw new IllegalArgumentException(check.message());
        Set<Long> oldDepartmentIds = departmentIds(user);

        // 3. 清理可以安全移除的引用数据
        directorySync.usersChanged(Set.of(id), oldDepartmentIds);
        // 门禁通行权限（access_control_users 联结表由 AccessControl 持有）
        for (AccessControl accessControl : accessControlRepository.findByAllowedUsersContaining(user)) {
            accessControl.getAllowedUsers().remove(user);
        }
        // Historical co-reserver relationships are protected by the deletion preflight.
        // user_departments / user_managed_rooms / user_managed_equipment 由 Hibernate 作为持有方自动清理

        userRepository.delete(user);
    }

    public User updateUserStatus(Long id, boolean active) {
        List<User> administrators = directoryLock.lock();
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在，ID：" + id));
        if (!active) rejectSelf(id, "不能停用当前登录账号，请由其他管理员处理");
        protectAdministrator(user, user.getRole(), active, administrators);
        user.setActive(active);
        User saved = userRepository.save(user);
        directorySync.usersChanged(Set.of(id), departmentIds(saved));
        return saved;
    }

    public User updateAvatar(Long id, String avatarUrl, String avatarSource) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在，ID：" + id));
        user.setAvatarUrl(avatarUrl);
        user.setAvatarSource(avatarSource);
        User saved = userRepository.save(user);
        directorySync.usersChanged(Set.of(id), departmentIds(saved));
        return saved;
    }

    @Transactional(readOnly = true)
    public DeletionCheck getDeletionCheck(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        var snapshot = AccountIdentity.snapshot(SecurityContextHolder.getContext().getAuthentication());
        return DeletionCheck.of(List.of(
                new Dependency("当前登录账号", snapshot != null && id.equals(snapshot.getId()) ? 1 : 0, "/profile", "不能删除当前登录账号"),
                new Dependency("部门负责人", departmentRepository.findByManagerId(id).size(), "/users?tab=departments", "先重新指定负责人"),
                new Dependency("房间预约记录", roomReservationRepository.countByUserId(id), "/room-reservation", "保留历史，建议停用账号"),
                new Dependency("共同预约记录", roomReservationRepository.countByCoReserversContaining(user), "/room-reservation", "保留参与记录，建议停用账号"),
                new Dependency("耗材记录", consumableRecordRepository.countByUserId(id), "/equipment", "保留历史，建议停用账号"),
                new Dependency("设备使用记录", equipmentUsageRecordRepository.countByUserId(id), "/usage-records", "保留历史，建议停用账号"),
                new Dependency("门禁同步记录", doorUserSyncRecordRepository.countByUserId(id), "/access-controls", "先停用账号，等待设备撤权同步完成"),
                new Dependency("个人门禁授权历史", doorPersonalGrantRepository.countByUserId(id), "/access-controls", "保留授权记录，建议停用账号"),
                new Dependency("待清理旧门禁关联", accessControlRepository.findByAllowedUsersContaining(user).size(), "/access-controls", "等待旧关联自动清理及设备撤权完成"),
                new Dependency("公告", announcementRepository.countByAuthorId(id), "/announcements", "保留历史，建议停用账号"),
                new Dependency("工位分配", workstationRepository.countByAssignedUserId(id), "/workstations", "先解除工位使用人分配"),
                new Dependency("门禁事件", accessEventRepository.countByUserId(id), "/access-controls", "保留历史，建议停用账号")
        ));
    }

    private void protectAdministrator(User user, UserRole role, Boolean active, List<User> administrators) {
        if (user.getRole() == UserRole.SYSTEM_ADMIN && Boolean.TRUE.equals(user.getActive())
                && (role != UserRole.SYSTEM_ADMIN || !Boolean.TRUE.equals(active)) && administrators.size() <= 1) {
            throw new IllegalArgumentException("必须保留至少一位启用的系统管理员");
        }
        if (!Boolean.TRUE.equals(active)) rejectSelf(user.getId(), "不能停用当前登录账号");
    }

    private void rejectSelf(Long id, String message) {
        User snapshot = AccountIdentity.snapshot(SecurityContextHolder.getContext().getAuthentication());
        if (snapshot != null && id.equals(snapshot.getId())) throw new IllegalArgumentException(message);
    }

    private void normalizeIdentity(User user) {
        user.setUsername(DirectoryRules.required(user.getUsername(), 50, "用户名"));
        user.setFullName(DirectoryRules.required(user.getFullName(), 100, "姓名"));
        user.setEmail(DirectoryRules.optional(user.getEmail(), 100, "邮箱"));
        user.setPhone(DirectoryRules.optional(user.getPhone(), 20, "电话"));
    }

    private String normalizeOucId(String value) {
        String normalized = DirectoryRules.optional(value, 50, "学工号");
        return normalized.isBlank() ? null : normalized;
    }

    private Set<Department> resolveDepartments(Set<Department> requested, Set<Long> allowedDisabledIds) {
        if (requested == null || requested.isEmpty()) {
            return new HashSet<>();
        }
        Set<Department> departments = new HashSet<>();
        for (Department dept : requested) {
            if (dept != null && dept.getId() != null) {
                Department department = departmentRepository.findById(dept.getId())
                        .orElseThrow(() -> new RuntimeException("部门不存在，ID：" + dept.getId()));
                if ((allowedDisabledIds == null || !allowedDisabledIds.contains(department.getId()))
                        && !DirectoryRules.enabled(department)) {
                    throw new IllegalArgumentException("不能加入已停用部门：" + department.getDeptName());
                }
                departments.add(department);
            }
        }
        return departments;
    }

    private Set<Long> departmentIds(User user) {
        return user.getDepartments() == null ? new HashSet<>() : user.getDepartments().stream()
                .map(Department::getId).collect(Collectors.toCollection(HashSet::new));
    }

    public User assignManagedRooms(Long userId, List<Long> roomIds) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在，ID：" + userId));
        if (user.getRole() != UserRole.RESERVATION_MANAGER && user.getRole() != UserRole.SYSTEM_ADMIN) {
            throw new RuntimeException("只有预约与使用管理员或系统管理员可以被指派管理房间");
        }

        Set<Room> rooms = new HashSet<>();
        for (Long roomId : roomIds) {
            Room room = roomRepository.findById(roomId)
                    .orElseThrow(() -> new RuntimeException("房间不存在，ID：" + roomId));
            rooms.add(room);
        }
        user.setManagedRooms(rooms);
        return userRepository.save(user);
    }

    public User assignManagedEquipment(Long userId, List<Long> equipmentIds) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在，ID：" + userId));
        if (user.getRole() != UserRole.RESERVATION_MANAGER && user.getRole() != UserRole.SYSTEM_ADMIN) {
            throw new RuntimeException("只有预约与使用管理员或系统管理员可以被指派管理设备");
        }

        Set<Equipment> equipmentSet = new HashSet<>();
        for (Long equipmentId : equipmentIds) {
            Equipment equipment = equipmentRepository.findById(equipmentId)
                    .orElseThrow(() -> new RuntimeException("设备不存在，ID：" + equipmentId));
            equipmentSet.add(equipment);
        }
        user.setManagedEquipment(equipmentSet);
        return userRepository.save(user);
    }
}

