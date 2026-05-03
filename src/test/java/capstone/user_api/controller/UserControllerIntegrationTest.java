package capstone.user_api.controller;

import capstone.user_api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class UserControllerIntegrationTest {

    @Autowired private WebTestClient webTestClient;
    @Autowired private UserRepository userRepository;

    private String token;
    private String userId;

    record LoginResponse(String token) {}
    record UserResponse(String id, String username, String login) {}

    @BeforeEach
    void setup() {
        userRepository.deleteAll();

        webTestClient.post().uri("/auth/register")
                .bodyValue("""
                    {
                        "username": "Pedro",
                        "login": "pedro@test.com",
                        "password": "123456"
                    }
                """)
                .header("Content-Type", "application/json")
                .exchange()
                .expectStatus().isCreated();

        token = webTestClient.post().uri("/auth/login")
                .bodyValue("""
                    {
                        "login": "pedro@test.com",
                        "password": "123456"
                    }
                """)
                .header("Content-Type", "application/json")
                .exchange()
                .expectStatus().isOk()
                .expectBody(LoginResponse.class)
                .returnResult()
                .getResponseBody()
                .token();

        userId = webTestClient.get().uri("/users/me")
                .header("Authorization", "Bearer " + token)
                .exchange()
                .expectStatus().isOk()
                .expectBody(UserResponse.class)
                .returnResult()
                .getResponseBody()
                .id();
    }

    // ── GET /users ────────────────────────────────────────

    @Test
    @DisplayName("List Users - 200 with content")
    void listUsers_ShouldReturn200() {
        webTestClient.get().uri("/users")
                .header("Authorization", "Bearer " + token)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content").isArray();
    }

    @Test
    @DisplayName("List Users - 200 with pagination")
    void listUsers_ShouldReturn200_WithPagination() {
        webTestClient.get().uri("/users?page=0&size=5")
                .header("Authorization", "Bearer " + token)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.totalElements").isEqualTo(1);
    }

    @Test
    @DisplayName("List Users - 200 empty when no users")
    void listUsers_ShouldReturn200_WhenEmpty() {
        userRepository.deleteAll();

        webTestClient.get().uri("/users")
                .header("Authorization", "Bearer " + token)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content").isEmpty();
    }

    // ── GET /users/me ─────────────────────────────────────

    @Test
    @DisplayName("Get Me - 200 with correct user")
    void getMe_ShouldReturn200() {
        webTestClient.get().uri("/users/me")
                .header("Authorization", "Bearer " + token)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.login").isEqualTo("pedro@test.com");
    }

    @Test
    @DisplayName("Get Me - 4xx without token")
    void getMe_ShouldReturn4xx_WithoutToken() {
        webTestClient.get().uri("/users/me")
                .exchange()
                .expectStatus().is4xxClientError();
    }

    @Test
    @DisplayName("Get Me - 4xx with invalid token")
    void getMe_ShouldReturn4xx_WithInvalidToken() {
        webTestClient.get().uri("/users/me")
                .header("Authorization", "Bearer token.invalido.aqui")
                .exchange()
                .expectStatus().is4xxClientError();
    }

    // ── GET /users/{id} ───────────────────────────────────

    @Test
    @DisplayName("Get By Id - 200 when found")
    void getById_ShouldReturn200_WhenFound() {
        webTestClient.get().uri("/users/" + userId)
                .header("Authorization", "Bearer " + token)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(userId);
    }

    @Test
    @DisplayName("Get By Id - 404 when not found")
    void getById_ShouldReturn404_WhenNotFound() {
        webTestClient.get().uri("/users/id-inexistente-000")
                .header("Authorization", "Bearer " + token)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("Get By Id - 4xx without token")
    void getById_ShouldReturn4xx_WithoutToken() {
        webTestClient.get().uri("/users/" + userId)
                .exchange()
                .expectStatus().is4xxClientError();
    }

    // ── PUT /users/me ─────────────────────────────────────

    @Test
    @DisplayName("Update Me - 200 when valid")
    void updateMe_ShouldReturn200() {
        webTestClient.put().uri("/users/me")
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .bodyValue("""
                    { "username": "Pedro Atualizado" }
                """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.username").isEqualTo("Pedro Atualizado");
    }

    @Test
    @DisplayName("Update Me - 4xx without token")
    void updateMe_ShouldReturn4xx_WithoutToken() {
        webTestClient.put().uri("/users/me")
                .header("Content-Type", "application/json")
                .bodyValue("""
                    { "username": "Hacker" }
                """)
                .exchange()
                .expectStatus().is4xxClientError();
    }

    @Test
    @DisplayName("Update Me - 400 when body is invalid")
    void updateMe_ShouldReturn400_WhenBodyIsInvalid() {
        webTestClient.put().uri("/users/me")
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .bodyValue("""
                    { "login": "not-an-email" }
                """)
                .exchange()
                .expectStatus().isBadRequest();
    }

    // ── PUT /users/{id} ───────────────────────────────────

    @Test
    @DisplayName("Update By Id - 200 when valid")
    void updateById_ShouldReturn200() {
        webTestClient.put().uri("/users/" + userId)
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .bodyValue("""
                    { "username": "Admin Updated" }
                """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.username").isEqualTo("Admin Updated");
    }

    @Test
    @DisplayName("Update By Id - 5xx when user not found")
    void updateById_ShouldFail_WhenNotFound() {
        webTestClient.put().uri("/users/id-inexistente-000")
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .bodyValue("""
                    { "username": "Nobody" }
                """)
                .exchange()
                .expectStatus().is5xxServerError();
    }

    @Test
    @DisplayName("Update By Id - 4xx without token")
    void updateById_ShouldReturn4xx_WithoutToken() {
        webTestClient.put().uri("/users/" + userId)
                .header("Content-Type", "application/json")
                .bodyValue("""
                    { "username": "Hacker" }
                """)
                .exchange()
                .expectStatus().is4xxClientError();
    }

    // ── DELETE /users/{id} ────────────────────────────────

    @Test
    @DisplayName("Delete - 204 when found")
    void delete_ShouldReturn204() {
        webTestClient.delete().uri("/users/" + userId)
                .header("Authorization", "Bearer " + token)
                .exchange()
                .expectStatus().isNoContent();
    }

    @Test
    @DisplayName("Delete - 5xx when not found")
    void delete_ShouldFail_WhenNotFound() {
        webTestClient.delete().uri("/users/id-inexistente-000")
                .header("Authorization", "Bearer " + token)
                .exchange()
                .expectStatus().is5xxServerError();
    }

    @Test
    @DisplayName("Delete - 4xx without token")
    void delete_ShouldReturn4xx_WithoutToken() {
        webTestClient.delete().uri("/users/" + userId)
                .exchange()
                .expectStatus().is4xxClientError();
    }
}