package capstone.user_api.services;

import capstone.user_api.dto.request.RegisterRequestDTO;
import capstone.user_api.dto.request.UpdateUserRequestDTO;
import capstone.user_api.entity.User;
import capstone.user_api.entity.UserRole;
import capstone.user_api.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @InjectMocks private UserService userService;

    private User mockUser() {
        return User.builder()
                .id("1")
                .name("Teste")
                .login("teste@email.com")
                .active(true)
                .role(UserRole.USER)
                .build();
    }

    @Test
    @DisplayName("Must register a user successfully when login is unique")
    void mustRegisterUserSuccessfully() {
        RegisterRequestDTO request = new RegisterRequestDTO();
        request.setUsername("Luiz Eduardo");
        request.setLogin("luiz@email.com");
        request.setPassword("password123");

        when(userRepository.existsByLogin(request.getLogin())).thenReturn(false);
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

        assertThat(result.getLogin()).isEqualTo(request.getLogin());
        assertThat(result.getName()).isEqualTo(request.getUsername());
        assertThat(result.getId()).isEqualTo("1");
        assertThat(result.getRole()).isEqualTo(UserRole.USER);

        verify(userRepository, times(1)).save(any(User.class));
        verify(passwordEncoder, times(1)).encode(request.getPassword());
    }

    @Test
    @DisplayName("Should throw exception when login already exists")
    void mustThrowWhenLoginExists() {
        RegisterRequestDTO request = new RegisterRequestDTO();
        request.setLogin("teste@email.com");

        when(userRepository.existsByLogin(request.getLogin())).thenReturn(true);

        assertThatThrownBy(() -> userService.create(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Email already exists");

        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should return all users paginated")
    void mustReturnAllUsers() {
        when(userRepository.findAll(any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(mockUser())));

        Page<User> result = userService.findAll(PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("Should return user by id")
    void mustFindById() {
        when(userRepository.findById("1")).thenReturn(Optional.of(mockUser()));

        Optional<User> result = userService.findById("1");

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo("1");
    }

    @Test
    @DisplayName("Should return empty when user not found by id")
    void mustReturnEmptyWhenNotFoundById() {
        when(userRepository.findById("999")).thenReturn(Optional.empty());

        Optional<User> result = userService.findById("999");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should return user by login")
    void mustFindByLogin() {
        when(userRepository.findByLogin("teste@email.com")).thenReturn(Optional.of(mockUser()));

        Optional<User> result = userService.findByLogin("teste@email.com");

        assertThat(result).isPresent();
        assertThat(result.get().getLogin()).isEqualTo("teste@email.com");
    }

    @Test
    @DisplayName("Should update user successfully")
    void mustUpdateUserById() {
        UpdateUserRequestDTO data = new UpdateUserRequestDTO();
        data.setUsername("novousername");
        data.setLogin("novo@email.com");

        when(userRepository.findById("1")).thenReturn(Optional.of(mockUser()));
        when(userRepository.existsByLogin("novo@email.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        User result = userService.update("1", data);

        assertThat(result.getName()).isEqualTo("novousername");
        assertThat(result.getLogin()).isEqualTo("novo@email.com");
    }

    @Test
    @DisplayName("Should update only name when login is null")
    void mustUpdateOnlyName() {
        UpdateUserRequestDTO data = new UpdateUserRequestDTO();
        data.setUsername("novonome");

        when(userRepository.findById("1")).thenReturn(Optional.of(mockUser()));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        User result = userService.update("1", data);

        assertThat(result.getName()).isEqualTo("novonome");
    }

    @Test
    @DisplayName("Should throw when user not found on update")
    void mustThrowWhenUserNotFoundOnUpdate() {
        when(userRepository.findById("999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.update("999", new UpdateUserRequestDTO()))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    @DisplayName("Should throw when login already in use on update")
    void mustThrowWhenLoginAlreadyInUseOnUpdate() {
        UpdateUserRequestDTO data = new UpdateUserRequestDTO();
        data.setLogin("jausado@email.com");

        when(userRepository.findById("1")).thenReturn(Optional.of(mockUser()));
        when(userRepository.existsByLogin("jausado@email.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.update("1", data))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Login already in use");
    }

    @Test
    @DisplayName("Should update logged user directly")
    void mustUpdateLoggedUser() {
        User user = mockUser();
        when(userRepository.save(user)).thenReturn(user);

        User result = userService.update(user);

        assertThat(result).isEqualTo(user);
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("Should delete user successfully")
    void mustDeleteUser() {
        when(userRepository.existsById("1")).thenReturn(true);
        doNothing().when(userRepository).deleteById("1");

        userService.delete("1");

        verify(userRepository).deleteById("1");
    }

    @Test
    @DisplayName("Should throw when user not found on delete")
    void mustThrowWhenUserNotFoundOnDelete() {
        when(userRepository.existsById("999")).thenReturn(false);

        assertThatThrownBy(() -> userService.delete("999"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    @DisplayName("Should keep same login when login is the same as current")
    void mustAllowSameLoginOnUpdate() {
        UpdateUserRequestDTO data = new UpdateUserRequestDTO();
        data.setLogin("teste@email.com");

        User user = mockUser();

        when(userRepository.findById("1")).thenReturn(Optional.of(user));
        when(userRepository.existsByLogin("teste@email.com")).thenReturn(true);
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        User result = userService.update("1", data);

        assertThat(result.getLogin()).isEqualTo("teste@email.com");
    }
}