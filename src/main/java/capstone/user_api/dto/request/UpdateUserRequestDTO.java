package capstone.user_api.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateUserRequestDTO {

    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 chracters")
    private String username;

    @Email(message = "Invalid email format")
    private String email;
}
