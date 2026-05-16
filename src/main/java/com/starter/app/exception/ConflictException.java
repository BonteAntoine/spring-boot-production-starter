package com.starter.app.exception;

/**
 * Levée quand une ressource existe déjà — ex: email déjà enregistré.
 * → GlobalExceptionHandler la transforme en 409 Conflict.
 */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
