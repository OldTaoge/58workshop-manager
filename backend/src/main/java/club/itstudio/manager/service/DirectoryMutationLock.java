package club.itstudio.manager.service;

import club.itstudio.manager.entity.User;
import club.itstudio.manager.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.List;

/** Serialize directory writes on the enabled administrators, with a stable lock order. */
@Service
public class DirectoryMutationLock {
    private final UserRepository users;
    public DirectoryMutationLock(UserRepository users) { this.users = users; }
    public List<User> lock() { return users.findEnabledAdministratorsForUpdate(); }
}
