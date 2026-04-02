# ADR-0003 — Kafka pour la communication asynchrone

## Statut

**Accepted**

## Contexte

Les bounded contexts d'AgriFlow doivent se propager des changements d'état sans imposer de couplage
synchrone systématique, pour tout ce qui ne nécessite pas une réponse immédiate (voir
[ADR-0006](ADR-0006-coherence-distribuee.md)). Un mécanisme de messagerie événementielle est nécessaire.

## Décision

**Kafka** est retenu comme plateforme d'événements métier pour AgriFlow ERP.

Usages retenus :

- Propager les changements d'état entre bounded contexts (ex. `OrganizationCreated`, `HarvestRecorded`).
- Alimenter des projections locales en lecture seule dans les services consommateurs.
- Déclencher des notifications (consommées par le futur `notification-service`).
- Mettre à jour des modèles de lecture / tableaux de bord.
- Découpler les traitements ne nécessitant pas de réponse immédiate.

Le catalogue des événements du MVP et leurs conventions sont détaillés dans
[04-conventions/03-conventions-evenements.md](../04-conventions/03-conventions-evenements.md).

## Alternatives envisagées

| Alternative | Raison de non-retenue |
|---|---|
| RabbitMQ (ou autre broker de messages classique) | Kafka apporte un historique durable des événements (rejouabilité), utile pour reconstruire des projections locales et pour l'auditabilité métier attendue dans le MVP ; RabbitMQ reste pertinent pour de la file de tâches pure, ce qui n'est pas le besoin principal ici. |
| Appels HTTP asynchrones (webhooks) entre services | Pas de garantie de livraison ni de rejouabilité comparable ; gestion de la résilience (retry, DLQ) à réimplémenter manuellement pour chaque service. |
| Pas de bus d'événements, tout en synchrone | Contredit la volonté explicite de découpler les services et de ne pas généraliser gRPC/REST pour tout échange ; créerait une chaîne de dépendances synchrones fragile. |

## Conséquences

### Avantages

- Découplage réel entre producteurs et consommateurs d'événements.
- Historique rejouable, utile pour reconstruire une projection locale ou pour l'audit.
- Permet d'introduire progressivement de nouveaux consommateurs (ex. `notification-service`,
  `Search and Reporting` futur) sans modifier les producteurs existants.

### Risques

- Complexité opérationnelle d'un cluster Kafka, à mettre en regard des volumes visés (voir
  [00-cadrage/04-hypotheses-volumetrie.md](../00-cadrage/04-hypotheses-volumetrie.md)) — jugée
  raisonnable et maîtrisable à cette échelle, mais réelle.
- Risque de traitement dupliqué ou en désordre des événements si les consommateurs ne sont pas conçus de
  façon idempotente — mitigation prévue via **Idempotent Consumer** dans les phases suivantes (voir
  [ADR-0008](ADR-0008-evenements-metier.md)).
- Nécessite une discipline de versionnement des schémas d'événements pour éviter de casser des
  consommateurs existants lors d'évolutions.

## Décisions ouvertes

- Mode de déploiement de Kafka (auto-hébergé vs service managé) — non tranché, hors périmètre de cadrage
  fonctionnel.
