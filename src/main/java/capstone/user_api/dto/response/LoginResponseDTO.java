package capstone.user_api.dto.response;

import lombok.Builder;
import lombok.Data;

/**
 * DTO representing the authentication response returned after a successful login.
 *
 * <p>
 * Encapsulates the generated JWT token in a safe and structured JSON response,
 * following the API response standard.
 * </p>
 *
 * <p>Used as the response body for:</p>
 * <ul>
 *   <li>{@code POST /auth/login}</li>
 * </ul>
 *
 */
@Data
@Builder
public class LoginResponseDTO {
    private String token;

    public static LoginResponseDTO from(String token) {
        return LoginResponseDTO.builder()
                .token(token)
                .build();
    }
}