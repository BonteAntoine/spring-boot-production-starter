package com.starter.app.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.starter.app.domain.dto.LoginRequest;
import com.starter.app.domain.dto.LoginResponse;
import com.starter.app.domain.dto.RegisterRequest;
import com.starter.app.domain.dto.UserDto;
import com.starter.app.service.AuthService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests du controller — vérifie les routes HTTP, les codes de réponse,
 * la sérialisation JSON et les validations.
 *
 * @WebMvcTest → charge uniquement le layer Web (pas la BDD)
 *   Beaucoup plus rapide qu'un @SpringBootTest complet.
 *
 * MockMvc → simule des requêtes HTTP sans démarrer de vrai serveur.
 */
@WebMvcTest(AuthController.class)
@DisplayName("AuthController — Tests HTTP")
class AuthControllerTest {

    @Autowired private MockMvc       mockMvc;
    @Autowired private ObjectMapper  objectMapper;  // Sérialisation JSON

    @MockBean private AuthService authService;

    @Test
    @DisplayName("POST /api/auth/register — 201 Created")
    @WithMockUser  // Simule un utilisateur authentifié pour Spring Security
    void register_returns201() throws Exception {
        // GIVEN
        RegisterRequest request = new RegisterRequest();
        request.setEmail("antoine@test.com");
        request.setPassword("password123");
        request.setFirstName("Antoine");

        UserDto response = UserDto.builder()
            .id(1L)
            .email("antoine@test.com")
            .firstName("Antoine")
            .role("USER")
            .build();

        when(authService.register(any())).thenReturn(response);

        // WHEN + THEN
        mockMvc.perform(post("/api/auth/register")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())             // 201
            .andExpect(jsonPath("$.email").value("antoine@test.com"))
            .andExpect(jsonPath("$.role").value("USER"))
            .andExpect(jsonPath("$.password").doesNotExist()); // On ne renvoie JAMAIS le mot de passe
    }

    @Test
    @DisplayName("POST /api/auth/register — 400 si email invalide")
    @WithMockUser
    void register_invalidEmail_returns400() throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("pas-un-email");  // invalide
        request.setPassword("password123");

        mockMvc.perform(post("/api/auth/register")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())          // 400
            .andExpect(jsonPath("$.errors.email").exists()); // Message d'erreur sur le champ email
    }

    @Test
    @DisplayName("POST /api/auth/login — 200 OK avec tokens")
    @WithMockUser
    void login_returns200WithTokens() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("antoine@test.com");
        request.setPassword("password123");

        LoginResponse response = LoginResponse.builder()
            .accessToken("jwt-access-token")
            .refreshToken("jwt-refresh-token")
            .tokenType("Bearer")
            .expiresIn(3600)
            .email("antoine@test.com")
            .role("USER")
            .build();

        when(authService.login(any())).thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accessToken").value("jwt-access-token"))
            .andExpect(jsonPath("$.tokenType").value("Bearer"))
            .andExpect(jsonPath("$.expiresIn").value(3600));
    }
}
