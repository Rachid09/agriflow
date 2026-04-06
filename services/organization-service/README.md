# organization-service

Microservice du bounded context **Organization Management**.

| Élément | Valeur |
|---|---|
| Port | 8081 |
| Base de données | `organization_db` |
| Utilisateur PostgreSQL | `organization_user` |

## Responsabilités

Gestion des organisations (tenants), des adhésions, des rôles métier, des invitations et du cycle de
vie de l'organisation.

Voir [le domaine](../../docs/02-domaines/organization/domaine.md) et
[les règles métier](../../docs/02-domaines/organization/regles-metier.md).

## État d'avancement

**Implémenté** — première tranche verticale :

| Fonctionnalité | Endpoint |
|---|---|
| Créer une organisation | `POST /api/v1/organizations` |
| Consulter par identifiant | `GET /api/v1/organizations/{organizationId}` |
| Consulter par code | `GET /api/v1/organizations/by-code/{code}` |
| Suspendre / réactiver (PLATFORM_ADMIN) | `POST /api/v1/organizations/{id}/suspend`, `/reactivate` |
| Inviter, lister, révoquer une invitation (ORG_ADMIN) | `POST`/`GET /api/v1/organizations/{id}/invitations`, `POST …/invitations/{invId}/revoke` |
| Accepter une invitation (utilisateur connecté) | `POST /api/v1/invitations/accept` |
| Lister les membres (membre) | `GET /api/v1/organizations/{id}/memberships` |
| Modifier les rôles, révoquer (ORG_ADMIN) | `PUT …/memberships/{mId}/roles`, `POST …/memberships/{mId}/revoke` |
| Mes organisations | `GET /api/v1/memberships/me` |

**Événements** : la création écrit `OrganizationCreated` dans la table `outbox_events`, dans la même
transaction. Un relais planifié le publie sur `agriflow.organization.organization-created`
([ADR-0020](../../docs/adr/ADR-0020-transactional-outbox.md),
contrat [organization-events.yaml](../../contracts/asyncapi/organization-events.yaml)).

| Propriété | Défaut | Rôle |
|---|---|---|
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9094` | Broker (Compose : `SPRING_KAFKA_BOOTSTRAP_SERVERS`) |
| `OUTBOX_RELAY_ENABLED` | `true` | Active le relais |

**Non implémenté** : modification du nom, suppression, listage des organisations.

## Modèle

`Organization` est la **racine du tenant** : son `id` est le `tenantId` du système. La table
`organizations` ne porte donc aucune colonne `tenant_id`.

| Attribut | Règle |
|---|---|
| `id` | UUID généré côté serveur |
| `code` | Obligatoire, unique, normalisé en majuscules, **immuable** (RG-ORG-07 à 09) |
| `name` | Obligatoire, maximum 200 caractères |
| `status` | `ACTIVE` ou `SUSPENDED`, initial `ACTIVE` (RG-ORG-10, 11) |
| `createdAt` / `updatedAt` | Générés côté serveur, en UTC |

Format du code : `^[A-Z0-9]+(?:-[A-Z0-9]+)*$`, de 2 à 32 caractères. Exemples : `ATLAS`,
`FARM-001`, `COOP-CASA-12`.

## Architecture interne

```
domain/          Agrégat, Value Objects, port de repository — aucune dépendance Spring ou JPA
application/     Cas d'utilisation, transactions
infrastructure/  Entité JPA, mapper, adaptateur PostgreSQL
api/             Contrôleur, DTO, gestion des erreurs
technical/       Sécurité, correlation ID, erreurs techniques
config/          Horloge applicative
```

Le modèle de domaine et l'entité JPA sont **deux classes distinctes** : les contraintes techniques de
JPA ne doivent pas dicter la forme du modèle métier, et le domaine reste testable sans base de
données.

## Sécurité

Les trois endpoints exigent le rôle Keycloak **`agriflow-platform-admin`** (RG-ORG-06).

| Situation | Code |
|---|---|
| Aucun jeton, ou jeton invalide | 401 |
| Jeton valide sans le rôle requis | 403 |

Les JWT sont validés **localement** via le JWKS de Keycloak, sans appel réseau par requête
([ADR-0004](../../docs/adr/ADR-0004-keycloak-et-jwt.md)).

> L'accès d'un utilisateur aux organisations dont il est membre sera traité avec `Membership`. Dans
> cette itération, un administrateur plateforme voit toutes les organisations.

## Erreurs

Format RFC 7807, avec un `errorCode` métier stable et le `correlationId`.

| Situation | HTTP | `errorCode` |
|---|---|---|
| Champ invalide, JSON ou UUID mal formé | 400 | `INVALID_REQUEST` |
| Organisation introuvable | 404 | `ORGANIZATION_NOT_FOUND` |
| Code déjà utilisé | 409 | `ORGANIZATION_CODE_ALREADY_USED` |
| Erreur inattendue | 500 | `TECHNICAL_ERROR` |

Les types sont des URN (`urn:agriflow:problem:...`) et non des URL : une URL laisserait attendre un
document consultable, ce qui imposerait de contrôler un domaine.

## Base de données

Migration : `src/main/resources/db/migration/V1__create_organizations_table.sql`.

L'unicité du code est protégée à deux niveaux : vérification applicative (message clair) et
contrainte `UNIQUE` PostgreSQL (écritures concurrentes). Les `CHECK` SQL dupliquent volontairement
les règles du domaine — la base est la dernière ligne de défense.

## Commandes

```bash
../mvnw clean test                 # 89 tests unitaires, sans Docker
../mvnw verify -Pintegration       # 12 tests d'intégration (PostgreSQL via Testcontainers)
../mvnw spring-boot:run            # démarrage
../mvnw spotless:apply             # formatage

docker build -f Dockerfile -t agriflow/organization-service:dev ..
```

## Exemples d'appels

```bash
# Jeton de développement local
TOKEN=$(curl -s -X POST \
  "http://localhost:8180/realms/agriflow/protocol/openid-connect/token" \
  -d "client_id=agriflow-dev-cli" -d "username=dev-admin" \
  -d "password=dev-admin" -d "grant_type=password" | jq -r .access_token)

# Créer
curl -X POST http://localhost:8000/api/v1/organizations \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"code":"coop-casa-12","name":"Cooperative de Casablanca"}'

# Lire par code (insensible à la casse)
curl http://localhost:8000/api/v1/organizations/by-code/coop-casa-12 \
  -H "Authorization: Bearer $TOKEN"
```

## Endpoints techniques

| Endpoint | Accès |
|---|---|
| `/actuator/health` (+ `liveness`, `readiness`) | public |
| `/swagger-ui.html`, `/v3/api-docs` | public |
| tout le reste | JWT requis |

## Documentation

- [Guide des services backend](../../docs/05-developpement/09-services-backend.md)
- [Sécurité et identité](../../docs/01-architecture/06-securite-identite.md)
