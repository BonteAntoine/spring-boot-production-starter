package com.starter.app.service;

import com.starter.app.domain.dto.UserDto;
import com.starter.app.domain.entity.User;
import com.starter.app.exception.ResourceNotFoundException;
import com.starter.app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service User — logique métier + implémentation UserDetailsService.
 *
 * UserDetailsService est requis par Spring Security :
 * il appelle loadUserByUsername() lors de chaque requête authentifiée
 * pour charger l'utilisateur depuis la BDD.
 *
 * @Transactional(readOnly = true) sur les méthodes de lecture :
 *   → Hibernate optimise les requêtes (pas de dirty checking)
 *   → Signale clairement l'intention (lecture seule)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;

    // ── UserDetailsService ────────────────────────────────────────────────
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
    }

    // ── Lecture ───────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public UserDto findById(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        return toDto(user);
    }

    @Transactional(readOnly = true)
    public Page<UserDto> findAll(Pageable pageable) {
        return userRepository.findByEnabledTrue(pageable)
            .map(this::toDto);
    }

    // ── Suppression ───────────────────────────────────────────────────────

    @Transactional
    public void delete(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        // Soft delete — on désactive plutôt que de supprimer physiquement
        user.setEnabled(false);
        userRepository.save(user);
        log.info("User {} disabled (soft delete)", id);
    }

    // ── Mapping entité → DTO ──────────────────────────────────────────────
    // Méthode privée — le mapping reste dans le service, pas dans le controller

    private UserDto toDto(User user) {
        return UserDto.builder()
            .id(user.getId())
            .email(user.getEmail())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .role(user.getRole().name())
            .createdAt(user.getCreatedAt())
            .build();
    }
}
