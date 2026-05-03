package capstone.user_api.controller;

import capstone.user_api.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private ObjectMapper objectMapper;

    private String token;
    private String userId;

    @BeforeEach
    void setup() throws Exception {
        userRepository.deleteAll();

        // registra usuário
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "username": "Pedro",
                        "login": "pedro@test.com",
                        "password": "123456"
                    }
                """));

        // faz login e pega token
        var loginResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "login": "pedro@test.com",
                        "password": "123456"
                    }
                """))
                .andReturn();

        var json = objectMapper.readTree(
                loginResult.getResponse().getContentAsString());
        token = json.get("token").asText();

        // pega o id do usuário
        var meResult = mockMvc.perform(get("/users/me")
                        .header("Authorization", "Bearer " + token))
                .andReturn();

        var meJson = objectMapper.readTree(
                meResult.getResponse().getContentAsString());
        userId = meJson.get("id").asText();
    }

    // ── GET /users ────────────────────────────────────────

    @Test
    @DisplayName("List Users - 200 with content")
    void listUsers_ShouldReturn200() throws Exception {
        mockMvc.perform(get("/users")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    @DisplayName("List Users - 200 with pagination")
    void listUsers_ShouldReturn200_WithPagination() throws Exception {
        mockMvc.perform(get("/users?page=0&size=5")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("List Users - 200 empty when no users")
    void listUsers_ShouldReturn200_WhenEmpty() throws Exception {
        userRepository.deleteAll();

        mockMvc.perform(get("/users")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());
    }

    // ── GET /users/me ─────────────────────────────────────

    @Test
    @DisplayName("Get Me - 200 with correct user")
    void getMe_ShouldReturn200() throws Exception {
        mockMvc.perform(get("/users/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value("pedro@test.com"));
    }

    @Test
    @DisplayName("Get Me - 403 without token")
    void getMe_ShouldReturn403_WithoutToken() throws Exception {
        mockMvc.perform(get("/users/me"))
                .andExpect(status().is4xxClientError());
    }

    @Test
    @DisplayName("Get Me - 403 with invalid token")
    void getMe_ShouldReturn403_WithInvalidToken() throws Exception {
        mockMvc.perform(get("/users/me")
                        .header("Authorization", "Bearer token.invalido.aqui"))
                .andExpect(status().is4xxClientError());
    }

    // ── GET /users/{id} ───────────────────────────────────

    @Test
    @DisplayName("Get By Id - 200 when found")
    void getById_ShouldReturn200_WhenFound() throws Exception {
        mockMvc.perform(get("/users/" + userId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId));
    }

    @Test
    @DisplayName("Get By Id - 404 when not found")
    void getById_ShouldReturn404_WhenNotFound() throws Exception {
        mockMvc.perform(get("/users/id-inexistente-000")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Get By Id - 403 without token")
    void getById_ShouldReturn403_WithoutToken() throws Exception {
        mockMvc.perform(get("/users/" + userId))
                .andExpect(status().is4xxClientError());
    }

    // ── PUT /users/me ─────────────────────────────────────

    @Test
    @DisplayName("Update Me - 200 when valid")
    void updateMe_ShouldReturn200() throws Exception {
        mockMvc.perform(put("/users/me")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    { "username": "Pedro Atualizado" }
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("Pedro Atualizado"));
    }

    @Test
    @DisplayName("Update Me - 403 without token")
    void updateMe_ShouldReturn403_WithoutToken() throws Exception {
        mockMvc.perform(put("/users/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    { "username": "Hacker" }
                """))
                .andExpect(status().is4xxClientError());
    }

    @Test
    @DisplayName("Update Me - 400 when body is invalid")
    void updateMe_ShouldReturn400_WhenBodyIsInvalid() throws Exception {
        mockMvc.perform(put("/users/me")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    { "login": "not-an-email" }
                """))
                .andExpect(status().isBadRequest());
    }

    // ── PUT /users/{id} ───────────────────────────────────

    @Test
    @DisplayName("Update By Id - 200 when valid")
    void updateById_ShouldReturn200() throws Exception {
        mockMvc.perform(put("/users/" + userId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    { "username": "Admin Updated" }
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("Admin Updated"));
    }

    @Test
    @DisplayName("Update By Id - 500 when user not found")
    void updateById_ShouldFail_WhenNotFound() throws Exception {
        mockMvc.perform(put("/users/id-inexistente-000")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    { "username": "Nobody" }
                """))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @DisplayName("Update By Id - 403 without token")
    void updateById_ShouldReturn403_WithoutToken() throws Exception {
        mockMvc.perform(put("/users/" + userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    { "username": "Hacker" }
                """))
                .andExpect(status().is4xxClientError());
    }

    // ── DELETE /users/{id} ────────────────────────────────

    @Test
    @DisplayName("Delete - 204 when found")
    void delete_ShouldReturn204() throws Exception {
        mockMvc.perform(delete("/users/" + userId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Delete - 500 when not found")
    void delete_ShouldFail_WhenNotFound() throws Exception {
        mockMvc.perform(delete("/users/id-inexistente-000")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @DisplayName("Delete - 403 without token")
    void delete_ShouldReturn403_WithoutToken() throws Exception {
        mockMvc.perform(delete("/users/" + userId))
                .andExpect(status().is4xxClientError());
    }
}