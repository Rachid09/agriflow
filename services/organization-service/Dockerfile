# =============================================================================
# organization-service — image applicative
#
# Construction multi-etapes : les outils de build ne sont pas presents dans
# l'image finale, ce qui reduit sa taille et sa surface d'attaque.
#
# Le contexte de build attendu est le repertoire `services/` (et non celui du
# service), afin que le POM parent et le wrapper Maven partages soient
# accessibles. Voir platform/compose/docker-compose.yml.
# =============================================================================

# ---------- Etape 1 : construction ----------
FROM eclipse-temurin:21-jdk-alpine AS build

WORKDIR /build

# Le wrapper et les POM sont copies en premier : tant qu'ils ne changent pas,
# la couche de telechargement des dependances reste dans le cache Docker.
COPY mvnw ./
COPY .mvn ./.mvn
COPY pom.xml ./
COPY organization-service/pom.xml ./organization-service/

RUN chmod +x ./mvnw && ./mvnw -B -f organization-service/pom.xml dependency:go-offline

COPY organization-service/src ./organization-service/src

# Les tests sont executes par le pipeline, pas lors de la construction de
# l'image : cela garde la construction rapide et reproductible.
RUN ./mvnw -B -f organization-service/pom.xml clean package -DskipTests

# ---------- Etape 2 : execution ----------
FROM eclipse-temurin:21-jre-alpine AS runtime

# Un utilisateur non privilegie est cree : l'application ne s'execute jamais en root.
RUN addgroup -S agriflow && adduser -S -G agriflow agriflow

WORKDIR /app

COPY --from=build --chown=agriflow:agriflow /build/organization-service/target/*.jar app.jar

USER agriflow

EXPOSE 8081

ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75.0 -XX:+UseG1GC -Duser.timezone=UTC"

# La sonde interroge l'endpoint de disponibilite expose par Actuator.
HEALTHCHECK --interval=15s --timeout=3s --start-period=45s --retries=5 \
    CMD wget --quiet --tries=1 --spider http://localhost:8081/actuator/health/readiness || exit 1

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
