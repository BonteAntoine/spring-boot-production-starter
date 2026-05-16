package com.starter.app.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * Entité JPA User — mappée sur la table "users" créée par Flyway V1.
 *
 * Elle implémente UserDetails de Spring Security :
 * Spring Security sait ainsi comment charger un utilisateur
 * depuis la BDD pour vérifier ses droits.
 *
 * @Data = @Getter + @Setter + @ToString + @EqualsAndHashCode
 * @Builder = pattern builder : User.builder().email("x").build()
 * @NoArgsConstructor + @AllArgsConstructor = constructeurs requis par JPA et Builder
 */
@Entity
@Table(name = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;  // Toujours hashé avec BCrypt — jamais en clair

    private String firstName;
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false)
    private boolean enabled;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    // Initialisation automatique des timestamps avant insertion/mise à jour
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ── UserDetails — méthodes requises par Spring Security ──────────────

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Spring Security attend un "ROLE_" préfixé — ex: ROLE_ADMIN, ROLE_USER
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getUsername() {
        return email;  // On utilise l'email comme identifiant
    }

    @Override
    public boolean isAccountNonExpired()  { return true; }

    @Override
    public boolean isAccountNonLocked()   { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return enabled; }
}
