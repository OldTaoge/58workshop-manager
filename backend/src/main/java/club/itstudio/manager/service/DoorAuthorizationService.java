package club.itstudio.manager.service;

import club.itstudio.manager.entity.*;
import club.itstudio.manager.dto.PersonalDoorGrantRequest;
import club.itstudio.manager.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import java.time.LocalDateTime;
import java.util.*;

/** Business sources are authoritative; device rosters are only their delivery results. */
@Service
@Transactional(isolation = Isolation.READ_COMMITTED, readOnly = true)
public class DoorAuthorizationService {
    private final AccessControlRepository controls;
    private final WorkstationRepository workstations;
    private final RoomReservationRepository reservations;
    private final DoorPersonalGrantRepository grants;
    private final UserRepository users;

    public DoorAuthorizationService(AccessControlRepository controls, WorkstationRepository workstations,
            RoomReservationRepository reservations, DoorPersonalGrantRepository grants, UserRepository users) {
        this.controls = controls; this.workstations = workstations; this.reservations = reservations;
        this.grants = grants; this.users = users;
    }

    public List<Map<String, Object>> resolve(AccessControl control, LocalDateTime now) {
        Map<Long, Map<String, Object>> people = new TreeMap<>();
        for (Department department : control.getAllowedDepartments()) {
            collectDepartment(department, department, people, new HashSet<>());
        }
        Set<Long> roomIds = new HashSet<>();
        control.getRooms().forEach(room -> roomIds.add(room.getId()));
        if (!roomIds.isEmpty()) {
            for (Workstation workstation : workstations.findByRoomIdInAndAssignedUserIsNotNull(roomIds)) {
                if ("MAINTENANCE".equals(workstation.getStatus()) || "UNAVAILABLE".equals(workstation.getStatus())) continue;
                Map<String, Object> source = source("WORKSTATION", workstation.getId(), null, null);
                source.put("roomId", workstation.getRoom().getId()); source.put("roomName", workstation.getRoom().getRoomName());
                source.put("workstationCode", workstation.getWorkstationCode());
                source.put("label", workstation.getRoom().getRoomName() + " / 工位 " + workstation.getWorkstationCode());
                add(people, workstation.getAssignedUser(), source);
            }
            for (RoomReservation reservation : reservations.findEffectiveDoorReservations(roomIds, now)) {
                // Defensive checks also keep the contract safe with stale/custom repository implementations.
                if (!roomIds.contains(reservation.getRoom().getId())
                        || !("CONFIRMED".equals(reservation.getStatus()) || "IN_USE".equals(reservation.getStatus()))
                        || reservation.getStartTime().isAfter(now) || !reservation.getEndTime().isAfter(now)) continue;
                Set<User> participants = new LinkedHashSet<>(reservation.getCoReservers());
                participants.add(reservation.getUser());
                for (User participant : participants) {
                    Map<String, Object> source = source("RESERVATION", reservation.getId(), reservation.getStartTime(), reservation.getEndTime());
                    source.put("roomId", reservation.getRoom().getId()); source.put("roomName", reservation.getRoom().getRoomName());
                    source.put("participantRole", participant.getId().equals(reservation.getUser().getId()) ? "预约人" : "共同预约人");
                    source.put("label", reservation.getRoom().getRoomName() + " / 预约 #" + reservation.getId());
                    add(people, participant, source);
                }
            }
        }
        for (DoorPersonalGrant grant : grants.findByAccessControlIdAndRevokedAtIsNull(control.getId())) {
            if ((grant.getValidFrom() != null && grant.getValidFrom().isAfter(now))
                    || (grant.getValidUntil() != null && !grant.getValidUntil().isAfter(now))) continue;
            Map<String, Object> source = source("PERSONAL", grant.getId(), grant.getValidFrom(), grant.getValidUntil());
            source.put("label", "个人授权 #" + grant.getId()); source.put("reason", grant.getReason());
            source.put("grantedBy", grant.getGrantedBy()); add(people, grant.getUser(), source);
        }
        // The old allowedUsers set is intentionally absent: its origin is unverified.
        for (Map<String, Object> person : people.values()) {
            List<Map<String, Object>> details = details(person);
            List<String> types = details.stream().map(s -> (String) s.get("type")).distinct().sorted().toList();
            person.put("authorizationSources", types); person.put("authorizationSource", String.join("_AND_", types));
            person.put("isTemporary", types.contains("RESERVATION")); person.put("isWorkstation", types.contains("WORKSTATION"));
            person.put("isPersonal", types.contains("PERSONAL"));
            boolean indefinite = details.stream().anyMatch(s -> s.get("validUntil") == null);
            LocalDateTime end = indefinite ? null : details.stream().map(s -> (LocalDateTime) s.get("validUntil")).max(LocalDateTime::compareTo).orElse(null);
            LocalDateTime start = details.stream().anyMatch(s -> s.get("validFrom") == null) ? null
                    : details.stream().map(s -> (LocalDateTime) s.get("validFrom")).min(LocalDateTime::compareTo).orElse(null);
            person.put("validFrom", start); person.put("validUntil", end);
        }
        return new ArrayList<>(people.values());
    }

    private void collectDepartment(Department current, Department authorized, Map<Long, Map<String, Object>> people, Set<Long> visited) {
        if (!DirectoryRules.enabled(current) || !visited.add(current.getId())) return;
        for (User user : current.getUsers()) {
            Map<String, Object> source = source("DEPARTMENT", authorized.getId(), null, null);
            source.put("departmentId", current.getId()); source.put("departmentPath", path(current));
            source.put("authorizedDepartmentPath", path(authorized));
            source.put("label", "部门 " + path(current) + (authorized.getId().equals(current.getId()) ? "" : "（由 " + path(authorized) + " 授权）"));
            add(people, user, source);
        }
        for (Department child : current.getChildDepartments()) collectDepartment(child, authorized, people, visited);
    }

