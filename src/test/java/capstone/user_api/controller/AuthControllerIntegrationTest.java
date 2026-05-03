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
class AuthControllerIntegrationTest {


    @LocalServerPort
    private int port;

    @Autowired
    private UserRepository userRepository;

    private RestClient restClient;

    @BeforeEach
    void setup() {
        userRepository.deleteAll();
        restClient = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .build();
    }

    private ResponseEntity<Map> post(String url, Object body) {
        return restClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toEntity(Map.class);
    }

    // ==== POST /auth/register =====================

    @Test
    @DisplayName("Register - 201 when data is valid")
    void register_ShouldReturn201_WhenValid() {
        var response = post("/auth/register", Map.of(
                "username", "Pedro",
                "login", "pedro@test.com",
                "password", "123456"));

        assertThat(response.getStatusCode().value()).isEqualTo(201);
        assertThat(response.getBody()).containsKey("id");
        assertThat(response.getBody().get("login")).isEqualTo("pedro@test.com");
    }

    @Test
    @DisplayName("Register - 400 when body is invalid")
    void register_ShouldReturn400_WhenBodyIsInvalid() {
        try {
            post("/auth/register", Map.of(
                    "username", "",
                    "login", "not-an-email",
                    "password", "123"));
            assertThat(false).isTrue();
        } catch (Exception e) {
            assertThat(e.getMessage()).contains("400");
        }
    }

    @Test
    @DisplayName("Register - fails when login already exists")
    void register_ShouldFail_WhenLoginAlreadyExists() {
        var body = Map.of(
                "username", "Pedro",
                "login", "pedro@test.com",
                "password", "123456");

        post("/auth/register", body);

        try {
            post("/auth/register", body);
            assertThat(false).isTrue();
        } catch (Exception e) {
            assertThat(e.getMessage()).containsAnyOf("400", "409", "500");
        }
    }

    // === POST /auth/login =====================

    @Test
    @DisplayName("Login - 200 and token when credentials are valid")
    void login_ShouldReturn200_WithToken() {
        post("/auth/register", Map.of(
                "username", "Pedro",
                "login", "pedro@test.com",
                "password", "123456"));

        var response = post("/auth/login", Map.of(
                "login", "pedro@test.com",
                "password", "123456"));

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).containsKey("token");
    }

    @Test
    @DisplayName("Login - 401 when password is wrong")
    void login_ShouldReturn401_WhenPasswordIsWrong() {
        post("/auth/register", Map.of(
                "username", "Pedro",
                "login", "pedro@test.com",
                "password", "123456"));

        try {
            post("/auth/login", Map.of(
                    "login", "pedro@test.com",
                    "password", "wrongpass"));
            assertThat(false).isTrue();
        } catch (Exception e) {
            assertThat(e.getMessage()).contains("401");
        }
    }

    @Test
    @DisplayName("Login - 401 when user does not exist")
    void login_ShouldReturn401_WhenUserNotFound() {
        try {
            post("/auth/login", Map.of(
                    "login", "nobody@test.com",
                    "password", "123456"));
            assertThat(false).isTrue();
        } catch (Exception e) {
            assertThat(e.getMessage()).contains("401");
        }
    }
}