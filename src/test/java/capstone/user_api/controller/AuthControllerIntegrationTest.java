package capstone.user_api.controller;

import capstone.user_api.dto.response.LoginResponseDTO;
import capstone.user_api.dto.response.UserResponseDTO;
import capstone.user_api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;

    @BeforeEach
    void setup() {
        userRepository.deleteAll();
    }

    // ── POST /auth/register ───────────────────────────────

    @Test
    @DisplayName("Register - 201 when data is valid")
    void register_ShouldReturn201_WhenValid() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "username": "Pedro",
                        "login": "pedro@test.com",
                        "password": "123456"
                    }
                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.login").value("pedro@test.com"))
                .andExpect(jsonPath("$.username").value("Pedro"))
                .andExpect(jsonPath("$.id").isNotEmpty());
    }

    @Test
    @DisplayName("Register - 400 when body is invalid")
    void register_ShouldReturn400_WhenBodyIsInvalid() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "username": "",
                        "login": "not-an-email",
                        "password": "123"
                    }
                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Register - 500 when login already exists")
    void register_ShouldFail_WhenLoginAlreadyExists() throws Exception {
        String body = """
            {
                "username": "Pedro",
                "login": "pedro@test.com",
                "password": "123456"
            }
        """;

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().is5xxServerError());
    }

    // ── POST /auth/login ──────────────────────────────────

    @Test
    @DisplayName("Login - 200 and token when credentials are valid")
    void login_ShouldReturn200_WithToken() throws Exception {
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "username": "Pedro",
                        "login": "pedro@test.com",
                        "password": "123456"
                    }
                """));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "login": "pedro@test.com",
                        "password": "123456"
                    }
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    @DisplayName("Login - 401 when password is wrong")
    void login_ShouldReturn401_WhenPasswordIsWrong() throws Exception {
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "username": "Pedro",
                        "login": "pedro@test.com",
                        "password": "123456"
                    }
                """));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "login": "pedro@test.com",
                        "password": "wrongpass"
                    }
                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Login - 401 when user does not exist")
    void login_ShouldReturn401_WhenUserNotFound() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "login": "nobody@test.com",
                        "password": "123456"
                    }
                """))
                .andExpect(status().isUnauthorized());
    }
}