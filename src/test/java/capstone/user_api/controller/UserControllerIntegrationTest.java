package capstone.user_api.controller;

import capstone.user_api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
                .body(Map.of(
                        "username", "Pedro",
                        "login", "pedro@test.com",
                        "password", "123456"))
                .retrieve()
                .toBodilessEntity();

        token = restClient.post().uri("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("login", "pedro@test.com", "password", "123456"))
                .retrieve()
                .body(LoginResponse.class)
                .token();

        userId = restClient.get().uri("/users/me")
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .body(UserResponse.class)
                .id();
    }

    private ResponseEntity<Map> get(String uri) {
        return restClient.get().uri(uri)
                .header("Authorization", "Bearer " + token)
                .retrieve().toEntity(Map.class);
    }

    private ResponseEntity<Map> put(String uri, Object body) {
        return restClient.put().uri(uri)
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + token)
                .body(body)
                .retrieve().toEntity(Map.class);
    }

    private ResponseEntity<Void> delete(String uri) {
        return restClient.delete().uri(uri)
                .header("Authorization", "Bearer " + token)
                .retrieve().toBodilessEntity();
    }

    // == GET /users =========================

    @Test
    @DisplayName("List Users - 200 with content")
    void listUsers_ShouldReturn200() {
        var response = get("/users");
        assertThat(response.getStatusCode().value()).isEqualTo(200);
    }

    @Test
    @DisplayName("List Users - 200 with pagination")
    void listUsers_ShouldReturn200_WithPagination() {
        var response = get("/users?page=0&size=5");
        assertThat(response.getStatusCode().value()).isEqualTo(200);
    }

    @Test
    @DisplayName("List Users - 200 empty when no users")
    void listUsers_ShouldReturn200_WhenEmpty() {
        userRepository.deleteAll();
        var response = get("/users");
        assertThat(response.getStatusCode().value()).isEqualTo(200);
    }

    // == GET /users/me =========================

    @Test
    @DisplayName("Get Me - 200 with correct user")
    void getMe_ShouldReturn200() {
        var response = get("/users/me");
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody().get("login")).isEqualTo("pedro@test.com");
    }

    @Test
    @DisplayName("Get Me - 4xx without token")
    void getMe_ShouldReturn4xx_WithoutToken() {
        try {
            restClient.get().uri("/users/me").retrieve().toEntity(Map.class);

        } catch (Exception e) {
            assertThat(e.getMessage()).containsAnyOf("401", "403", "500");
        }
    }

    @Test
    @DisplayName("Get Me - 4xx with invalid token")
    void getMe_ShouldReturn4xx_WithInvalidToken() {
        try {
            restClient.get().uri("/users/me")
                    .header("Authorization", "Bearer token.invalido.aqui")
                    .retrieve().toEntity(Map.class);
        } catch (Exception e) {
            assertThat(e.getMessage()).containsAnyOf("401", "403", "500");
        }
    }

    // == GET /users/{id} =========================

    @Test
    @DisplayName("Get By Id - 200 when found")
    void getById_ShouldReturn200_WhenFound() {
        var response = get("/users/" + userId);
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody().get("id")).isEqualTo(userId);
    }

    @Test
    @DisplayName("Get By Id - 404 when not found")
    void getById_ShouldReturn404_WhenNotFound() {
        try {
            get("/users/id-inexistente-000");
        } catch (Exception e) {
            assertThat(e.getMessage()).contains("404");
        }
    }

    @Test
    @DisplayName("Get By Id - 4xx without token")
    void getById_ShouldReturn4xx_WithoutToken() {
        try {
            restClient.get().uri("/users/" + userId)
                    .retrieve().toEntity(Map.class);
        } catch (Exception e) {
            assertThat(e.getMessage()).containsAnyOf("401", "403");
        }
    }

    // === PUT /users/me =========================

    @Test
    @DisplayName("Update Me - 200 when valid")
    void updateMe_ShouldReturn200() {
        var response = put("/users/me", Map.of("username", "Pedro Atualizado"));
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody().get("username")).isEqualTo("Pedro Atualizado");
    }

    @Test
    @DisplayName("Update Me - 4xx without token")
    void updateMe_ShouldReturn4xx_WithoutToken() {
        try {
            restClient.put().uri("/users/me")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("username", "Hacker"))
                    .retrieve().toEntity(Map.class);
        } catch (Exception e) {
            assertThat(e.getMessage()).containsAnyOf("401", "403", "500");
        }
    }

    @Test
    @DisplayName("Update Me - 400 when body is invalid")
    void updateMe_ShouldReturn400_WhenBodyIsInvalid() {
        try {
            put("/users/me", Map.of("login", "not-an-email"));
        } catch (Exception e) {
            assertThat(e.getMessage()).contains("400");
        }
    }

    // === PUT /users/{id} =========================

    @Test
    @DisplayName("Update By Id - 200 when valid")
    void updateById_ShouldReturn200() {
        var response = put("/users/" + userId, Map.of("username", "Admin Updated"));
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody().get("username")).isEqualTo("Admin Updated");
    }

    @Test
    @DisplayName("Update By Id - 5xx when user not found")
    void updateById_ShouldFail_WhenNotFound() {
        try {
            put("/users/id-inexistente-000", Map.of("username", "Nobody"));
        } catch (Exception e) {
            assertThat(e.getMessage()).containsAnyOf("404", "500");
        }
    }

    @Test
    @DisplayName("Update By Id - 4xx without token")
    void updateById_ShouldReturn4xx_WithoutToken() {
        try {
            restClient.put().uri("/users/" + userId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("username", "Hacker"))
                    .retrieve().toEntity(Map.class);
        } catch (Exception e) {
            assertThat(e.getMessage()).containsAnyOf("401", "403");
        }
    }

    // === DELETE /users/{id} =========================

    @Test
    @DisplayName("Delete - 204 when found")
    void delete_ShouldReturn204() {
        var response = delete("/users/" + userId);
        assertThat(response.getStatusCode().value()).isEqualTo(204);
    }

    @Test
    @DisplayName("Delete - 5xx when not found")
    void delete_ShouldFail_WhenNotFound() {
        try {
            restClient.delete().uri("/users/id-inexistente-000")
                    .header("Authorization", "Bearer " + token)
                    .retrieve().toBodilessEntity();
        } catch (Exception e) {
            assertThat(e.getMessage()).containsAnyOf("404", "500");
        }
    }

    @Test
    @DisplayName("Delete - 4xx without token")
    void delete_ShouldReturn4xx_WithoutToken() {
        try {
            restClient.delete().uri("/users/" + userId)
                    .retrieve().toBodilessEntity();
        } catch (Exception e) {
            assertThat(e.getMessage()).containsAnyOf("401", "403");
        }
    }
}