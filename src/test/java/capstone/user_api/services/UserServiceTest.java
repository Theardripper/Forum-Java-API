package capstone.user_api.services;

import capstone.user_api.dto.request.RegisterRequestDTO;
import capstone.user_api.entity.User;
import capstone.user_api.entity.UserRole;
import capstone.user_api.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    @DisplayName("Must register a user successfully when login is unique")
    void mustRegisterUserSuccessfully() {
        RegisterRequestDTO request = new RegisterRequestDTO();
        request.setUsername("Luiz Eduardo");
        request.setEmail("luiz@email.com");
        request.setPassword("password123");


        when(userRepository.existsByLogin(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("encrypted-password");

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId("1");
            if (u.getRole() == null) {
                u.setRole(UserRole.USER);
            }

            return u;
        });

        User result = userService.create(request);

        assertThat(result).isNotNull();

        assertThat(result.getLogin()).isEqualTo(request.getEmail());
        assertThat(result.getName()).isEqualTo(request.getUsername());
        assertThat(result.getId()).isEqualTo("1");
        assertThat(result.getRole()).isEqualTo(UserRole.USER);

        verify(userRepository, times(1)).save(any(User.class));
        verify(passwordEncoder, times(1)).encode(request.getPassword());
    }

    @Test
    @DisplayName("Should throw exception when login already exists")
    void mustThrowExceptionWhenEmailExists() {
        RegisterRequestDTO request = new RegisterRequestDTO();
        request.setUsername("Eduardo Silva");
        request.setEmail("edu@email.com");
        request.setPassword("123");

        when(userRepository.existsByLogin(request.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> userService.create(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Email already exists");

        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).save(any(User.class));
    }
}