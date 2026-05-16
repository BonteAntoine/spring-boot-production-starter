-- V3 — Correction du mot de passe admin
-- Mot de passe : admin123 (hashé BCrypt strength 10)
UPDATE users
SET password = '$2b$10$e.2o8KjJFuwRnw4zWJjYI.3Qjb10.SLu2JVJBUGeYZ.HNXBYEadXS'
WHERE email = 'admin@starter.com';
