package capstone.user_api.services;

import capstone.user_api.dto.UserRequestDTO;
import capstone.user_api.dto.UserResponseDTO;
import capstone.user_api.entity.User;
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
    @DisplayName("Must register a user successfully when the login is unique")
    void MustRegisterUserSuccessfully() {

        UserRequestDTO request = new UserRequestDTO("Luiz Eduardo", "luiz_dev", "password123");
        User userSalvo = User.builder()
                .id(1L)
                .name(request.getName())
                .login(request.getLogin())
                .password("encrypted-password")
                .build();

        when(userRepository.existsByLogin(request.getLogin())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(userSalvo);


        User result = userService.save(request);

        assertThat(result).isNotNull();
        assertThat(result.getLogin()).isEqualTo(request.getLogin());
        assertThat(result.getId()).isEqualTo(1L);

        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when login already exists\n")
    void MustThrowExceptionWhenLoginExists() {
        UserRequestDTO request = new UserRequestDTO("Eduardo Silva", "edu_dev", "123");

        when(userRepository.existsByLogin(request.getLogin())).thenReturn(true);

        assertThatThrownBy(() -> userService.save(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Conflict: Login already exists");

        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any(User.class));
    }
}