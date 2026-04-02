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

## organization-service — première tranche métier implémentée

Ce service dispose désormais d'une fonctionnalité métier réelle : création et consultation
d'organisations. Voir [son README](../../services/organization-service/README.md).

| Endpoint | Rôle requis |
|---|---|
| `POST /api/v1/organizations` | `agriflow-platform-admin` |
| `GET /api/v1/organizations/{organizationId}` | `agriflow-platform-admin` |
| `GET /api/v1/organizations/by-code/{code}` | `agriflow-platform-admin` |

Il reste sans `Membership`, sans invitation, sans publication d'événement Kafka.

## Ce que les autres services ne contiennent pas

`api-gateway`, `farm-service` et `crm-service` restent des squelettes techniques. Il n'existe pour
eux :

- aucune entité (`Organization`, `Membership`, `Plot`, `Customer`, `Lead`, `Order`…) ;
- aucune migration métier, aucune table fonctionnelle ;
- aucun endpoint REST métier ;
- aucun producteur ni consommateur Kafka ;
- aucun contrat gRPC.

Les routes déclarées dans la gateway (`/api/v1/organizations/**`, etc.) sont des **routes préparées** :
elles pointent vers des services qui ne les exposent pas encore et renverront donc une erreur 404 une
fois authentifiées.

## Structure en couches

Structure établie par `organization-service`, à reprendre par les services suivants :

```
src/main/java/ma/agriflow/<service>/
├── domain/          Agrégat, Value Objects, port de repository
│                    Aucune dépendance Spring ou JPA : testable sans contexte.
├── application/     Cas d'utilisation, commandes, transactions
├── infrastructure/  Entité JPA, mapper, adaptateur du port
├── api/             Contrôleur, DTO, gestion des erreurs métier
├── technical/       Sécurité, correlation ID, erreurs techniques
└── config/          Beans applicatifs (horloge, etc.)
```

Deux principes structurants :

- **Le modèle de domaine et l'entité JPA sont des classes distinctes.** JPA impose un constructeur
  sans argument et des champs modifiables ; ces contraintes techniques ne doivent pas dicter la forme
  du modèle métier. La séparation permet aussi de tester le domaine sans base de données.
- **Le repository est une interface du domaine**, implémentée dans l'infrastructure. Les cas
  d'utilisation se testent ainsi avec une implémentation en mémoire.

Un service sans fonctionnalité métier ne contient que `technical/`.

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

springdoc est configuré sur les trois services métier (`/swagger-ui.html`, `/v3/api-docs`).

`organization-service` y documente ses trois endpoints. Pour `farm-service` et `crm-service`, la
documentation générée reste vide, aucune API métier n'y étant exposée.
