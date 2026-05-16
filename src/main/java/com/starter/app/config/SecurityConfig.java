package com.starter.app.config;

import com.starter.app.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configuration Spring Security.
 *
 * @EnableMethodSecurity → active @PreAuthorize sur les méthodes
 *   ex: @PreAuthorize("hasRole('ADMIN')") sur un endpoint admin
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final UserDetailsService      userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Désactive CSRF — inutile pour une API stateless (JWT)
            .csrf(AbstractHttpConfigurer::disable)

            // Règles d'autorisation des routes
            .authorizeHttpRequests(auth -> auth
                // Routes publiques — pas besoin d'être connecté
                .requestMatchers(
                    "/api/auth/**",         // login, register, refresh
                    "/actuator/health",     // Kubernetes probe
                    "/actuator/info"        // Info endpoint
                ).permitAll()
                // Tout le reste → authentification requise
                .anyRequest().authenticated()
            )

            // STATELESS — pas de session HTTP côté serveur
            // Chaque requête doit porter son JWT
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // Notre provider d'authentification (BDD + BCrypt)
            .authenticationProvider(authenticationProvider())

            // Notre filtre JWT passe AVANT le filtre d'auth par défaut de Spring
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
        AuthenticationConfiguration config
    ) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // BCrypt avec strength 10 — standard de l'industrie
        // Plus le strength est élevé, plus c'est lent à hasher (protection brute force)
        return new BCryptPasswordEncoder(10);
    }
}
