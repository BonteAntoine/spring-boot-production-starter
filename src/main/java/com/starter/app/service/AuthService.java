package com.starter.app.service;

import com.starter.app.domain.dto.LoginRequest;
import com.starter.app.domain.dto.LoginResponse;
import com.starter.app.domain.dto.RegisterRequest;
import com.starter.app.domain.dto.UserDto;
import com.starter.app.domain.entity.Role;
import com.starter.app.domain.entity.User;
import com.starter.app.exception.ConflictException;
import com.starter.app.repository.UserRepository;
import com.starter.app.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository        userRepository;
    private final PasswordEncoder       passwordEncoder;
    private final JwtService            jwtService;
    private final AuthenticationManager authenticationManager;

    // ── Inscription ───────────────────────────────────────────────────────

    @Transactional
    public UserDto register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Un compte existe déjà avec cet email");
        }

        User user = User.builder()
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword())) // BCrypt hash
            .firstName(request.getFirstName())
            .lastName(request.getLastName())
            .role(Role.USER)
            .enabled(true)
            .build();

        User saved = userRepository.save(user);
        log.info("New user registered: {}", saved.getEmail());

        return UserDto.builder()
            .id(saved.getId())
            .email(saved.getEmail())
            .firstName(saved.getFirstName())
            .lastName(saved.getLastName())
            .role(saved.getRole().name())
            .createdAt(saved.getCreatedAt())
            .build();
    }

    // ── Connexion ─────────────────────────────────────────────────────────

    public LoginResponse login(LoginRequest request) {
        // AuthenticationManager vérifie email + mot de passe via BCrypt
        // Lève BadCredentialsException si incorrect → GlobalExceptionHandler → 401
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow();

        String accessToken  = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        log.info("User logged in: {}", user.getEmail());

        return LoginResponse.builder()
            .accessToken(accessToken)
            .refreshToken(refreshToken)
            .tokenType("Bearer")
            .expiresIn(3600)
            .email(user.getEmail())
            .role(user.getRole().name())
            .build();
    }
}
