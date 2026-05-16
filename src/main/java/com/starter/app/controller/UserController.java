package com.starter.app.controller;

import com.starter.app.domain.dto.UserDto;
import com.starter.app.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller User — routes protégées (JWT requis).
 *
 * @PreAuthorize("hasRole('ADMIN')") → vérifié AVANT d'entrer dans la méthode.
 * Si l'utilisateur n'a pas le rôle → 403 Forbidden via GlobalExceptionHandler.
 *
 * @PageableDefault → valeurs par défaut si le client ne précise pas :
 *   GET /api/users → page 0, 20 éléments, triés par id
 *   GET /api/users?page=1&size=10&sort=email,asc → custom
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * GET /api/users
     * Liste paginée — ADMIN seulement
     * Exemple : GET /api/users?page=0&size=10&sort=createdAt,desc
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<UserDto>> getAll(
        @PageableDefault(size = 20, sort = "id") Pageable pageable
    ) {
        return ResponseEntity.ok(userService.findAll(pageable));
    }

    /**
     * GET /api/users/{id}
     * Un user peut voir son propre profil (USER) ou un admin peut voir n'importe qui (ADMIN)
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal.id")
    public ResponseEntity<UserDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.findById(id));
    }

    /**
     * DELETE /api/users/{id}
     * Soft delete — ADMIN seulement
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.noContent().build(); // 204 No Content
    }
}
