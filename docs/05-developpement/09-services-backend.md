# Services backend

## Vue d'ensemble

| Service | Port | Base de données | Bounded context |
|---|---|---|---|
| `api-gateway` | 8000 | — | aucun (technique) |
| `organization-service` | 8081 | `organization_db` | Organization Management |
| `farm-service` | 8082 | `farm_db` | Farm Management |
| `crm-service` | 8083 | `crm_db` | Customer Relationship Management |

`sales-service` (Sales Management) n'est pas encore créé : il constitue le quatrième service, prévu
après les trois premiers (voir
[01-architecture/03-vue-microservices.md](../01-architecture/03-vue-microservices.md)).

## Ce que contient chaque service

Uniquement le socle technique nécessaire au démarrage :

- classe de démarrage Spring Boot ;
- configuration externalisée (`application.yml`) ;
- endpoints de santé Actuator (`/actuator/health`, avec sondes liveness et readiness) ;
- validation locale des JWT Keycloak ;
- filtre de correlation ID ;
- gestion uniforme des erreurs techniques (format RFC 7807) ;
- journalisation structurée JSON ;
- Dockerfile multi-étapes avec utilisateur non-root ;
- test de démarrage du contexte applicatif.

## Ce qu'aucun service ne contient

**Aucune fonctionnalité métier n'est implémentée.** Il n'existe :

- aucune entité (`Organization`, `Membership`, `Plot`, `Customer`, `Lead`, `Order`…) ;
- aucune migration métier, aucune table fonctionnelle ;
- aucun endpoint REST métier ;
- aucun producteur ni consommateur Kafka ;
- aucun contrat gRPC.

Les routes déclarées dans la gateway (`/api/v1/organizations/**`, etc.) sont des **routes préparées** :
elles pointent vers des services qui ne les exposent pas encore et renverront donc une erreur 404 une
fois authentifiées.

## Structure type

```
services/organization-service/
├── pom.xml
├── Dockerfile
└── src/
    ├── main/
    │   ├── java/ma/agriflow/organization/
    │   │   ├── OrganizationServiceApplication.java
    │   │   └── technical/
    │   │       ├── CorrelationIdFilter.java
    │   │       ├── SecurityConfiguration.java
    │   │       └── TechnicalExceptionHandler.java
    │   └── resources/
    │       ├── application.yml
    │       └── logback-spring.xml
    └── test/java/ma/agriflow/organization/
        └── OrganizationServiceApplicationTest.java
```

Le package `technical` isole volontairement l'infrastructure technique du futur code métier.

## Indépendance des services

Chaque service se construit, se teste et se déploie seul :

```bash
cd services/farm-service
../mvnw clean test
../mvnw spring-boot:run
docker build -f Dockerfile -t agriflow/farm-service:dev ..
```

Le POM parent (`services/pom.xml`) centralise **uniquement les versions et la configuration de
build**. Ce n'est volontairement pas un POM d'agrégation : aucun service n'a besoin des autres pour
être construit, et aucun modèle métier n'est partagé
([ADR-0005](../adr/ADR-0005-monorepo.md)).

## API Gateway

Rôle : routage, validation des jetons, correlation ID, CORS. Elle **ne contient aucune règle métier**
et **n'accède à aucune base de données** — propriété vérifiée par un test automatisé
(`GatewayRoutingConfigurationTest`).

Les routes sont entièrement externalisées et surchargeables par variables d'environnement.

## Sécurité

- Validation **locale** des JWT via le JWKS de Keycloak, sans appel réseau par requête
  ([ADR-0004](../adr/ADR-0004-keycloak-et-jwt.md)).
- Services sans état (`STATELESS`), aucune session serveur.
- Endpoints de sonde accessibles sans authentification (nécessaire aux orchestrateurs) ; tout le reste
  exige un jeton valide.
- Les traces d'exception ne sont jamais renvoyées au client ; le correlation ID permet de retrouver
  l'entrée de journal correspondante.

> Rappel : le `tenant_id` d'une requête n'est jamais fiable seul. La vérification de l'adhésion
> (`Membership`) sera implémentée avec les fonctionnalités métier.

## Documentation OpenAPI

springdoc est configuré sur les trois services métier (`/swagger-ui.html`, `/v3/api-docs`). Aucune API
métier n'étant exposée, la documentation générée est actuellement vide.
