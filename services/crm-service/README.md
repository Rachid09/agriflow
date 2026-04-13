# crm-service

Microservice du bounded context **Customer Relationship Management**.

| Élément | Valeur |
|---|---|
| Port | 8083 |
| Base de données | `crm_db` |
| Utilisateur PostgreSQL | `crm_user` |

## Responsabilités

Prospects, conversion en client, fiches client.

Voir [le domaine](../../docs/02-domaines/crm/domaine.md)
et [les règles métier](../../docs/02-domaines/crm/regles-metier.md).

## État : implémenté (phase 4)

Toute requête métier porte `X-Tenant-Id`, vérifié contre la projection des adhésions
([ADR-0022](../../docs/adr/ADR-0022-tenant-courant-et-consommateurs.md)). Écriture : `ORG_ADMIN` ou
`SALES_MANAGER`, organisation active (RG-CRM-03).

| Fonctionnalité | Endpoint | Événement |
|---|---|---|
| Créer / lister / consulter un prospect | `POST`, `GET /api/v1/leads[?status=]`, `GET /{id}` | — |
| Qualifier / marquer perdu | `POST /api/v1/leads/{id}/qualify`, `/lose` | — |
| Convertir en client (RG-CRM-01) | `POST /api/v1/leads/{id}/convert` | `LeadConverted`, `CustomerCreated` |
| Créer / lister / consulter un client | `POST`, `GET /api/v1/customers`, `GET /{id}` | `CustomerCreated` |

**Consomme** les 6 événements d'`organization-service` (projections, consommateur idempotent, retry, DLT).

## Commandes

Toutes les commandes s'exécutent depuis ce répertoire. Le service est **indépendamment constructible**.

```bash
../mvnw clean test                 # tests unitaires (aucune infrastructure requise)
../mvnw spring-boot:run            # démarrage
../mvnw spotless:apply             # formatage
../mvnw verify -Pintegration       # tests d'intégration (Docker requis)

# Image Docker — le contexte est services/ (POM parent partagé)
docker build -f Dockerfile -t agriflow/crm-service:dev ..
```

## Endpoints techniques

| Endpoint | Accès |
|---|---|
| `/actuator/health` | public |
| `/actuator/health/liveness` | public |
| `/actuator/health/readiness` | public |
| `/actuator/metrics` | authentifié |
| `/swagger-ui.html` | public (vide : aucune API métier) |

Toute autre route exige un JWT valide émis par Keycloak.

## Base de données

Ce service accède **exclusivement** à `crm_db`, avec son propre utilisateur PostgreSQL
([ADR-0001](../../docs/adr/ADR-0001-strategie-multi-tenant.md)). Il ne reçoit jamais les identifiants
d'une autre base — propriété vérifiable par `make verifier-isolation`.

Flyway est configuré mais **aucune migration n'existe** : le bootstrap ne crée aucune table.

## Documentation

- [Guide des services backend](../../docs/05-developpement/09-services-backend.md)
- [Sécurité et identité](../../docs/01-architecture/06-securite-identite.md)
