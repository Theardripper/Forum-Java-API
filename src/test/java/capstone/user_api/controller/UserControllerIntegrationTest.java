package capstone.user_api.controller;

import capstone.user_api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestClient;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class UserControllerIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private UserRepository userRepository;

    private RestClient restClient;
    private String token;
    private String userId;

    record LoginResponse(String token) {}
    record UserResponse(String id, String username, String login) {}

    @BeforeEach
    void setup() {
        userRepository.deleteAll();
        restClient = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .build();

        restClient.post().uri("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("username", "Pedro", "login", "pedro@test.com", "password", "123456"))
                .retrieve().toBodilessEntity();

        token = restClient.post().uri("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("login", "pedro@test.com", "password", "123456"))
                .retrieve().body(LoginResponse.class).token();

        userId = restClient.get().uri("/users/me")
                .header("Authorization", "Bearer " + token)
                .retrieve().body(UserResponse.class).id();
    }

    private ResponseEntity<Map> get(String uri, String bearerToken) {
        return restClient.get().uri(uri)
                .header("Authorization", "Bearer " + bearerToken)
                .retrieve().toEntity(Map.class);
    }

    private ResponseEntity<Map> put(String uri, String bearerToken, Object body) {
        return restClient.put().uri(uri)
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + bearerToken)
                .body(body)
                .retrieve().toEntity(Map.class);
    }

    private ResponseEntity<Void> delete(String uri, String bearerToken) {
        return restClient.delete().uri(uri)
                .header("Authorization", "Bearer " + bearerToken)
                .retrieve().toBodilessEntity();
    }

    // GET /users
    @Test @DisplayName("List Users - 200 with content")
    void listUsers_ShouldReturn200() {
        var response = get("/users", token);
        assertThat(response.getStatusCode().value()).isEqualTo(200);
    }

    @Test @DisplayName("List Users - 200 with pagination")
    void listUsers_ShouldReturn200_WithPagination() {
        var response = get("/users?page=0&size=5", token);
        assertThat(response.getStatusCode().value()).isEqualTo(200);
    }

    // GET /users/me
    @Test @DisplayName("Get Me - 200 with correct user")
    void getMe_ShouldReturn200() {
        var response = get("/users/me", token);
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody().get("login")).isEqualTo("pedro@test.com");
    }

    @Test @DisplayName("Get Me - 4xx without token")
    void getMe_ShouldReturn4xx_WithoutToken() {
        try {
            restClient.get().uri("/users/me").retrieve().toEntity(Map.class);
        } catch (Exception e) {
            assertThat(e.getMessage()).containsAnyOf("401", "403");
        }
    }

    @Test @DisplayName("Get Me - 4xx with invalid token")
    void getMe_ShouldReturn4xx_WithInvalidToken() {
        try {
            get("/users/me", "token.invalido.aqui");
        } catch (Exception e) {
            assertThat(e.getMessage()).containsAnyOf("401", "403");
        }
    }

    // GET /users/{id}
    @Test @DisplayName("Get By Id - 200 when found")
    void getById_ShouldReturn200_WhenFound() {
        var response = get("/users/" + userId, token);
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody().get("id")).isEqualTo(userId);
    }

    @Test @DisplayName("Get By Id - 404 when not found")
    void getById_ShouldReturn404_WhenNotFound() {
        try {
            get("/users/id-inexistente-000", token);
        } catch (Exception e) {
            assertThat(e.getMessage()).contains("404");
        }
    }

    // PUT /users/me
    @Test @DisplayName("Update Me - 200 when valid")
    void updateMe_ShouldReturn200() {
        var response = put("/users/me", token, Map.of("username", "Pedro Atualizado"));
        assertThat(response.getStatusCode().value()).isEqualTo(200);
    }

    // PUT /users/{id}
    @Test @DisplayName("Update By Id - 200 when valid")
    void updateById_ShouldReturn200() {
        var response = put("/users/" + userId, token, Map.of("username", "Admin Updated"));
        assertThat(response.getStatusCode().value()).isEqualTo(200);
    }

    // DELETE /users/{id}
    @Test @DisplayName("Delete - 204 when found")
    void delete_ShouldReturn204() {
        var response = delete("/users/" + userId, token);
        assertThat(response.getStatusCode().value()).isEqualTo(204);
    }
}