# Documentation AgriFlow ERP

Index de la documentation du projet. Tout est rédigé en français
(voir [conventions de documentation](04-conventions/01-conventions-documentation.md)).

> **État** : le bootstrap technique est terminé et vérifié. **Aucune fonctionnalité métier n'est
> implémentée** — ni entité, ni table fonctionnelle, ni endpoint métier, ni événement publié.

## Par où commencer

| Vous voulez… | Document |
|---|---|
| Installer et démarrer le projet | [05-developpement/02-installation-locale.md](05-developpement/02-installation-locale.md) |
| Comprendre le produit | [00-cadrage/01-vision-produit.md](00-cadrage/01-vision-produit.md) |
| Comprendre l'architecture | [01-architecture/01-bounded-contexts.md](01-architecture/01-bounded-contexts.md) |
| Connaître les commandes | [05-developpement/03-commandes.md](05-developpement/03-commandes.md) |
| Résoudre un problème | [05-developpement/08-depannage.md](05-developpement/08-depannage.md) |
| Comprendre une décision technique | [adr/](adr/) |

## 00 — Cadrage

- [01 — Vision produit](00-cadrage/01-vision-produit.md)
- [02 — Périmètre du MVP](00-cadrage/02-perimetre-mvp.md)
- [03 — Acteurs](00-cadrage/03-acteurs.md)
- [04 — Hypothèses de volumétrie](00-cadrage/04-hypotheses-volumetrie.md)
- [05 — Glossaire](00-cadrage/05-glossaire.md)

## 01 — Architecture

- [01 — Bounded contexts](01-architecture/01-bounded-contexts.md)
- [02 — Context Map](01-architecture/02-context-map.md)
- [03 — Vue microservices](01-architecture/03-vue-microservices.md)
- [04 — Communications](01-architecture/04-communications.md)
- [05 — Multi-tenancy](01-architecture/05-multi-tenancy.md)
- [06 — Sécurité et identité](01-architecture/06-securite-identite.md)
- [07 — Stratégie de données](01-architecture/07-strategie-donnees.md)

## 02 — Domaines

- Organization Management : [domaine](02-domaines/organization/domaine.md) ·
  [règles métier](02-domaines/organization/regles-metier.md)
- Farm Management : [domaine](02-domaines/farm-management/domaine.md) ·
  [règles métier](02-domaines/farm-management/regles-metier.md)
- Customer Relationship Management : [domaine](02-domaines/crm/domaine.md) ·
  [règles métier](02-domaines/crm/regles-metier.md)
- Sales Management : [domaine](02-domaines/sales/domaine.md) ·
  [règles métier](02-domaines/sales/regles-metier.md)

> Ces documents décrivent le modèle **cible**. Aucune de ces règles n'est implémentée à ce stade.

## 03 — Parcours métier

