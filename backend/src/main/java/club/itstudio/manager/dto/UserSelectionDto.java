package club.itstudio.manager.dto;

import club.itstudio.manager.entity.User;

public record UserSelectionDto(Long id, String username, String fullName) {
    public static UserSelectionDto from(User user) {
        return new UserSelectionDto(user.getId(), user.getUsername(), user.getFullName());
    }
}
