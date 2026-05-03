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
class AuthControllerIntegrationTest {

    @Autowired private WebTestClient webTestClient;
    @Autowired private UserRepository userRepository;

    @BeforeEach
    void setup() {
        userRepository.deleteAll();
    }

    // ── POST /auth/register ───────────────────────────────

    @Test
    @DisplayName("Register - 201 when data is valid")
    void register_ShouldReturn201_WhenValid() {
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
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.login").isEqualTo("pedro@test.com")
                .jsonPath("$.username").isEqualTo("Pedro")
                .jsonPath("$.id").isNotEmpty();
    }

    @Test
    @DisplayName("Register - 400 when body is invalid")
    void register_ShouldReturn400_WhenBodyIsInvalid() {
        webTestClient.post().uri("/auth/register")
                .bodyValue("""
                    {
                        "username": "",
                        "login": "not-an-email",
                        "password": "123"
                    }
                """)
                .header("Content-Type", "application/json")
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("Register - fails when login already exists")
    void register_ShouldFail_WhenLoginAlreadyExists() {
        String body = """
            {
                "username": "Pedro",
                "login": "pedro@test.com",
                "password": "123456"
            }
        """;

        webTestClient.post().uri("/auth/register")
                .bodyValue(body)
                .header("Content-Type", "application/json")
                .exchange()
                .expectStatus().isCreated();

        webTestClient.post().uri("/auth/register")
                .bodyValue(body)
                .header("Content-Type", "application/json")
                .exchange()
                .expectStatus().is5xxServerError();
    }

    // ── POST /auth/login ──────────────────────────────────

    @Test
    @DisplayName("Login - 200 and token when credentials are valid")
    void login_ShouldReturn200_WithToken() {
        webTestClient.post().uri("/auth/register")
                .bodyValue("""
                    {
                        "username": "Pedro",
                        "login": "pedro@test.com",
                        "password": "123456"
                    }
                """)
                .header("Content-Type", "application/json")
                .exchange();

        webTestClient.post().uri("/auth/login")
                .bodyValue("""
                    {
                        "login": "pedro@test.com",
                        "password": "123456"
                    }
                """)
                .header("Content-Type", "application/json")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.token").isNotEmpty();
    }

    @Test
    @DisplayName("Login - 401 when password is wrong")
    void login_ShouldReturn401_WhenPasswordIsWrong() {
        webTestClient.post().uri("/auth/register")
                .bodyValue("""
                    {
                        "username": "Pedro",
                        "login": "pedro@test.com",
                        "password": "123456"
                    }
                """)
                .header("Content-Type", "application/json")
                .exchange();

        webTestClient.post().uri("/auth/login")
                .bodyValue("""
                    {
                        "login": "pedro@test.com",
                        "password": "wrongpass"
                    }
                """)
                .header("Content-Type", "application/json")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    @DisplayName("Login - 401 when user does not exist")
    void login_ShouldReturn401_WhenUserNotFound() {
        webTestClient.post().uri("/auth/login")
                .bodyValue("""
                    {
                        "login": "nobody@test.com",
                        "password": "123456"
                    }
                """)
                .header("Content-Type", "application/json")
                .exchange()
                .expectStatus().isUnauthorized();
    }
}