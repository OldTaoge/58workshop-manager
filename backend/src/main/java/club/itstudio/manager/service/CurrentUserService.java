package club.itstudio.manager.service;

import club.itstudio.manager.entity.User;
import club.itstudio.manager.entity.UserRole;
import club.itstudio.manager.entity.Room;
import club.itstudio.manager.entity.Equipment;
import club.itstudio.manager.repository.UserRepository;
import club.itstudio.manager.security.AccountIdentity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User requireCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentication is required");
        }

        User snapshot = AccountIdentity.snapshot(authentication);
        User user = (snapshot == null ? userRepository.findByUsername(authentication.getName())
                : userRepository.findById(snapshot.getId()))
                .orElseThrow(() -> new AccessDeniedException("Current user was not found"));
        if (!Boolean.TRUE.equals(user.getActive())) throw new AccessDeniedException("账号已停用");
        return user;
    }

    public boolean canManageReservations(User user) {
        return user.getRole() == UserRole.SYSTEM_ADMIN
                || user.getRole() == UserRole.RESERVATION_MANAGER;
    }

    public boolean canManageRoom(User user, Room room) {
        if (user == null || room == null) return false;
        if (user.getRole() == UserRole.SYSTEM_ADMIN) return true;
        return user.getRole() == UserRole.RESERVATION_MANAGER && userRepository.hasManagedRoom(user.getId(), room.getId());
    }

    public boolean canManageEquipment(User user, Equipment equipment) {
        if (user == null || equipment == null) return false;
        if (user.getRole() == UserRole.SYSTEM_ADMIN) return true;
        return user.getRole() == UserRole.RESERVATION_MANAGER && userRepository.hasManagedEquipment(user.getId(), equipment.getId());
    }
}
