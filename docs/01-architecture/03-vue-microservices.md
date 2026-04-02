# Vue microservices

## Ordre de construction

1. **organization-service**
2. **farm-service**
3. **crm-service**
4. **sales-service**
5. **notification-service** (introduit une fois les 4 services métier en place, avec NestJS, à titre
   d'exercice de consommation asynchrone d'événements — voir précision ci-dessous)

## Description des services

### organization-service

- **Bounded context** : Organization Management.
- **Responsabilités** : création des organisations, gestion des tenants, gestion des `Membership` entre
  utilisateurs et organisations, rôles métier dans une organisation, invitations, activation/suspension
  des organisations, paramètres d'organisation, futurs abonnements SaaS.
- **Ne gère pas** : l'authentification, les mots de passe, les sessions, les refresh tokens (délégués à
  Keycloak).
- **Base de données** : `organization_db` (voir [05-multi-tenancy.md](05-multi-tenancy.md)).

### farm-service

- **Bounded context** : Farm Management.
- **Responsabilités** : parcelles, cycles de culture, récoltes, vérification/réservation de quantité
  disponible pour Sales Management.
- **Base de données** : `farm_db`.

### crm-service

- **Bounded context** : Customer Relationship Management.
- **Responsabilités** : prospects, conversion de prospect en client, fiches client.
- **Base de données** : `crm_db`.

### sales-service

- **Bounded context** : Sales Management.
- **Responsabilités** : commandes de vente, réservation de production (via `farm-service`), confirmation
  ou rejet de commande.
- **Base de données** : `sales_db`.

### notification-service (après les 4 premiers)

- **Objectif** : pratiquer la consommation asynchrone d'événements Kafka (notifications aux utilisateurs
  suite à des événements métier : invitation reçue, commande confirmée, etc.).
- **Technologie proposée** : NestJS — choisi ici spécifiquement pour diversifier la stack et pratiquer un
  écosystème différent (Node.js) sur un service non critique en cohérence immédiate, où l'impact d'un
  choix technologique différent reste limité.
- Ce service reste dans le **backlog immédiat** (juste après les 4 premiers), pas dans le périmètre des
  "trois premiers microservices".

## Exigences communes à chaque microservice

Chaque microservice doit disposer de :

- son propre projet (répertoire dédié dans le monorepo) ;
- son propre fichier de build ;
- sa propre configuration ;
- sa propre image Docker ;
- sa propre base de données ;
- son propre utilisateur de base de données ;
- ses propres migrations ;
- ses propres tests ;
- sa propre documentation ;
- la possibilité d'être construit et déployé indépendamment des autres services.

Le fait d'être dans un **monorepo** ne doit pas imposer un déploiement commun : chaque service a son
propre pipeline de build/déploiement (voir [ADR-0005](../adr/ADR-0005-monorepo.md)).

## Diagramme de dépendances

```mermaid
flowchart LR
    KC[Keycloak]
    OM[organization-service]
    FM[farm-service]
    CRM[crm-service]
    SM[sales-service]
    NS[notification-service\n·backlog immédiat·]

    KC -.JWT.-> OM
    KC -.JWT.-> FM
    KC -.JWT.-> CRM
    KC -.JWT.-> SM

    OM -- événements --> FM
    OM -- événements --> CRM
    OM -- événements --> SM

    FM -- "gRPC (réservation)" --> SM
    FM -- événements --> SM
    CRM -- événements --> SM

    OM -. événements .-> NS
    FM -. événements .-> NS
    CRM -. événements .-> NS
    SM -. événements .-> NS
```

## Décisions ouvertes

- Q4. Choix technologique définitif de `farm-service`, `crm-service`, `sales-service` (Java/Spring Boot
  supposé cohérent avec `UserIdentity`/Membership en Java mentionné dans les contraintes, mais non
  formellement tranché ici pour tous les services) — à documenter dans un ADR ultérieur si nécessaire.
