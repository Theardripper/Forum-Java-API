package capstone.user_api.dto.response;

import capstone.user_api.entity.User;
import lombok.Builder;
import lombok.Data;

/**
 * DTO representing the user data returned in API responses.
 * <p>
 * Acts as a filter between the {@link User} entity and the API consumer,
 * exposing only safe, non-sensitive fields. Sensitive data such as
 * {@code password}, {@code active}, and {@code role} are intentionally omitted.
 * </p>
 *
 * <p>Used as the response body for:</p>
 * <ul>
 *   <li>{@code POST /auth/register}</li>
 *   <li>{@code GET /users}</li>
 *   <li>{@code GET /users/me}</li>
 *   <li>{@code GET /users/{id}}</li>
 *   <li>{@code PUT /users/me}</li>
 *   <li>{@code PUT /users/{id}}</li>
 * </ul>
 */
@Data
@Builder
public class UserResponseDTO {
    private String id;
    private String username;
    private String login;

    public static UserResponseDTO from(User user){
        return UserResponseDTO.builder()
                .id(user.getId())
                .username(user.getName())
                .login(user.getLogin())
                .build();
    }
}