package club.itstudio.manager.service;

import club.itstudio.manager.entity.Room;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.entity.UserRole;
import club.itstudio.manager.repository.UserRepository;
import club.itstudio.manager.repository.RoomRepository;
import club.itstudio.manager.repository.WorkstationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class RoomService {

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private WorkstationRepository workstationRepository;

    @Autowired
    private CurrentUserService currentUserService;
    @Autowired private UserRepository userRepository;

    public List<Room> getAllRooms() {
        return roomRepository.findAllWithManagers();
    }

    public Optional<Room> getRoomById(Long id) {
        return roomRepository.findById(id);
    }

    public Optional<Room> getRoomByRoomNumber(String roomNumber) {
        return roomRepository.findByRoomNumber(roomNumber);
    }

    public List<Room> getRoomsByStatus(String status) {
        return roomRepository.findByStatus(status);
    }

    public List<Room> searchRoomsByName(String keyword) {
        return roomRepository.findByRoomNameContaining(keyword);
    }

    public Room createRoom(Room room, User actor) {
        if (roomRepository.findByRoomNumber(room.getRoomNumber()).isPresent()) {
            throw new RuntimeException("房间编号已存在：" + room.getRoomNumber());
        }
        Room saved = roomRepository.save(room);
        if (actor != null && actor.getRole() == UserRole.RESERVATION_MANAGER) {
            User manager = userRepository.findById(actor.getId()).orElseThrow(() -> new RuntimeException("用户不存在"));
            if (manager.getManagedRooms() == null) manager.setManagedRooms(new java.util.HashSet<>());
            manager.getManagedRooms().add(saved);
            userRepository.save(manager);
        }
        return saved;
    }

    public Room updateRoom(Long id, Room roomDetails, User actor) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("房间不存在，ID：" + id));

        if (!currentUserService.canManageRoom(actor, room)) throw new org.springframework.security.access.AccessDeniedException("您没有管理该房间的权限");
        if (!room.getRoomNumber().equals(roomDetails.getRoomNumber())) {
            Optional<Room> existing = roomRepository.findByRoomNumber(roomDetails.getRoomNumber());
            if (existing.isPresent() && !existing.get().getId().equals(id)) {
                throw new RuntimeException("房间编号已存在：" + roomDetails.getRoomNumber());
            }
        }

        room.setRoomNumber(roomDetails.getRoomNumber());
        room.setRoomName(roomDetails.getRoomName());
        room.setDescription(roomDetails.getDescription());
        room.setCapacity(roomDetails.getCapacity());
        room.setLocation(roomDetails.getLocation());
        room.setStatus(roomDetails.getStatus());

        return roomRepository.save(room);
    }

    public void deleteRoom(Long id, User actor) {
        Room room = roomRepository.findById(id).orElseThrow(() -> new RuntimeException("房间不存在，ID：" + id));
        if (!currentUserService.canManageRoom(actor, room)) throw new org.springframework.security.access.AccessDeniedException("您没有管理该房间的权限");
        if (workstationRepository.existsByRoomId(id)) {
            throw new RuntimeException("该房间下仍有关联工位，请先迁移或删除工位");
        }
        roomRepository.deleteById(id);
    }
}
