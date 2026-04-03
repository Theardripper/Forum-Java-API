package capstone.user_api.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * DTO for user login requests.
 * <p>
 *     Carries the credentials needed to authenticate a user
 *     via {@code POST /auth/login}
 * </p>
 */
@Data
public class LoginRequestDTO {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String login;

    @NotBlank(message = "Password is required")
    private String password;
}