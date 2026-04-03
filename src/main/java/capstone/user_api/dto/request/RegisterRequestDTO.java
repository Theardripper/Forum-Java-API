package capstone.user_api.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO for user registration requests.
 * <p>
 * Carries the data needed to create a new user account
 * via {@code POST /auth/register}.
 * </p>
 *
 * <p>After registration, the following defaults are applied by the service layer:</p>
 * <ul>
 *   <li>{@code id}: generated as a UUID</li>
 *   <li>{@code role}: set to {@code USER}</li>
 *   <li>{@code active}: set to {@code true}</li>
 *   <li>{@code password}: encoded with BCrypt before persisting</li>
 * </ul>
 */
@Data
public class RegisterRequestDTO {

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 40 characters")
    private String username;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String login;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must have at least 6 characters")
    private String password;
}