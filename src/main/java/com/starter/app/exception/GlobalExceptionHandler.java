package com.starter.app.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Gestionnaire global des exceptions — intercepte toutes les exceptions
 * levées dans les @Controller et retourne une réponse JSON propre.
 *
 * Sans ça : Spring retourne une page HTML d'erreur ou un JSON moche.
 * Avec ça : toutes les erreurs ont le même format JSON standardisé (RFC 9457).
 *
 * @RestControllerAdvice = @ControllerAdvice + @ResponseBody
 * → s'applique à tous les controllers de l'app
 *
 * ProblemDetail = standard RFC 9457 — le format d'erreur HTTP moderne.
 * Utilisé par Spring Boot 3+ nativement.
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // ── 404 — Ressource introuvable ──────────────────────────────────────
    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException ex) {
        log.warn("Resource not found: {}", ex.getMessage());
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setTitle("Resource Not Found");
        pd.setType(URI.create("https://starter.com/errors/not-found"));
        pd.setProperty("timestamp", Instant.now());
        return pd;
    }

    // ── 400 — Erreurs de validation (@Valid) ────────────────────────────
    // Retourne TOUS les champs invalides en une seule réponse
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String field   = ((FieldError) error).getField();
            String message = error.getDefaultMessage();
            errors.put(field, message);
        });

        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST,
            "Validation failed for one or more fields"
        );
        pd.setTitle("Validation Error");
        pd.setType(URI.create("https://starter.com/errors/validation"));
        pd.setProperty("errors", errors);
        pd.setProperty("timestamp", Instant.now());
        return pd;
    }

    // ── 401 — Mauvaises credentials ─────────────────────────────────────
    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleBadCredentials(BadCredentialsException ex) {
        // On ne dit pas "mot de passe incorrect" — ça aide les attaquants.
        // On dit juste "credentials invalides".
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
            HttpStatus.UNAUTHORIZED,
            "Email ou mot de passe incorrect"
        );
        pd.setTitle("Authentication Failed");
        pd.setType(URI.create("https://starter.com/errors/unauthorized"));
        pd.setProperty("timestamp", Instant.now());
        return pd;
    }

    // ── 403 — Accès refusé ──────────────────────────────────────────────
    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(AccessDeniedException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
            HttpStatus.FORBIDDEN,
            "Vous n'avez pas les droits nécessaires"
        );
        pd.setTitle("Access Denied");
        pd.setType(URI.create("https://starter.com/errors/forbidden"));
        pd.setProperty("timestamp", Instant.now());
        return pd;
    }

    // ── 409 — Conflit (ex: email déjà utilisé) ──────────────────────────
    @ExceptionHandler(ConflictException.class)
    public ProblemDetail handleConflict(ConflictException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pd.setTitle("Conflict");
        pd.setType(URI.create("https://starter.com/errors/conflict"));
        pd.setProperty("timestamp", Instant.now());
        return pd;
    }

    // ── 500 — Erreur inattendue ──────────────────────────────────────────
    // Toujours logger en ERROR + ne jamais exposer le détail technique au client
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneric(Exception ex) {
        log.error("Unexpected error: {}", ex.getMessage(), ex);
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Une erreur inattendue s'est produite"
        );
        pd.setTitle("Internal Server Error");
        pd.setType(URI.create("https://starter.com/errors/internal"));
        pd.setProperty("timestamp", Instant.now());
        return pd;
    }
}
