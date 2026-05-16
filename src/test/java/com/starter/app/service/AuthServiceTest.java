package com.starter.app.service;

import com.starter.app.domain.dto.LoginRequest;
import com.starter.app.domain.dto.RegisterRequest;
import com.starter.app.domain.dto.UserDto;
import com.starter.app.domain.entity.Role;
import com.starter.app.domain.entity.User;
import com.starter.app.exception.ConflictException;
import com.starter.app.repository.UserRepository;
import com.starter.app.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires de AuthService.
 *
 * @ExtendWith(MockitoExtension.class) → active Mockito sans Spring
 *   → Tests ultra-rapides (pas de contexte Spring, pas de BDD)
 *
 * @Mock         → crée un faux objet (Mockito)
 * @InjectMocks  → crée l'objet réel et y injecte les @Mock automatiquement
 *
 * On teste LA LOGIQUE MÉTIER uniquement — pas la BDD, pas Spring Security.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService — Tests unitaires")
class AuthServiceTest {

    @Mock private UserRepository        userRepository;
    @Mock private PasswordEncoder       passwordEncoder;
    @Mock private JwtService            jwtService;
    @Mock private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;
    private User            savedUser;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest();
        registerRequest.setEmail("antoine@test.com");
        registerRequest.setPassword("password123");
        registerRequest.setFirstName("Antoine");
        registerRequest.setLastName("Bonte");

        savedUser = User.builder()
            .id(1L)
            .email("antoine@test.com")
            .password("$2a$10$hashedpassword")
            .firstName("Antoine")
            .lastName("Bonte")
            .role(Role.USER)
            .enabled(true)
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();
    }

    // ── Tests register ────────────────────────────────────────────────────

    @Test
    @DisplayName("register - succès : nouvel utilisateur créé")
    void register_success() {
        // GIVEN — comportement des mocks
        when(userRepository.existsByEmail("antoine@test.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("$2a$10$hashedpassword");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        // WHEN — on appelle la méthode à tester
        UserDto result = authService.register(registerRequest);

        // THEN — on vérifie le résultat
        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo("antoine@test.com");
        assertThat(result.getFirstName()).isEqualTo("Antoine");
        assertThat(result.getRole()).isEqualTo("USER");

        // On vérifie que le mot de passe a bien été hashé
        verify(passwordEncoder, times(1)).encode("password123");
        // On vérifie que save() a été appelé une fois
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("register - échec : email déjà utilisé → ConflictException")
    void register_emailAlreadyExists_throwsConflict() {
        // GIVEN
        when(userRepository.existsByEmail("antoine@test.com")).thenReturn(true);

        // WHEN + THEN — on s'attend à une exception
        assertThatThrownBy(() -> authService.register(registerRequest))
            .isInstanceOf(ConflictException.class)
            .hasMessageContaining("déjà");

        // On vérifie que save() n'a PAS été appelé
        verify(userRepository, never()).save(any());
    }

    // ── Tests login ───────────────────────────────────────────────────────

    @Test
    @DisplayName("login - succès : retourne access token + refresh token")
    void login_success() {
        // GIVEN
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("antoine@test.com");
        loginRequest.setPassword("password123");

        when(userRepository.findByEmail("antoine@test.com")).thenReturn(Optional.of(savedUser));
        when(jwtService.generateToken(savedUser)).thenReturn("access-token-jwt");
        when(jwtService.generateRefreshToken(savedUser)).thenReturn("refresh-token-jwt");

        // authenticationManager.authenticate() ne fait rien (void) → pas de when() nécessaire

        // WHEN
        var response = authService.login(loginRequest);

        // THEN
        assertThat(response.getAccessToken()).isEqualTo("access-token-jwt");
        assertThat(response.getRefreshToken()).isEqualTo("refresh-token-jwt");
        assertThat(response.getTokenType()).isEqualTo("Bearer");
        assertThat(response.getEmail()).isEqualTo("antoine@test.com");
    }
}
