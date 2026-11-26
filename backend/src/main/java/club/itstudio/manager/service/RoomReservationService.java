package club.itstudio.manager.service;

import club.itstudio.manager.entity.Room;
import club.itstudio.manager.dto.RoomOccupancyDto;
import club.itstudio.manager.entity.RoomReservation;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.repository.RoomRepository;
import club.itstudio.manager.repository.RoomReservationRepository;
import club.itstudio.manager.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class RoomReservationService {

    @Autowired
    private RoomReservationRepository reservationRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccessControlService accessControlService;

    @Autowired(required = false)
    private CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public List<RoomOccupancyDto> getOccupancy(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null || !startTime.isBefore(endTime)
                || endTime.isAfter(startTime.plusDays(31))) {
            throw new IllegalArgumentException("请选择有效的查询区间，最长31天");
        }
        LocalDateTime now = LocalDateTime.now();
        return reservationRepository.findOccupancy(startTime, endTime).stream()
                .filter(r -> !"PENDING".equals(r.getStatus()) || r.getStartTime().isAfter(now))
                .map(r -> new RoomOccupancyDto(r.getRoom().getId(), r.getStartTime(), r.getEndTime(),
                        !r.getStartTime().isAfter(now) && !"PENDING".equals(r.getStatus())
                                ? "IN_USE" : r.getStatus()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RoomOccupancyDto> getSchedule(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null || !startTime.isBefore(endTime) || endTime.isAfter(startTime.plusDays(31))) {
            throw new IllegalArgumentException("请选择有效的查询区间，最长31天");
        }
        LocalDateTime now = LocalDateTime.now();
        return reservationRepository.findSchedule(startTime, endTime).stream()
                .filter(r -> !"PENDING".equals(r.getStatus()) || r.getStartTime().isAfter(now))
                .map(r -> new RoomOccupancyDto(r.getRoom().getId(), r.getStartTime(), r.getEndTime(),
                        !r.getStartTime().isAfter(now) && !"PENDING".equals(r.getStatus()) && r.getEndTime().isAfter(now) ? "IN_USE" : r.getStatus()))
                .toList();
    }

    public List<RoomReservation> getAllReservations(User actor, boolean canManage) {
        List<RoomReservation> reservations = canManage
                ? reservationRepository.findAll()
                : reservationRepository.findByUserOrCoReserver(actor);
        reservations.forEach(this::updateStatusIfNeeded);
        return reservations;
    }

    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<RoomReservation> getReservationPage(User actor, boolean canManage, org.springframework.data.domain.Pageable pageable) {
        return canManage ? reservationRepository.findAll(pageable) : reservationRepository.findPageByUserOrCoReserver(actor, pageable);
    }

    /**
     * Advances reservation states before the door-service worker builds its next sync batch.
     */
    public void refreshReservationStatuses() {
        reservationRepository.findAll().forEach(this::updateStatusIfNeeded);
    }

    public Optional<RoomReservation> getReservationById(Long id, User actor, boolean canManage) {
        return reservationRepository.findById(id)
                .map(reservation -> {
                    requireReservationAccess(reservation, actor, canManage);
                    updateStatusIfNeeded(reservation);
                    return reservation;
                });
    }

    public List<RoomReservation> getReservationsByRoom(Long roomId, User actor, boolean canManage) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("房间不存在，ID：" + roomId));
        List<RoomReservation> reservations = reservationRepository.findByRoom(room);
        if (!canManage) {
            reservations = reservations.stream()
                    .filter(reservation -> isParticipant(reservation, actor))
                    .collect(Collectors.toList());
        }
        reservations.forEach(this::updateStatusIfNeeded);
        return reservations;
    }

    public List<RoomReservation> getReservationsByUser(Long userId, User actor, boolean canManage) {
        if (!canManage && !actor.getId().equals(userId)) {
            throw new AccessDeniedException("You can only view your own reservations");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在，ID：" + userId));
        // 查询用户作为主预约人或共同预约人的所有预约
        List<RoomReservation> reservations = reservationRepository.findByUserOrCoReserver(user);
        reservations.forEach(this::updateStatusIfNeeded);
        return reservations;
    }

    public List<RoomReservation> getReservationsByDateRange(LocalDateTime startDate, LocalDateTime endDate,
                                                             User actor, boolean canManage) {
        List<RoomReservation> reservations = reservationRepository.findByDateRange(startDate, endDate);
        if (!canManage) {
            reservations = reservations.stream()
                    .filter(reservation -> isParticipant(reservation, actor))
                    .collect(Collectors.toList());
        }
        reservations.forEach(this::updateStatusIfNeeded);
        return reservations;
    }

    public RoomReservation createReservation(RoomReservation reservation, User actor, boolean canManage) {
        // 验证房间是否存在
        if (reservation.getRoom() == null || reservation.getRoom().getId() == null) {
            throw new RuntimeException("Room is required");
        }
        Room room = roomRepository.findByIdForUpdate(reservation.getRoom().getId())
                .orElseThrow(() -> new RuntimeException("房间不存在，ID：" + reservation.getRoom().getId()));
        requireRoomAvailable(room);

        // 验证时间
        if (reservation.getStartTime() == null || reservation.getEndTime() == null
                || !reservation.getStartTime().isBefore(reservation.getEndTime())) {
            throw new RuntimeException("开始时间不能晚于结束时间");
        }

        if (reservation.getStartTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("开始时间不能早于当前时间");
        }

        // 检查时间冲突
        List<RoomReservation> conflicts = reservationRepository.findConflictingReservations(
                room.getId(),
                reservation.getStartTime(),
                reservation.getEndTime()
        );

        if (!conflicts.isEmpty()) {
            throw new RuntimeException("该时间段已被预约，请选择其他时间");
        }

        Long requestedUserId = reservation.getUser() != null ? reservation.getUser().getId() : null;
        Long userId = canManage && requestedUserId != null ? requestedUserId : actor.getId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在，ID：" + userId));
        if (Boolean.FALSE.equals(user.getActive())) {
            throw new RuntimeException("用户已被停用，无法预约");
        }

        reservation.setRoom(room);
        reservation.setUser(user);
        reservation.setStatus("PENDING");

        // 处理共同预约人
        if (reservation.getCoReservers() != null && !reservation.getCoReservers().isEmpty()) {
            Set<User> coReservers = new HashSet<>();
            for (User coReserver : reservation.getCoReservers()) {
                if (coReserver.getId() != null) {
                    User coUser = userRepository.findById(coReserver.getId())
                            .orElseThrow(() -> new RuntimeException("共同预约人不存在，ID：" + coReserver.getId()));
                    if (Boolean.FALSE.equals(coUser.getActive())) {
                        throw new RuntimeException("共同预约人 " + coUser.getFullName() + " 已被停用");
                    }
                    // 不能将预约人添加为共同预约人
                    if (!coUser.getId().equals(user.getId())) {
                        coReservers.add(coUser);
                    }
                }
            }
            reservation.setCoReservers(coReservers);
        }

        return reservationRepository.save(reservation);
    }

    public RoomReservation updateReservation(Long id, RoomReservation reservationDetails) {
        return updateReservation(id, reservationDetails, null);
    }

    public RoomReservation updateReservation(Long id, RoomReservation reservationDetails, User actor) {
        RoomReservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("预约记录不存在，ID：" + id));
        if (actor != null && !canManageRoom(actor, reservation.getRoom())) throw new AccessDeniedException("您没有管理该房间预约的权限");

        if (reservationDetails.getRoom() == null || reservationDetails.getRoom().getId() == null) {
            throw new RuntimeException("Room is required");
        }

        Long previousRoomId = reservation.getRoom().getId();
        if (reservationDetails.getStartTime() == null || reservationDetails.getEndTime() == null
                || !reservationDetails.getStartTime().isBefore(reservationDetails.getEndTime())) {
            throw new RuntimeException("Start time must be before end time");
        }

        // 如果修改了房间或时间，需要重新检查冲突
        boolean needCheckConflict = !reservation.getRoom().getId().equals(reservationDetails.getRoom().getId()) ||
                !reservation.getStartTime().equals(reservationDetails.getStartTime()) ||
                !reservation.getEndTime().equals(reservationDetails.getEndTime());

        if (needCheckConflict) {
            Room room = roomRepository.findByIdForUpdate(reservationDetails.getRoom().getId())
                    .orElseThrow(() -> new RuntimeException("房间不存在，ID：" + reservationDetails.getRoom().getId()));
            requireRoomAvailable(room);

            List<RoomReservation> conflicts = reservationRepository.findConflictingReservations(
                    room.getId(),
                    reservationDetails.getStartTime(),
                    reservationDetails.getEndTime()
            );

            conflicts.removeIf(r -> r.getId().equals(id));

            if (!conflicts.isEmpty()) {
                throw new RuntimeException("该时间段已被预约，请选择其他时间");
            }

            reservation.setRoom(room);
        }

        if (reservationDetails.getStartTime() == null || reservationDetails.getEndTime() == null
                || !reservationDetails.getStartTime().isBefore(reservationDetails.getEndTime())) {
            throw new RuntimeException("Start time must be before end time");
        }

        if (reservationDetails.getUser() == null || reservationDetails.getUser().getId() == null) {
            throw new RuntimeException("预约人信息不能为空");
        }
        User user = userRepository.findById(reservationDetails.getUser().getId())
                .orElseThrow(() -> new RuntimeException("用户不存在，ID：" + reservationDetails.getUser().getId()));
        if (Boolean.FALSE.equals(user.getActive())) {
            throw new RuntimeException("用户已被停用，无法预约");
        }

        reservation.setUser(user);
        reservation.setStartTime(reservationDetails.getStartTime());
        reservation.setEndTime(reservationDetails.getEndTime());
        reservation.setPurpose(reservationDetails.getPurpose());
        reservation.setRemarks(reservationDetails.getRemarks());

        // 处理共同预约人
        if (reservationDetails.getCoReservers() != null) {
            Set<User> coReservers = new HashSet<>();
            for (User coReserver : reservationDetails.getCoReservers()) {
                if (coReserver.getId() != null) {
                    User coUser = userRepository.findById(coReserver.getId())
                            .orElseThrow(() -> new RuntimeException("共同预约人不存在，ID：" + coReserver.getId()));
                    if (Boolean.FALSE.equals(coUser.getActive())) {
                        throw new RuntimeException("共同预约人 " + coUser.getFullName() + " 已被停用");
                    }
                    // 不能将预约人添加为共同预约人
                    if (!coUser.getId().equals(user.getId())) {
                        coReservers.add(coUser);
                    }
                }
            }
            reservation.setCoReservers(coReservers);
        }

        RoomReservation saved = reservationRepository.save(reservation);
        accessControlService.syncAccessControlsForRooms(new HashSet<>(List.of(previousRoomId, reservation.getRoom().getId())));
        return saved;
    }

    public void deleteReservation(Long id) {
        deleteReservation(id, null);
    }

    public void deleteReservation(Long id, User actor) {
        RoomReservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("预约记录不存在，ID：" + id));
        if (actor != null && !canManageRoom(actor, reservation.getRoom())) throw new AccessDeniedException("您没有管理该房间预约的权限");
        Long roomId = reservation.getRoom().getId();
        reservationRepository.deleteById(id);
        accessControlService.syncAccessControlsForRoom(roomId);
    }

    public RoomReservation cancelReservation(Long id, User actor, boolean canManage) {
        RoomReservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("预约记录不存在，ID：" + id));

        requireReservationAccess(reservation, actor, canManage);
        updateStatusIfNeeded(reservation);
        if (Set.of("CANCELLED", "COMPLETED", "EXPIRED", "REJECTED").contains(reservation.getStatus())) {
            throw new RuntimeException("Reservation cannot be cancelled in its current state");
        }
        reservation.setStatus("CANCELLED");
        RoomReservation saved = reservationRepository.save(reservation);
        accessControlService.syncAccessControlsForRoom(reservation.getRoom().getId());
        return saved;
    }

    public RoomReservation confirmReservation(Long id, User actor) {
        RoomReservation reservation = reservationRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new RuntimeException("预约记录不存在，ID：" + id));

        updateStatusIfNeeded(reservation);
        if (!"PENDING".equals(reservation.getStatus())) {
            throw new RuntimeException("Only pending reservations can be confirmed");
        }
        Room room = roomRepository.findByIdForUpdate(reservation.getRoom().getId())
                .orElseThrow(() -> new RuntimeException("Room not found"));
        if (actor != null && !canManageRoom(actor, room)) throw new AccessDeniedException("您没有管理该房间预约的权限");
        requireRoomAvailable(room);
        List<RoomReservation> conflicts = reservationRepository.findConflictingReservations(
                room.getId(), reservation.getStartTime(), reservation.getEndTime());
        conflicts.removeIf(conflict -> conflict.getId().equals(id));
        if (!conflicts.isEmpty()) {
            throw new RuntimeException("The requested time slot is no longer available");
        }
        reservation.setStatus("CONFIRMED");
        reservation.setDecisionReason(null);
        reservation.setDecidedBy(actor == null ? null : actor.getUsername());
        RoomReservation saved = reservationRepository.save(reservation);
        accessControlService.syncAccessControlsForRoom(reservation.getRoom().getId());
        return saved;
    }

    public RoomReservation rejectReservation(Long id, User actor, String reason) {
        RoomReservation reservation = reservationRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new RuntimeException("预约记录不存在，ID：" + id));
        updateStatusIfNeeded(reservation);
        if (!"PENDING".equals(reservation.getStatus())) throw new RuntimeException("只有待确认预约可以驳回");
        if (!canManageRoom(actor, reservation.getRoom())) throw new AccessDeniedException("您没有管理该房间预约的权限");
        if (reason == null || reason.isBlank()) throw new IllegalArgumentException("驳回预约必须填写原因");
        reservation.setStatus("REJECTED");
        reservation.setDecisionReason(reason.trim());
        reservation.setDecidedBy(actor == null ? null : actor.getUsername());
        RoomReservation saved = reservationRepository.save(reservation);
        accessControlService.syncAccessControlsForRoom(reservation.getRoom().getId());
        return saved;
    }

    public RoomReservation leaveReservation(Long id, User actor) {
        RoomReservation reservation = reservationRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new RuntimeException("预约记录不存在，ID：" + id));
        if (reservation.getUser().getId().equals(actor.getId())) {
            throw new AccessDeniedException("主预约人不能退出，请取消整条预约");
        }
        boolean removed = reservation.getCoReservers().removeIf(user -> user.getId().equals(actor.getId()));
        if (!removed) throw new AccessDeniedException("您不是该预约的共同预约人");
        RoomReservation saved = reservationRepository.save(reservation);
        accessControlService.syncAccessControlsForRoom(reservation.getRoom().getId());
        return saved;
    }

    private void updateStatusIfNeeded(RoomReservation reservation) {
        if (reservation == null) {
            return;
        }

        String status = reservation.getStatus();
        if (status == null) {
            status = "PENDING";
        }

        if (Set.of("CANCELLED", "COMPLETED", "EXPIRED", "REJECTED").contains(status)) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        String newStatus = status;

        if ("PENDING".equals(status) && !now.isBefore(reservation.getStartTime())) {
            newStatus = "EXPIRED";
        } else if (!now.isBefore(reservation.getEndTime())) {
            newStatus = "COMPLETED";
        } else if (!now.isBefore(reservation.getStartTime())
                && now.isBefore(reservation.getEndTime())
                && ("CONFIRMED".equals(status) || "IN_USE".equals(status))) {
            newStatus = "IN_USE";
        }

        if (!newStatus.equals(status)) {
            reservation.setStatus(newStatus);
            reservationRepository.save(reservation);
            accessControlService.syncAccessControlsForRoom(reservation.getRoom().getId());
        }
    }

    private void requireReservationAccess(RoomReservation reservation, User actor, boolean canManage) {
        if (!canManage && !isParticipant(reservation, actor)) {
            throw new AccessDeniedException("You do not have access to this reservation");
        }
    }

    private boolean isParticipant(RoomReservation reservation, User actor) {
        return reservation.getUser().getId().equals(actor.getId())
                || reservation.getCoReservers().stream().anyMatch(user -> user.getId().equals(actor.getId()));
    }

    private void requireRoomAvailable(Room room) {
        if (!"AVAILABLE".equals(room.getStatus())) {
            throw new IllegalStateException("房间当前处于" + ("MAINTENANCE".equals(room.getStatus()) ? "维护中" : "停用") + "，不能新增或确认预约");
        }
    }

    private boolean canManageRoom(User actor, Room room) {
        return currentUserService == null || currentUserService.canManageRoom(actor, room);
    }

}
