-- ══════════════════════════════════════════════════════════
-- V1 — Schéma initial
--
-- Convention Flyway : V{numéro}__{description}.sql
-- Flyway joue ces scripts dans l'ordre croissant.
-- Une fois joué en prod, un script NE SE MODIFIE JAMAIS.
-- Si tu veux changer quelque chose → tu crées V2__.sql
-- ══════════════════════════════════════════════════════════

-- Table des utilisateurs
CREATE TABLE users (
    id          BIGSERIAL PRIMARY KEY,
    email       VARCHAR(255) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,  -- hashé avec BCrypt, jamais en clair
    first_name  VARCHAR(100),
    last_name   VARCHAR(100),
    role        VARCHAR(50)  NOT NULL DEFAULT 'USER',
    enabled     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- Index sur email — la recherche par email est fréquente (login)
CREATE INDEX idx_users_email ON users(email);

-- Table des refresh tokens — pour renouveler le JWT sans se reconnecter
CREATE TABLE refresh_tokens (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token       VARCHAR(512) NOT NULL UNIQUE,
    expires_at  TIMESTAMP    NOT NULL,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_refresh_tokens_token   ON refresh_tokens(token);
CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens(user_id);
