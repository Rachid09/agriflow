# Context Map

Cette carte utilise le vocabulaire DDD standard : **Open Host Service (OHS)**, **Published Language (PL)**,
**Upstream (U) / Downstream (D)**, **Customer/Supplier**, **Anti-Corruption Layer (ACL)**. Aucun modèle ni
entité métier n'est partagé entre contextes : tous les échanges passent par une Published Language (API ou
schéma d'événement).

## Diagramme

```mermaid
flowchart TB
    KC["Keycloak (système externe)\nIdentity Provider\nOAuth2 / OIDC / JWT"]

    OM["Organization Management\n(organization-service)\nCore Domain"]
    FM["Farm Management\n(farm-service)\nCore Domain"]
    CRM["Customer Relationship Management\n(crm-service)\nCore Domain"]
    SM["Sales Management\n(sales-service)\nCore Domain"]

    KC -->|"JWT (claims) — Published Language\nvalidé localement par chaque service"| OM
    KC -->|JWT| FM
    KC -->|JWT| CRM
    KC -->|JWT| SM

    OM -->|"OHS + événements (Published Language)\nOrganizationCreated, MembershipCreated,\nOrganizationSuspended\nU (Organization) → D"| FM
    OM -->|OHS + événements\nU → D| CRM
    OM -->|OHS + événements\nU → D| SM

    FM -->|"Customer/Supplier\nHarvestRecorded, HarvestReserved\nU (Farm) → D (Sales)\nsynchrone gRPC pour la réservation"| SM
    CRM -->|"Customer/Supplier\nCustomerCreated (événement)\nU (CRM) → D (Sales)"| SM
```

## Lecture des relations

### Keycloak → tous les services

- Keycloak est un **système externe**, pas un bounded context métier AgriFlow.
- Relation de type **Open Host Service** : Keycloak expose une Published Language standard (JWT
  OAuth2/OIDC) que chaque service consomme.
- Chaque service valide **localement** le JWT (signature, expiration, claims) sans appel réseau à
  Keycloak à chaque requête. Voir [ADR-0004](../adr/ADR-0004-keycloak-et-jwt.md).

### Organization Management → Farm Management / CRM / Sales Management

- **Organization Management est upstream** : il est la source de vérité du tenant et des adhésions.
- Relation **Open Host Service** (API de lecture) + **Published Language** (événements Kafka :
  `OrganizationCreated`, `MembershipCreated`, `OrganizationSuspended`).
- Les services downstream ne répliquent pas le modèle d'`Organization` ou de `Membership` : ils
  conservent uniquement les identifiants nécessaires (`tenant_id`, `user_id`) et, si besoin, des
  **projections locales** minimales alimentées par événements.

### Farm Management ↔ Sales Management

- Relation **Customer/Supplier** : Sales Management (client) dépend de Farm Management (fournisseur) pour
  connaître et réserver la production disponible.
- Deux canaux, selon le besoin de réponse immédiate :
  - **Asynchrone (Kafka)** pour propager la disponibilité (`HarvestRecorded`) — cohérence à terme
    acceptable pour l'information descriptive.
  - **Synchrone (gRPC)** pour la vérification et la réservation d'une quantité au moment de la commande,
    qui exige une réponse immédiate (voir [ADR-0002](../adr/ADR-0002-communications-synchrones.md)).

### CRM ↔ Sales Management

- Relation **Customer/Supplier** : Sales Management a besoin des fiches client existantes.
- Propagation principalement asynchrone (`CustomerCreated`, `LeadConverted`) pour alimenter une
  projection locale légère côté Sales, évitant un appel synchrone à chaque création de commande pour de
  la donnée descriptive.

## Anti-Corruption Layer

Aucun ACL n'est requis dans le MVP : les seuls systèmes externes sont Keycloak (dont l'intégration est
strictement standardisée par OAuth2/OIDC) et il n'y a pas encore d'intégration avec un système tiers
hétérogène (ERP existant, service tiers propriétaire). Un ACL sera introduit si une intégration future
(ex. connecteur comptable externe) impose de traduire un modèle étranger non aligné avec le langage
ubiquitaire d'AgriFlow.

## Décisions ouvertes

- Q3. Le canal exact utilisé pour la projection locale des fiches client côté `sales-service` (table de
  lecture dédiée alimentée par consumer Kafka) sera précisé au moment de l'implémentation.
