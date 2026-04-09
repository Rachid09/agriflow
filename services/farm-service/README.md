# farm-service

Microservice du bounded context **Farm Management**.

| Élément | Valeur |
|---|---|
| Port | 8082 |
| Base de données | `farm_db` |
| Utilisateur PostgreSQL | `farm_user` |

## Responsabilités

Parcelles, cycles de culture, récoltes, vérification et réservation de quantité disponible.

Voir [le domaine](../../docs/02-domaines/farm-management/domaine.md)
et [les règles métier](../../docs/02-domaines/farm-management/regles-metier.md).

## État : implémenté (phase 3)

Toute requête métier porte l'en-tête `X-Tenant-Id`, vérifié contre la projection locale des adhésions
([ADR-0022](../../docs/adr/ADR-0022-tenant-courant-et-consommateurs.md)). Écriture : rôles `ORG_ADMIN`
ou `FARM_MANAGER`, organisation active (RG-FARM-05).

| Fonctionnalité | Endpoint | Événement |
|---|---|---|
| Créer / lister / consulter une parcelle | `POST`, `GET /api/v1/plots`, `GET /api/v1/plots/{id}` | `PlotCreated` |
| Démarrer / lister / consulter / clore un cycle | `POST`, `GET /api/v1/crop-cycles[?plotId=]`, `GET /{id}`, `POST /{id}/close` | `CropCycleStarted` |
| Enregistrer / lister / consulter une récolte | `POST`, `GET /api/v1/harvests[?available=true]`, `GET /{id}` | `HarvestRecorded` |

**Consomme** les 6 événements d'`organization-service` pour alimenter les projections `tenants` et
`tenant_members` (consommateur idempotent, retry avec backoff, DLT `<topic>.dlt`).

**Non implémenté** : réservation de quantité (gRPC, phase 5).

## Commandes

Toutes les commandes s'exécutent depuis ce répertoire. Le service est **indépendamment constructible**.

```bash
../mvnw clean test                 # tests unitaires (aucune infrastructure requise)
../mvnw spring-boot:run            # démarrage
../mvnw spotless:apply             # formatage
../mvnw verify -Pintegration       # tests d'intégration (Docker requis)

# Image Docker — le contexte est services/ (POM parent partagé)
docker build -f Dockerfile -t agriflow/farm-service:dev ..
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

Ce service accède **exclusivement** à `farm_db`, avec son propre utilisateur PostgreSQL
([ADR-0001](../../docs/adr/ADR-0001-strategie-multi-tenant.md)). Il ne reçoit jamais les identifiants
d'une autre base — propriété vérifiable par `make verifier-isolation`.

Flyway est configuré mais **aucune migration n'existe** : le bootstrap ne crée aucune table.

## Documentation

- [Guide des services backend](../../docs/05-developpement/09-services-backend.md)
- [Sécurité et identité](../../docs/01-architecture/06-securite-identite.md)
