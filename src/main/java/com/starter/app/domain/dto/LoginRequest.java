package com.starter.app.domain.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * DTO = Data Transfer Object.
 * Ce que l'API reçoit en entrée — jamais l'entité JPA directement.
 *
 * Pourquoi séparer DTO et entité ?
 * → Ton entité contient le hash du mot de passe, des champs internes...
 *   Tu ne veux pas exposer tout ça dans ta réponse HTTP.
 * → Les validations (@NotBlank, @Email) s'appliquent à la requête entrante,
 *   pas au modèle de données.
 */
@Data
public class LoginRequest {

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format email invalide")
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire")
    private String password;
}
