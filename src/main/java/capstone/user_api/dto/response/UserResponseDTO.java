package capstone.user_api.dto.response;

import capstone.user_api.entity.User;
import lombok.Builder;
import lombok.Data;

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