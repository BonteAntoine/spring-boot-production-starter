-- ══════════════════════════════════════════════════════════
-- V2 — Données initiales : utilisateur admin de test
--
-- Le mot de passe "admin123" hashé avec BCrypt (strength 10).
-- En prod tu changes ce hash par le vrai mot de passe admin.
-- Pour générer un hash BCrypt : https://bcrypt-generator.com
-- ══════════════════════════════════════════════════════════

INSERT INTO users (email, password, first_name, last_name, role, enabled)
VALUES (
    'admin@starter.com',
    '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.',  -- "password"
    'Admin',
    'Starter',
    'ADMIN',
    true
);
