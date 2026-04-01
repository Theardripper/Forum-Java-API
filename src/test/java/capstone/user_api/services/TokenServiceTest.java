package capstone.user_api.services;

import capstone.user_api.entity.User;
import capstone.user_api.entity.UserRole;
import capstone.user_api.infra.security.TokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class TokenServiceTest {

    private TokenService tokenService;

    @BeforeEach
    void setup() {
        tokenService = new TokenService();
        ReflectionTestUtils.setField(tokenService, "secret", "8f3k9sdf8s7df98s7df9s8df7s9df8s7df98sdf");
    }

    private User mockUser() {
        return User.builder()
                .id("1")
                .name("Test")
                .login("teste@email.com")
                .active(true)
                .role(UserRole.USER)
                .build();
    }

    @Test
    @DisplayName("Should generate a valid token")
    void mustGenerateToken() {
        String token = tokenService.generateToken(mockUser());
        assertThat(token).isNotNull().isNotEmpty();
    }

    @Test
    @DisplayName("Should return login from valid token")
    void mustValidateToken() {
        String token = tokenService.generateToken(mockUser());
        String login = tokenService.validateToken(token);
        assertThat(login).isEqualTo("teste@email.com");
    }

    @Test
    @DisplayName("Should return null for invalid token")
    void mustReturnNullForInvalidToken() {
        String result = tokenService.validateToken("token.invalido.aqui");
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("Should return null for empty token")
    void mustReturnNullForEmptyToken() {
        String result = tokenService.validateToken("");
        assertThat(result).isNull();
    }
}
