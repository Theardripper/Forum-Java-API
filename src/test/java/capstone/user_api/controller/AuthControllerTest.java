package capstone.user_api.controller;

import capstone.user_api.dto.request.LoginRequestDTO;
import capstone.user_api.dto.request.RegisterRequestDTO;
import capstone.user_api.dto.response.LoginResponseDTO;
import capstone.user_api.dto.response.UserResponseDTO;
import capstone.user_api.entity.User;
import capstone.user_api.entity.UserRole;
import capstone.user_api.infra.security.TokenService;
import capstone.user_api.services.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock private UserService userService;
    @Mock private TokenService tokenService;
    @Mock private PasswordEncoder passwordEncoder;
    @InjectMocks private AuthController authController;

    private User mockUser() {
        return User.builder()
                .id("1")
                .name("Teste")
                .login("teste@email.com")
                .password("senhaencriptografada")
                .active(true)
                .role(UserRole.USER)
                .build();
    }

    private LoginRequestDTO mockLoginRequest(String login, String password) {
        LoginRequestDTO dto = new LoginRequestDTO();
        dto.setLogin(login);
        dto.setPassword(password);
        return dto;
    }

    @Test
    @DisplayName("Should return 200 and token when login is valid")
    void mustReturnTokenOnValidLogin() {
        when(userService.findByLogin("teste@email.com")).thenReturn(Optional.of(mockUser()));
        when(passwordEncoder.matches("senha123", "senhaencriptografada")).thenReturn(true);
        when(tokenService.generateToken(any(User.class))).thenReturn("token");

        ResponseEntity<?> response = authController.login(mockLoginRequest("teste@email.com", "senha123"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isInstanceOf(LoginResponseDTO.class);
        assertThat(((LoginResponseDTO) response.getBody()).getToken()).isEqualTo("token");
    }

    @Test
    @DisplayName("Should return 401 when user not found")
    void mustReturn401WhenUserNotFound() {
        when(userService.findByLogin("notfound@email.com")).thenReturn(Optional.empty());

        ResponseEntity<?> response = authController.login(mockLoginRequest("notfound@email.com", "senha123"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("Should return 401 when password is wrong")
    void mustReturn401WhenPasswordIsWrong() {
        when(userService.findByLogin("teste@email.com")).thenReturn(Optional.of(mockUser()));
        when(passwordEncoder.matches("senhaerrada", "senhaencriptografada")).thenReturn(false);

        ResponseEntity<?> response = authController.login(mockLoginRequest("teste@email.com", "senhaerrada"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("Should return 201 when registering new user")
    void mustReturn201OnRegister() {
        RegisterRequestDTO dto = new RegisterRequestDTO();
        dto.setUsername("Test");
        dto.setLogin("teste@email.com");
        dto.setPassword("senha123");

        when(userService.create(any(RegisterRequestDTO.class))).thenReturn(mockUser());

        ResponseEntity<UserResponseDTO> response = authController.register(dto);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getLogin()).isEqualTo("teste@email.com");
    }
}