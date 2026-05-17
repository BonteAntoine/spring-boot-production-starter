# Spring Boot Production Starter

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3-brightgreen?logo=springboot)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue?logo=postgresql)
![Docker](https://img.shields.io/badge/Docker-ready-blue?logo=docker)
![Kubernetes](https://img.shields.io/badge/Kubernetes-manifests-326CE5?logo=kubernetes)
![License](https://img.shields.io/badge/License-MIT-green)

> **Pas un tuto. Un vrai projet Spring Boot tel qu'il tourne en production.**  
> Conçu par un ingénieur backend senior avec 8+ ans d'expérience sur des plateformes e-commerce (Kiabi, 8 pays, fort trafic).

---

## Ce que tu obtiens

| Couche | Technologie | Détail |
|--------|------------|--------|
| **Framework** | Spring Boot 3.3 / Java 21 | LTS, Virtual Threads ready |
| **Sécurité** | Spring Security + JWT | Stateless, refresh token, BCrypt |
| **Base de données** | PostgreSQL + Spring Data JPA | Hibernate validate, pas de ddl-auto |
| **Migrations** | Flyway | Versionnées, reproductibles |
| **Containerisation** | Docker multi-stage | Image finale ~200MB |
| **Orchestration** | Kubernetes | Deployment, Service, Ingress, ConfigMap, Secret |
| **CI/CD** | GitLab CI/CD | Build → Test → Sonar → Docker → Deploy |
| **Qualité** | JaCoCo + Sonar | Coverage 70% minimum |
| **Tests** | JUnit 5 + Mockito + MockMvc | Unit + Web layer |
| **API Client** | Bruno collection | Login, register, users |

---

## Démarrage en 3 commandes

### Option A — Tu as téléchargé le ZIP (Gumroad)

```bash
# 1. Dézippe l'archive et entre dans le dossier
cd spring-boot-production-starter

# 2. Lance l'environnement complet (app + PostgreSQL + Adminer)
docker compose -f docker/docker-compose.yml up -d

# 3. Teste l'API
curl http://localhost:8080/actuator/health
```

### Option B — Clone depuis GitHub

```bash
git clone https://github.com/BonteAntoine/spring-boot-production-starter.git
cd spring-boot-production-starter
docker compose -f docker/docker-compose.yml up -d
curl http://localhost:8080/actuator/health
```

**Accès :**
- API : http://localhost:8080
- Adminer (UI SQL) : http://localhost:8081
- Health : http://localhost:8080/actuator/health

---

## Architecture

```
┌─────────────────────────────────────────────────────┐
│                   Client (Browser / App)             │
└──────────────────────┬──────────────────────────────┘
                       │ HTTP + JWT
┌──────────────────────▼──────────────────────────────┐
│               Spring Boot Application                │
│                                                      │
│  ┌──────────────┐  ┌──────────────┐                 │
│  │  AuthController  │  UserController  │             │
│  └──────┬───────┘  └──────┬───────┘                 │
│         │                 │                          │
│  ┌──────▼─────────────────▼───────┐                 │
│  │     Spring Security + JWT Filter  │               │
│  └──────────────────┬─────────────┘                 │
│                     │                                │
│  ┌──────────────────▼─────────────┐                 │
│  │     AuthService / UserService   │                 │
│  └──────────────────┬─────────────┘                 │
│                     │                                │
│  ┌──────────────────▼─────────────┐                 │
│  │     UserRepository (JPA)        │                 │
│  └──────────────────┬─────────────┘                 │
└─────────────────────┼───────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────┐
│                   PostgreSQL                         │
│         (Flyway migrations V1, V2...)                │
└─────────────────────────────────────────────────────┘
```

---

## Endpoints API

### Auth (public)

| Méthode | Route | Body | Réponse |
|---------|-------|------|---------|
| `POST` | `/api/auth/register` | `{ email, password, firstName, lastName }` | `201` UserDto |
| `POST` | `/api/auth/login` | `{ email, password }` | `200` LoginResponse (JWT) |

### Users (authentifié)

| Méthode | Route | Auth | Réponse |
|---------|-------|------|---------|
| `GET` | `/api/users` | ADMIN | `200` Page<UserDto> |
| `GET` | `/api/users/{id}` | USER (son profil) ou ADMIN | `200` UserDto |
| `DELETE` | `/api/users/{id}` | ADMIN | `204` |

### Système

| Route | Description |
|-------|-------------|
| `GET /actuator/health` | Kubernetes readiness/liveness probe |
| `GET /actuator/info` | Version de l'app |

---

## Format des erreurs (RFC 9457)

Toutes les erreurs suivent le même format standardisé :

```json
{
  "type": "https://starter.com/errors/validation",
  "title": "Validation Error",
  "status": 400,
  "detail": "Validation failed for one or more fields",
  "timestamp": "2026-01-15T10:30:00Z",
  "errors": {
    "email": "Format email invalide",
    "password": "Le mot de passe doit faire au moins 8 caractères"
  }
}
```

---

## Variables d'environnement

| Variable | Description | Défaut (dev) |
|----------|-------------|--------------|
| `DB_URL` | JDBC URL PostgreSQL | `jdbc:postgresql://localhost:5432/starterdb` |
| `DB_USER` | Utilisateur BDD | `starter` |
| `DB_PASSWORD` | Mot de passe BDD | `starter` |
| `JWT_SECRET` | Clé secrète JWT (min 32 chars) | ⚠️ À changer en prod |
| `JWT_EXPIRATION_MS` | Durée de vie access token (ms) | `3600000` (1h) |
| `JWT_REFRESH_MS` | Durée de vie refresh token (ms) | `86400000` (24h) |

---

## Tests

```bash
# Lancer les tests
mvn test

# Lancer les tests + rapport de couverture
mvn verify

# Rapport JaCoCo : target/site/jacoco/index.html
```

---

## Déploiement Kubernetes

```bash
# Applique la config (remplace les valeurs dans secrets.yml d'abord !)
kubectl apply -f k8s/configmap.yml
kubectl apply -f k8s/secrets.yml
kubectl apply -f k8s/deployment.yml
kubectl apply -f k8s/service.yml
kubectl apply -f k8s/ingress.yml

# Vérifie le déploiement
kubectl rollout status deployment/starter-app -n production
```

---

## Structure du projet

```
spring-boot-production-starter/
├── src/main/java/com/starter/app/
│   ├── config/          # SecurityConfig, CorsConfig
│   ├── controller/      # AuthController, UserController
│   ├── domain/
│   │   ├── dto/         # LoginRequest, LoginResponse, UserDto...
│   │   └── entity/      # User, Role
│   ├── exception/       # GlobalExceptionHandler, custom exceptions
│   ├── repository/      # UserRepository
│   ├── security/        # JwtService, JwtAuthenticationFilter
│   └── service/         # AuthService, UserService
├── src/main/resources/
│   ├── db/migration/    # V1__init_schema.sql, V2__seed_admin.sql
│   ├── application.yml
│   └── application-dev.yml
├── src/test/            # AuthServiceTest, AuthControllerTest
├── docker/              # docker-compose.yml
├── k8s/                 # deployment, service, ingress, configmap, secrets
├── bruno/               # Collection API (register, login, users)
├── .gitlab-ci.yml       # Pipeline CI/CD
├── Dockerfile           # Multi-stage build
└── pom.xml
```

---

## Auteur

**Antoine Bonte** — Senior Backend Java Developer  
8+ ans d'expérience · Microservices e-commerce · 8 pays en production  
[Portfolio](https://bonteantoine.github.io/portfolio-antoine-bonte) · [LinkedIn](https://www.linkedin.com/in/antoine-bonte)

---

## Licence

MIT — libre d'utilisation, modification et distribution.
