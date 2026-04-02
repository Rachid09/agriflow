# AgriFlow ERP

AgriFlow ERP est un projet pédagogique et professionnel destiné à simuler un véritable ERP/CRM SaaS
multi-tenant pour des organisations agricoles (exploitations, coopératives, négociants).

Le marché initial de référence est le Maroc et plus largement les organisations francophones.
L'architecture est conçue pour rester internationalisable.

Le projet est construit directement en **architecture microservices** dans un **monorepo**, sans ERP
Core monolithique. Chaque microservice possède son propre projet, sa propre configuration, sa propre
base de données et peut être construit et déployé indépendamment des autres.

> ## État du projet : bootstrap technique
>
> Le socle technique est en place et vérifié : quatre projets Spring Boot, une application Vue.js, une
> infrastructure locale complète (PostgreSQL, Keycloak, Kafka), une chaîne de qualité et des tests.
>
> **Aucune fonctionnalité métier n'est implémentée.** Il n'existe aucune entité, aucune table
> fonctionnelle, aucun endpoint métier et aucun événement publié. Voir
> [le périmètre du MVP](docs/00-cadrage/02-perimetre-mvp.md).

## Démarrage rapide

```bash
make verifier-prerequis          # vérifie Java, Node, Docker, espace disque
cp .env.example .env
cp apps/web-admin/.env.example apps/web-admin/.env
make installer                   # dépendances Java et Node
make infra-demarrer              # PostgreSQL, Keycloak, Kafka, Kafka UI
make sante                       # vérifie que tout répond
```

`make aide` affiche toutes les commandes disponibles.

Guides détaillés : [prérequis](docs/05-developpement/01-prerequis.md) ·
[installation](docs/05-developpement/02-installation-locale.md) ·
[commandes](docs/05-developpement/03-commandes.md) ·
[dépannage](docs/05-developpement/08-depannage.md)

## Structure du dépôt

```
agriflow/
├── apps/web-admin/          Application d'administration (Vue 3 + TypeScript)
├── services/                Microservices Spring Boot
│   ├── api-gateway/         Point d'entrée unique
│   ├── organization-service/  Organization Management
│   ├── farm-service/          Farm Management
│   └── crm-service/           Customer Relationship Management
├── platform/                Infrastructure locale (Compose, PostgreSQL, Keycloak, Kafka)
├── contracts/               Contrats OpenAPI, AsyncAPI, Protobuf (à venir)
├── infrastructure/          Déploiement (hors périmètre actuel)
├── libraries/               Bibliothèques partagées (aucune — voir le README du dossier)
├── scripts/                 Scripts de vérification
└── docs/                    Documentation complète
```

## Composants et accès

| Composant | URL | Port |
|---|---|---|
| web-admin | http://localhost:5173 | 5173 |
| api-gateway | http://localhost:8000 | 8000 |
| organization-service | http://localhost:8081 | 8081 |
| farm-service | http://localhost:8082 | 8082 |
| crm-service | http://localhost:8083 | 8083 |
| Keycloak | http://localhost:8180 | 8180 |
| Kafka UI | http://localhost:8090 | 8090 |
| PostgreSQL | — | 5433 |
| Kafka | — | 9094 |

## Stack technique

| Domaine | Choix | ADR |
|---|---|---|
| Services métier | Java 21 LTS, Spring Boot 4.1 | [ADR-0010](docs/adr/ADR-0010-java-et-spring-boot.md) |
| Build Java | Maven 3.9.16 (wrapper) | [ADR-0011](docs/adr/ADR-0011-maven.md) |
| Frontend | Vue 3.5, TypeScript, Vite 8 | [ADR-0013](docs/adr/ADR-0013-frontend-vue.md) |
| Identité | Keycloak 26.7 (OAuth2/OIDC) | [ADR-0004](docs/adr/ADR-0004-keycloak-et-jwt.md) |
| Base de données | PostgreSQL 16, une par service | [ADR-0007](docs/adr/ADR-0007-database-per-service.md) |
| Événements | Apache Kafka 4.3 (KRaft) | [ADR-0003](docs/adr/ADR-0003-kafka.md) · [ADR-0017](docs/adr/ADR-0017-kafka-local.md) |
| Environnement local | Docker Compose (profils) | [ADR-0018](docs/adr/ADR-0018-docker-compose.md) |

## Documentation

L'ensemble de la documentation se trouve dans [docs/](docs/README.md), en français.

**Cadrage** — [vision produit](docs/00-cadrage/01-vision-produit.md) ·
[périmètre MVP](docs/00-cadrage/02-perimetre-mvp.md) ·
[acteurs](docs/00-cadrage/03-acteurs.md) ·
[glossaire](docs/00-cadrage/05-glossaire.md)

**Architecture** — [bounded contexts](docs/01-architecture/01-bounded-contexts.md) ·
[context map](docs/01-architecture/02-context-map.md) ·
[microservices](docs/01-architecture/03-vue-microservices.md) ·
[communications](docs/01-architecture/04-communications.md) ·
[multi-tenancy](docs/01-architecture/05-multi-tenancy.md) ·
[sécurité](docs/01-architecture/06-securite-identite.md)

**Développement** — [guides complets](docs/README.md#05--développement)

**Décisions** — [18 ADR](docs/adr/)

## Points d'attention

- **Sécurité** : voir [SECURITY.md](SECURITY.md). Toutes les valeurs de `.env.example` sont des valeurs
  de développement local, jamais destinées à un environnement partagé.
- **Isolation des données** : chaque service accède uniquement à sa base. Vérifiable par
  `make verifier-isolation`.
- **Git** : le dépôt n'est pas encore sous contrôle de version — voir
  [le guide CI](docs/05-developpement/13-ci.md).

## Documents transverses

- [AGENTS.md](AGENTS.md) — consignes pour les agents/assistants IA.
- [CLAUDE.md](CLAUDE.md) — consignes spécifiques à Claude Code.
- [SECURITY.md](SECURITY.md) — politique de sécurité.

## Étape suivante

L'implémentation métier n'a pas commencé. Le premier chantier prévu est
`organization-service` (organisations, adhésions, invitations), conformément à
[l'ordre de construction documenté](docs/01-architecture/03-vue-microservices.md).
