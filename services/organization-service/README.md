# organization-service

Microservice du bounded context **Organization Management**.

| Élément | Valeur |
|---|---|
| Port | 8081 |
| Base de données | `organization_db` |
| Utilisateur PostgreSQL | `organization_user` |

## Responsabilités

Création des organisations, gestion des tenants, adhésions (`Membership`), rôles métier, invitations, activation/suspension, paramètres, futurs abonnements SaaS.

Voir [le domaine](../../docs/02-domaines/organization/domaine.md)
et [les règles métier](../../docs/02-domaines/organization/regles-metier.md).

## État : squelette technique

**Aucune fonctionnalité métier n'est implémentée.** Ce service contient uniquement le socle technique :
démarrage Spring Boot, endpoints de santé, validation locale des JWT, correlation ID, gestion des
erreurs techniques, journalisation structurée.

Il n'existe aucune entité, aucune migration métier, aucun endpoint REST métier, aucun producteur ou
consommateur Kafka.

## Commandes

Toutes les commandes s'exécutent depuis ce répertoire. Le service est **indépendamment constructible**.

```bash
../mvnw clean test                 # tests unitaires (aucune infrastructure requise)
../mvnw spring-boot:run            # démarrage
../mvnw spotless:apply             # formatage
../mvnw verify -Pintegration       # tests d'intégration (Docker requis)

# Image Docker — le contexte est services/ (POM parent partagé)
docker build -f Dockerfile -t agriflow/organization-service:dev ..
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

Ce service accède **exclusivement** à `organization_db`, avec son propre utilisateur PostgreSQL
([ADR-0001](../../docs/adr/ADR-0001-strategie-multi-tenant.md)). Il ne reçoit jamais les identifiants
d'une autre base — propriété vérifiable par `make verifier-isolation`.

Flyway est configuré mais **aucune migration n'existe** : le bootstrap ne crée aucune table.

## Documentation

- [Guide des services backend](../../docs/05-developpement/09-services-backend.md)
- [Sécurité et identité](../../docs/01-architecture/06-securite-identite.md)
