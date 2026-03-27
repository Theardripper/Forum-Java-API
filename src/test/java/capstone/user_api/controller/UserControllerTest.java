package capstone.user_api.controller;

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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private User mockUser() {
        return User.builder()
                .id(1L)
                .name("Test User")
                .email("test@email.com")
                .role(UserRole.USER)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Should return 200 and list of users paginated")
    void listUsers() {
        User user = mockUser();

        when(userService.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(user)));

        ResponseEntity<Page<UserResponseDTO>> response =
                userController.list(PageRequest.of(0, 10));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getContent()).isNotEmpty();
        assertThat(response.getBody().getContent().get(0).getUsername()).isEqualTo("Test User");
    }

    @Test
    @DisplayName("Should return 200 when user exists")
    void findUserByIdSuccess() {
        User user = mockUser();

        when(userService.findById(1L)).thenReturn(Optional.of(user));

        ResponseEntity<UserResponseDTO> response = userController.findById(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getUsername()).isEqualTo("Test User");
    }

    @Test
    @DisplayName("Should return 404 when user does not exist")
    void findUserByIdNotFound() {
        when(userService.findById(1L)).thenReturn(Optional.empty());

        ResponseEntity<UserResponseDTO> response =
                userController.findById(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
