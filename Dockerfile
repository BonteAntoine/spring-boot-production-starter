# ══════════════════════════════════════════════════════════
# Dockerfile — Multi-stage build
#
# Pourquoi multi-stage ?
#   Stage 1 (build) : on a besoin de Maven + JDK complet (~600MB)
#   Stage 2 (run)   : on n'a besoin que du JRE léger (~180MB)
#
# Résultat : image finale ~200MB au lieu de ~600MB
# En prod sur K8s, ça compte (pull time, stockage registry)
# ══════════════════════════════════════════════════════════

# ── STAGE 1 : BUILD ──────────────────────────────────────
FROM maven:3.9-eclipse-temurin-21-alpine AS build

WORKDIR /build

# On copie d'abord SEULEMENT le pom.xml pour profiter du cache Docker.
# Si le pom.xml ne change pas, Maven ne re-télécharge pas les dépendances.
# C'est ce qui rend les builds rapides en CI/CD.
COPY pom.xml .
RUN mvn dependency:go-offline -q

# Ensuite on copie le code source
COPY src ./src

# Build — on skip les tests ici, ils tournent dans le pipeline CI séparément
RUN mvn package -DskipTests -q

# ── STAGE 2 : RUN ────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine AS run

# Bonne pratique sécurité : ne pas tourner en root
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

WORKDIR /app

# Copie uniquement le JAR depuis le stage build
COPY --from=build /build/target/*.jar app.jar

# Port exposé par l'app (Spring Boot par défaut)
EXPOSE 8080

# Variables d'env configurables au runtime (via K8s ConfigMap/Secret)
ENV JAVA_OPTS="-Xms256m -Xmx512m"

# Démarrage — les variables DB_URL, DB_USER etc. viennent de K8s
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
