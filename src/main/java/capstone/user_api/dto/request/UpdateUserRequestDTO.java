package capstone.user_api.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO for user update requests.
 * <p>
 * Used in {@code PUT /users/me} and {@code PUT /users/{id}}.
 * All fields are optional: only non-null fields will be applied to the user.
 * </p>
 *
 * <p>Example: sending only {@code username} will update the name
 * without touching the login, and vice versa.</p>
 */
@Data
public class UpdateUserRequestDTO {

    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 chracters")
    private String username;

    @Email(message = "Invalid email format")
    private String login;
}