- [01 — De la création d'organisation à la commande confirmée](03-parcours-metier/01-organisation-a-commande-confirmee.md)

## 04 — Conventions

- [01 — Conventions de documentation](04-conventions/01-conventions-documentation.md)
- [02 — Conventions API](04-conventions/02-conventions-api.md)
- [03 — Conventions des événements](04-conventions/03-conventions-evenements.md)
- [04 — Conventions de gestion des erreurs](04-conventions/04-conventions-erreurs.md)
- [05 — Definition of Done](04-conventions/05-definition-of-done.md)

## 05 — Développement

### Mise en route

- [01 — Prérequis](05-developpement/01-prerequis.md)
- [02 — Installation locale](05-developpement/02-installation-locale.md)
- [03 — Commandes développeur](05-developpement/03-commandes.md)

### Infrastructure locale

- [04 — PostgreSQL local](05-developpement/04-postgresql-local.md)
- [05 — Keycloak local](05-developpement/05-keycloak-local.md)
- [06 — Kafka local](05-developpement/06-kafka-local.md)
- [07 — Environnement Docker Compose](05-developpement/07-docker-compose.md)
- [08 — Dépannage](05-developpement/08-depannage.md)

### Applications

- [09 — Services backend](05-developpement/09-services-backend.md)
- [10 — Frontend web-admin](05-developpement/10-frontend.md)

### Qualité et exploitation

- [11 — Tests](05-developpement/11-tests.md)
- [12 — Qualité de code](05-developpement/12-qualite-code.md)
- [13 — Intégration continue](05-developpement/13-ci.md)
- [14 — Observabilité](05-developpement/14-observabilite.md)
- [15 — Variables d'environnement](05-developpement/15-variables-environnement.md)

## ADR (Architecture Decision Records)

### Architecture et conception

- [ADR-0001 — Stratégie multi-tenant](adr/ADR-0001-strategie-multi-tenant.md)
- [ADR-0002 — Communications synchrones (REST / gRPC)](adr/ADR-0002-communications-synchrones.md)
- [ADR-0003 — Kafka pour la communication asynchrone](adr/ADR-0003-kafka.md)
- [ADR-0004 — Keycloak, JWT et propagation de l'identité](adr/ADR-0004-keycloak-et-jwt.md)
- [ADR-0005 — Monorepo avec déploiements indépendants](adr/ADR-0005-monorepo.md)
- [ADR-0006 — Cohérence immédiate et cohérence à terme](adr/ADR-0006-coherence-distribuee.md)
- [ADR-0007 — Database per service](adr/ADR-0007-database-per-service.md)
- [ADR-0008 — Conventions des événements métier](adr/ADR-0008-evenements-metier.md)
- [ADR-0009 — Documentation en français](adr/ADR-0009-documentation-francaise.md)

### Choix techniques du bootstrap

- [ADR-0010 — Java 21 et Spring Boot 4.1](adr/ADR-0010-java-et-spring-boot.md)
- [ADR-0011 — Maven plutôt que Gradle](adr/ADR-0011-maven.md)
- [ADR-0012 — Node.js 24 et npm](adr/ADR-0012-node-et-npm.md)
- [ADR-0013 — Stack frontend Vue.js](adr/ADR-0013-frontend-vue.md)
- [ADR-0014 — Outils de qualité de code](adr/ADR-0014-outils-qualite.md)
- [ADR-0015 — Make comme interface de commandes](adr/ADR-0015-commandes-make.md)
- [ADR-0016 — Stratégie d'observabilité](adr/ADR-0016-observabilite.md)
- [ADR-0017 — Distribution Kafka locale](adr/ADR-0017-kafka-local.md)
- [ADR-0018 — Organisation de Docker Compose](adr/ADR-0018-docker-compose.md)
- [ADR-0019 — Format des événements et nommage des topics](adr/ADR-0019-format-evenements-et-topics.md)
- [ADR-0020 — Transactional Outbox par polling](adr/ADR-0020-transactional-outbox.md)
- [ADR-0021 — Adhésions et propagation des droits](adr/ADR-0021-adhesions-et-propagation-des-droits.md)
- [ADR-0022 — Tenant courant et fiabilité des consommateurs](adr/ADR-0022-tenant-courant-et-consommateurs.md)
- [ADR-0023 — Authentification du frontend](adr/ADR-0023-authentification-frontend.md)

## Documents hors `docs/`

- [README.md](../README.md) — présentation et démarrage rapide
- [SECURITY.md](../SECURITY.md) — politique de sécurité
- [AGENTS.md](../AGENTS.md) — consignes pour les agents IA
- [contracts/README.md](../contracts/README.md) — contrats d'interface
- [infrastructure/README.md](../infrastructure/README.md) — déploiement (hors périmètre)
- [libraries/README.md](../libraries/README.md) — pourquoi aucune bibliothèque partagée

## Décisions ouvertes

Chaque document liste ses propres points ouverts dans une section dédiée. Les principaux sujets non
tranchés :

| Sujet | Où |
|---|---|
| Initialisation de Git et choix du fournisseur CI | [13-ci.md](05-developpement/13-ci.md) |
| Propagation des droits (claims JWT ou projections locales) | [ADR-0004](adr/ADR-0004-keycloak-et-jwt.md) |
| Introduction de la stack d'observabilité | [ADR-0016](adr/ADR-0016-observabilite.md) |
| Gestion des secrets réels | [15-variables-environnement.md](05-developpement/15-variables-environnement.md) |
| Cible de déploiement | [infrastructure/README.md](../infrastructure/README.md) |
