package com.starter.app.exception;

/**
 * Levée quand une ressource est introuvable en base.
 * → GlobalExceptionHandler la transforme en 404.
 *
 * Exemple d'usage :
 *   throw new ResourceNotFoundException("User", "id", userId);
 *   → "User not found with id: 42"
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, String field, Object value) {
        super(resource + " not found with " + field + ": " + value);
    }

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
