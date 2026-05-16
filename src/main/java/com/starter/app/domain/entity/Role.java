package com.starter.app.domain.entity;

/**
 * Rôles disponibles dans l'application.
 * Stocké en base sous forme de String (EnumType.STRING) — lisible directement en BDD.
 * Pour ajouter un rôle : ajoute la valeur ici + une migration Flyway si besoin.
 */
public enum Role {
    USER,
    ADMIN
}
