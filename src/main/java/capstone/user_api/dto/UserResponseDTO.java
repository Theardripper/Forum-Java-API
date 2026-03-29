package capstone.user_api.dto;

import capstone.user_api.entity.User;

public record UserResponseDTO(
        Long id,
        String login,
        String name
) {
    public UserResponseDTO(User user) {
        this(
                user.getId(),
                user.getLogin(),
                user.getName()
        );
    }
}