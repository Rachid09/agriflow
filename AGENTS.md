# Consignes pour les agents (IA) travaillant sur AgriFlow ERP

Ce fichier s'adresse à tout agent ou assistant IA (Claude, autre) intervenant sur ce dépôt.

## Nature du projet

AgriFlow ERP est un ERP/CRM SaaS multi-tenant pour organisations agricoles, construit en microservices
dans un monorepo, sans ERP Core monolithique. Voir [docs/README.md](docs/README.md) pour l'index complet.

## État actuel

Le **bootstrap technique est terminé** : quatre projets Spring Boot (`api-gateway`,
`organization-service`, `farm-service`, `crm-service`), une application Vue.js (`web-admin`), une
infrastructure locale Docker Compose (PostgreSQL, Keycloak, Kafka), une chaîne de qualité et des tests.

**Première tranche verticale métier implémentée** dans `organization-service` : création et
consultation d'organisations (`POST /api/v1/organizations`, `GET /{id}`, `GET /by-code/{code}`), avec
migration Flyway, sécurité PLATFORM_ADMIN et 95 tests unitaires.

**Socle événementiel implémenté** dans `organization-service` : Transactional Outbox (table
`outbox_events`, relais planifié) et publication de `OrganizationCreated` sur Kafka
([ADR-0019](docs/adr/ADR-0019-format-evenements-et-topics.md),
[ADR-0020](docs/adr/ADR-0020-transactional-outbox.md)). Aucun consommateur n'existe encore.

**Phase 2 implémentée** : `Membership`, invitations, rôles métier, suspension/réactivation, et leurs
événements ([ADR-0021](docs/adr/ADR-0021-adhesions-et-propagation-des-droits.md)). Nouveau code non
couvert par des tests à ce stade, à la demande de l'utilisateur.

**Phase 3 implémentée** dans `farm-service` : parcelles, cycles de culture, récoltes, filtrage par
tenant (`X-Tenant-Id` vérifié contre la projection des adhésions), outbox (`PlotCreated`,
`CropCycleStarted`, `HarvestRecorded`) et consommateur idempotent avec retry et DLT
([ADR-0022](docs/adr/ADR-0022-tenant-courant-et-consommateurs.md)). Sans tests dédiés à ce stade.

**Phase 4 implémentée** dans `crm-service` : prospects (création, qualification, perte, conversion),
clients (conversion ou création directe, Q12), même filtrage par tenant et mêmes consommateurs que
`farm-service`, outbox (`LeadConverted`, `CustomerCreated`). Sans tests dédiés à ce stade.

**Non implémenté** : modification et suppression d'organisation, réservation de récolte (gRPC),
`sales-service`, `notification-service`. `sales-service` et `notification-service` n'existent pas.

Ne pas étendre ce périmètre sans demande explicite de l'utilisateur.

## Commandes utiles

`make aide` liste tout. Principales : `make verifier-prerequis`, `make infra-demarrer`, `make sante`,
`make tests`, `make verifier`, `make verifier-isolation`.

Voir [docs/05-developpement/03-commandes.md](docs/05-developpement/03-commandes.md).

## Règles impératives

1. **Langue** : toute documentation doit être rédigée en français (voir
   [docs/04-conventions/01-conventions-documentation.md](docs/04-conventions/01-conventions-documentation.md)
   et [ADR-0009](docs/adr/ADR-0009-documentation-francaise.md)).
2. **Pas d'ERP Core monolithique** : chaque capacité métier est portée par un microservice dédié,
   indépendamment construisible et déployable.
3. **Un service = une base de données** : aucun service n'accède directement à la base d'un autre service
   (voir [ADR-0007](docs/adr/ADR-0007-database-per-service.md)).
4. **Pas de partage de modèles/entités entre services** : les échanges se font via API (Published Language)
   ou événements Kafka, jamais par import de classes ou d'entités d'un autre service.
5. **Identité** : Keycloak gère l'authentification (OAuth2/OIDC, JWT, sessions, mots de passe). Aucun
   service métier ne doit réinventer cette responsabilité (voir
   [docs/01-architecture/06-securite-identite.md](docs/01-architecture/06-securite-identite.md)).
6. **Ne pas ajouter de technologie non justifiée** : toute nouvelle technologie doit être justifiée et,
   si elle est structurante, faire l'objet d'un ADR dans [docs/adr/](docs/adr/).
7. **Ne pas prétendre qu'une fonctionnalité est développée** si elle ne l'est pas réellement.
8. **Ne jamais committer automatiquement** sans demande explicite de l'utilisateur.
9. **Vérifier les liens relatifs** entre documents avant de considérer une tâche de documentation terminée.
10. **Exécuter réellement les vérifications** (`make tests`, `make verifier`, `make sante`) plutôt que
    d'affirmer qu'une configuration devrait fonctionner. Si une vérification est impossible, l'indiquer
    explicitement avec la commande à exécuter.
11. **Aucun secret réel** dans le dépôt. Les valeurs de `.env.example` sont des valeurs de
    développement local, préfixées `dev_only_`.

## Où chercher le contexte

- Décisions déjà tranchées : [docs/adr/](docs/adr/) (statut `Accepted`).
- Décisions encore ouvertes : section "Décisions ouvertes" de chaque document concerné, et ADR au statut
  `Proposed`.
- Règles métier par domaine : `docs/02-domaines/<domaine>/regles-metier.md`.
