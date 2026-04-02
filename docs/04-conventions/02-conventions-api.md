# Conventions API

Ces conventions s'appliquent aux API REST exposées par les microservices, en cohérence avec
[01-architecture/04-communications.md](../01-architecture/04-communications.md).

## Principes généraux

- **REST/JSON** pour toute API externe (via l'API Gateway) et pour les API synchrones internes simples.
- Chaque API exposée est **documentée en OpenAPI**.
- Toute requête authentifiée porte un **JWT OAuth2/OIDC** émis par Keycloak, transmis dans l'en-tête
  `Authorization: Bearer <token>`.
- Le `tenant_id` n'est jamais déduit uniquement d'un paramètre de requête : il doit être corroboré par la
  vérification d'un `Membership` valide (voir
  [01-architecture/06-securite-identite.md](../01-architecture/06-securite-identite.md)).

## Conventions attendues (à formaliser précisément à l'implémentation)

- Versionnement des API dans le chemin (ex. `/api/v1/...`).
- Pagination standard pour les listes.
- Codes HTTP conformes à leur sémantique standard (voir aussi
  [04-conventions-erreurs.md](04-conventions-erreurs.md)).
- Ressources nommées au pluriel, en anglais (ex. `/organizations`, `/plots`, `/sale-orders`).

## gRPC (cas interne spécifique)

Le seul contrat gRPC identifié à ce stade est l'appel de `sales-service` vers `farm-service` pour la
vérification et la réservation de quantité. Le schéma Protobuf précis sera défini au moment de
l'implémentation, en cohérence avec le modèle conceptuel décrit dans
[02-domaines/farm-management/domaine.md](../02-domaines/farm-management/domaine.md).

## Conventions appliquées (première implémentation)

Ces conventions ont été fixées lors de l'implémentation d'`organization-service` et s'appliquent aux
API suivantes.

### Langue

- **Code, champs d'API et codes d'erreur en anglais** : `code`, `name`, `status`, `createdAt`,
  `updatedAt`, `ORGANIZATION_NOT_FOUND`.
- **Documentation et messages d'erreur destinés à un humain en français.**

### Versionnement

Dans le chemin : `/api/v1/...` (tranche Q16, qui est donc close).

### Réponses d'erreur — RFC 7807

Chaque erreur retourne un `ProblemDetail` enrichi de deux propriétés :

| Propriété | Rôle |
|---|---|
| `errorCode` | Code métier stable, indépendant du code HTTP |
| `correlationId` | Relie la réponse à l'entrée de journal correspondante |

Le champ `type` utilise une **URN** : `urn:agriflow:problem:<identifiant>`. Une URL `https://`
laisserait attendre un document consultable, ce qui imposerait de contrôler et d'héberger un domaine.

Une erreur de validation ajoute une liste `errors`, chaque entrée portant `field` et `message`, afin
que le client puisse corriger tous les champs fautifs en une seule fois.

### Répartition 400 / 422

- **400** — la requête est mal formée : champ absent, format invalide, JSON illisible, UUID incorrect.
- **422** — réservé aux règles métier nécessitant l'état du système (aucune à ce stade).

### Idempotence

Non implémentée. Les conventions actuelles ne l'exigent pas ; elle sera étudiée si un besoin réel
apparaît (rejeu de requête sur réseau instable).

## Décisions ouvertes

- ~~Q16. Convention de versionnement d'API~~ — **tranchée** : versionnement dans le chemin (`/api/v1/`).
- Idempotence des créations : à étudier si un besoin réel se manifeste.
