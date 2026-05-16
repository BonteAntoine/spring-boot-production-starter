package com.starter.app.controller;

import com.starter.app.domain.dto.LoginRequest;
import com.starter.app.domain.dto.LoginResponse;
import com.starter.app.domain.dto.RegisterRequest;
import com.starter.app.domain.dto.UserDto;
import com.starter.app.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller d'authentification — routes publiques (pas de JWT requis).
 *
 * @RestController = @Controller + @ResponseBody (tout est sérialisé en JSON)
 * @RequestMapping = préfixe commun à toutes les routes du controller
 * @Valid sur le paramètre → active les validations du DTO (voir LoginRequest)
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * POST /api/auth/register
     * Corps : { "email": "x@x.com", "password": "...", "firstName": "..." }
     * Retour : 201 Created + UserDto
     */
    @PostMapping("/register")
    public ResponseEntity<UserDto> register(@Valid @RequestBody RegisterRequest request) {
        UserDto created = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * POST /api/auth/login
     * Corps : { "email": "x@x.com", "password": "..." }
     * Retour : 200 OK + { accessToken, refreshToken, expiresIn, ... }
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
