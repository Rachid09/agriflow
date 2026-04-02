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

## Décisions ouvertes

- Q16. Convention exacte de versionnement d'API (chemin vs en-tête) — à trancher à l'implémentation, sans
  impact architectural majeur identifié pour l'instant.
