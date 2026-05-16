package com.starter.app.domain.dto;

import lombok.Builder;
import lombok.Data;

/**
 * Ce que l'API retourne après un login réussi.
 * On renvoie le token JWT + le refresh token + les infos de base.
 */
@Data
@Builder
public class LoginResponse {
    private String accessToken;
    private String refreshToken;
    private String tokenType;    // toujours "Bearer"
    private long   expiresIn;    // en secondes — utile côté front pour gérer l'expiration
    private String email;
    private String role;
}
