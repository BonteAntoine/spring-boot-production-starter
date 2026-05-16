package com.starter.app.domain.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * Représentation publique d'un User.
 * On n'expose JAMAIS le mot de passe hashé dans une réponse API.
 * Ce DTO contient uniquement ce que le front a le droit de voir.
 */
@Data
@Builder
public class UserDto {
    private Long          id;
    private String        email;
    private String        firstName;
    private String        lastName;
    private String        role;
    private LocalDateTime createdAt;
}