    private String path(Department department) {
        List<String> names = new ArrayList<>(); Set<Long> visited = new HashSet<>();
        while (department != null && visited.add(department.getId())) { names.add(department.getDeptName()); department = department.getParentDepartment(); }
        Collections.reverse(names); return String.join(" / ", names);
    }

    private Map<String, Object> source(String type, Long id, LocalDateTime start, LocalDateTime end) {
        Map<String, Object> source = new LinkedHashMap<>();
        source.put("type", type); source.put("sourceId", id); source.put("validFrom", start); source.put("validUntil", end); return source;
    }

    private void add(Map<Long, Map<String, Object>> people, User user, Map<String, Object> source) {
        if (user == null || user.getId() == null || !Boolean.TRUE.equals(user.getActive())) return;
        Map<String, Object> person = people.computeIfAbsent(user.getId(), ignored -> {
            Map<String, Object> p = new LinkedHashMap<>(); p.put("id", user.getId()); p.put("username", user.getUsername()); p.put("fullName", user.getFullName());
            p.put("avatarUrl", user.getAvatarUrl());
            p.put("departments", user.getDepartments().stream().map(d -> Map.of("id", d.getId(), "deptName", d.getDeptName())).toList());
            p.put("authorizationDetails", new ArrayList<Map<String, Object>>()); return p;
        });
        if (!details(person).contains(source)) details(person).add(source);
    }

    @SuppressWarnings("unchecked") private List<Map<String, Object>> details(Map<String, Object> person) {
        return (List<Map<String, Object>>) person.get("authorizationDetails");
    }

    @Transactional public AccessControl grant(Long id, PersonalDoorGrantRequest request, Long actor) {
        AccessControl control = locked(id); validateIds(request.userIds());
        LocalDateTime now = LocalDateTime.now();
        if (request.validUntil() != null && (!request.validUntil().isAfter(now)
                || (request.validFrom() != null && !request.validUntil().isAfter(request.validFrom())))) throw new IllegalArgumentException("授权结束时间必须晚于开始时间及当前时间");
        String reason = DirectoryRules.required(request.reason(), 500, "授权原因");
        List<User> selected = request.userIds().stream().map(userId -> users.findById(userId).orElseThrow(() -> new IllegalArgumentException("用户已不存在"))).toList();
        if (selected.stream().anyMatch(user -> !Boolean.TRUE.equals(user.getActive()))) throw new IllegalArgumentException("停用账号不能新增个人授权");
        for (User user : selected) {
            DoorPersonalGrant grant = new DoorPersonalGrant(); grant.setAccessControl(control); grant.setUser(user); grant.setValidFrom(request.validFrom());
            grant.setValidUntil(request.validUntil()); grant.setReason(reason); grant.setGrantedBy(actor); grants.save(grant);
        }
        mark(control); return control;
    }

    @Transactional public AccessControl revoke(Long id, Set<Long> userIds) {
        AccessControl control = locked(id); validateIds(userIds); LocalDateTime now = LocalDateTime.now();
        for (DoorPersonalGrant grant : grants.findByAccessControlIdAndRevokedAtIsNull(id)) if (userIds.contains(grant.getUser().getId())) {
            grant.setRevokedAt(now); grants.save(grant);
        }
        mark(control); return control;
    }

    public List<Map<String, Object>> personalGrants(Long id) {
        controls.findById(id).orElseThrow(() -> new IllegalArgumentException("门禁不存在"));
        LocalDateTime now = LocalDateTime.now();
        return grants.findByAccessControlIdAndRevokedAtIsNull(id).stream().map(grant -> {
            Map<String, Object> result = new LinkedHashMap<>(); result.put("id", grant.getId()); result.put("userId", grant.getUser().getId());
            result.put("username", grant.getUser().getUsername()); result.put("fullName", grant.getUser().getFullName());
            result.put("validFrom", grant.getValidFrom()); result.put("validUntil", grant.getValidUntil()); result.put("reason", grant.getReason());
            result.put("grantedBy", grant.getGrantedBy()); result.put("createdAt", grant.getCreatedAt());
            result.put("state", !Boolean.TRUE.equals(grant.getUser().getActive()) ? "账号停用" : grant.getValidUntil() != null && !grant.getValidUntil().isAfter(now)
                    ? "已到期" : grant.getValidFrom() != null && grant.getValidFrom().isAfter(now) ? "未开始" : "有效"); return result;
        }).toList();
    }

    @Transactional public void revokeGrant(Long id, Long grantId) {
        AccessControl control = locked(id);
        DoorPersonalGrant grant = grants.findById(grantId).orElseThrow(() -> new IllegalArgumentException("授权记录不存在"));
        if (!grant.getAccessControl().getId().equals(id)) throw new IllegalArgumentException("授权记录不属于当前门禁");
        if (grant.getRevokedAt() == null) { grant.setRevokedAt(LocalDateTime.now()); grants.save(grant); mark(control); }
    }

    private void validateIds(Set<Long> ids) {
        if (ids == null || ids.isEmpty() || ids.size() > 500 || ids.stream().anyMatch(id -> id == null || id <= 0)) throw new IllegalArgumentException("请选择1至500名有效用户");
    }
    private AccessControl locked(Long id) { return controls.findByIdForUpdate(id).orElseThrow(() -> new IllegalArgumentException("门禁不存在")); }
    private void mark(AccessControl control) {
        control.setAuthorizationRevision(control.getAuthorizationRevision() + 1); control.setAuthorizationDirty(true); control.setNeedSync(true); controls.save(control);
    }
}
