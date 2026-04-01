package capstone.user_api.controller;

import capstone.user_api.dto.request.UpdateUserRequestDTO;
import capstone.user_api.dto.response.UserResponseDTO;
import capstone.user_api.entity.User;
import capstone.user_api.entity.UserRole;
import capstone.user_api.services.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock private UserService userService;
    @InjectMocks private UserController userController;

    private User mockUser() {
        return User.builder()
                .id("1")
                .name("teste")
                .login("teste@email.com")
                .active(true)
                .role(UserRole.USER).build();
    }

    private Authentication mockAuth() {
        return new UsernamePasswordAuthenticationToken(mockUser(), null, List.of());
    }

    @Test
    @DisplayName("Should return 200 and list of users")
    void listUsers() {
        when(userService.findAll(any())).thenReturn(new PageImpl<>(List.of(mockUser())));

        ResponseEntity<?> response = userController.list(PageRequest.of(0, 10));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    @DisplayName("Should return 200 when user found by id")
    void findByIdSuccess() {
        when(userService.findById("1")).thenReturn(Optional.of(mockUser()));

        ResponseEntity<UserResponseDTO> response = userController.findById("1");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getUsername()).isEqualTo("teste");
    }

    @Test
    @DisplayName("Should return 404 when user not found by id")
    void findByIdNotFound() {
        when(userService.findById("999")).thenReturn(Optional.empty());

        ResponseEntity<UserResponseDTO> response = userController.findById("999");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("Should return 200 for current authenticated user")
    void getMe() {
        ResponseEntity<UserResponseDTO> response = userController.me(mockAuth());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getLogin()).isEqualTo("teste@email.com");
    }

    @Test
    @DisplayName("Should return 200 when updating current user")
    void updateMe() {
        UpdateUserRequestDTO data = new UpdateUserRequestDTO();
        data.setUsername("atualizado");

        when(userService.update(any(User.class))).thenReturn(mockUser());

        ResponseEntity<UserResponseDTO> response = userController.updateMe(data, mockAuth());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    @DisplayName("Should return 200 when updating user by id")
    void updateById() {
        UpdateUserRequestDTO data = new UpdateUserRequestDTO();
        data.setUsername("atualizado");

        when(userService.update(eq("1"), any(UpdateUserRequestDTO.class))).thenReturn(mockUser());

        ResponseEntity<UserResponseDTO> response = userController.update("1", data);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    @DisplayName("Should return 204 when deleting user")
    void deleteUser() {
        doNothing().when(userService).delete("1");

        ResponseEntity<?> response = userController.delete("1");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(userService).delete("1");
    }


}