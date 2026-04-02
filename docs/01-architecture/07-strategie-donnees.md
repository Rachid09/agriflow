# Stratégie de données

## Database per service

Chaque microservice possède sa propre base de données logique, son propre utilisateur PostgreSQL et ses
propres migrations. Aucun service n'accède directement à la base d'un autre service. Voir
[ADR-0007](../adr/ADR-0007-database-per-service.md) et [05-multi-tenancy.md](05-multi-tenancy.md) pour le
détail de l'organisation par tenant à l'intérieur de chaque base.

## Pas de partage de modèle entre services

Les classes/entités métier (ex. `UserIdentity`, `Organization`, `Membership` côté `organization-service`)
ne sont **jamais partagées** sous forme de code (pas de librairie commune contenant les entités) avec les
autres services. Un service consommateur qui a besoin d'une information possédée par un autre service :

- l'obtient via une **API (Published Language)** pour une lecture ponctuelle non critique en fraîcheur ; ou
- maintient une **projection locale** minimale (uniquement les champs nécessaires), alimentée par les
  événements Kafka publiés par le service propriétaire.

Dans les deux cas, le service consommateur ne reconstitue **pas** le modèle de domaine complet du service
producteur : il ne retient que ce dont il a besoin, sous sa propre forme.

## Cohérence des données entre services

Voir [ADR-0006](../adr/ADR-0006-coherence-distribuee.md) pour la décision complète.

- **Cohérence immédiate** requise uniquement là où une réponse incertaine casserait le parcours métier :
  la réservation d'une quantité de récolte par `sales-service` auprès de `farm-service` (via gRPC).
- **Cohérence à terme** acceptée partout ailleurs : propagation de la création d'organisation, mise à jour
  de fiches client, alimentation de projections locales, déclenchement de notifications, mise à jour de
  tableaux de bord.

## Polyglot persistence progressive

Aucune hétérogénéité technologique de stockage n'est imposée dès le MVP : PostgreSQL est le choix par
défaut pour tous les services (cohérent avec les volumes visés, voir
[00-cadrage/04-hypotheses-volumetrie.md](../00-cadrage/04-hypotheses-volumetrie.md)). Le choix reste ouvert
service par service si un besoin spécifique apparaît plus tard (ex. moteur de recherche pour Search and
Reporting). Voir [ADR-0007](../adr/ADR-0007-database-per-service.md).

## Décisions ouvertes

- Q8. Introduction éventuelle d'un magasin de données polyglotte (ex. Elasticsearch) au moment du bounded
  context Search and Reporting — non nécessaire pour le MVP.
