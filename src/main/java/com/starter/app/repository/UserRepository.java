package com.starter.app.repository;

import com.starter.app.domain.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository JPA pour User.
 *
 * JpaRepository<User, Long> te donne gratuitement :
 *   - save(), findById(), findAll(), delete(), count()...
 *   - Pagination + tri via Pageable
 *
 * Les méthodes "findBy..." sont générées automatiquement par Spring
 * à partir du nom : findByEmail → SELECT * FROM users WHERE email = ?
 *
 * Tu peux aussi écrire du JPQL avec @Query si besoin.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    // Pagination — Spring génère le SELECT + COUNT automatiquement
    Page<User> findByEnabledTrue(Pageable pageable);
}
