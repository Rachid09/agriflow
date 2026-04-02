# ADR-0008 — Conventions des événements métier

## Statut

**Accepted** pour le nommage, la structure minimale et le catalogue d'événements du MVP.
**Proposed** pour les mécanismes avancés (Outbox, Idempotent Consumer, Retry, DLQ, versionnement,
Correlation ID, Saga), anticipés mais non implémentés dans le MVP.

## Contexte

La communication asynchrone via Kafka (voir [ADR-0003](ADR-0003-kafka.md)) nécessite des conventions
communes pour rester exploitable à mesure que le nombre de services et d'événements augmente.

## Décision

- **Nommage** : les événements sont nommés au passé, en anglais, décrivant un fait métier accompli
  (`OrganizationCreated`, `HarvestRecorded`, `SaleOrderConfirmed`).
- **Structure minimale** : identifiant d'événement, type et version de schéma, `tenant_id` (sauf cas
  transverses), timestamp, Correlation ID (prévu), payload métier minimal (Published Language).
- **Catalogue du MVP** : voir
  [04-conventions/03-conventions-evenements.md](../04-conventions/03-conventions-evenements.md) pour la
  liste complète producteur/consommateurs.
- **Mécanismes de fiabilisation prévus pour les phases suivantes**, non implémentés dans le MVP :
  Transactional Outbox, Idempotent Consumer, Retry avec backoff, Dead Letter Queue, versionnement des
  événements, Correlation ID, Saga pour les processus distribués.

## Alternatives envisagées

| Alternative | Raison de non-retenue |
|---|---|
| Implémenter tous les mécanismes de fiabilisation dès le MVP | Effort disproportionné par rapport aux volumes et à la maturité actuelle du projet ; ces mécanismes sont mieux introduits progressivement, une fois les premiers flux événementiels réels en place et observés. |
| Événements nommés comme des commandes (ex. `CreateOrganization`) | Confondrait événement (fait accompli, découplé) et commande (intention, généralement synchrone) — contraire aux pratiques standards de conception événementielle et source de confusion sur le contrat sémantique. |

## Conséquences

### Avantages

- Cohérence de nommage et de structure facilitant la compréhension et l'ajout de nouveaux consommateurs.
- Trajectoire claire vers la fiabilisation progressive sans bloquer le démarrage du MVP.

### Risques

- Tant que les mécanismes de fiabilisation ne sont pas implémentés, le système reste vulnérable à des
  pertes d'événements en cas d'incident (pas d'Outbox), à des traitements dupliqués (pas d'Idempotent
  Consumer), et à une difficulté de traçabilité (pas de Correlation ID). Ce risque est accepté
  temporairement pour le MVP et doit être adressé avant une mise en production réelle à grande échelle.

## Décisions ouvertes

- Priorisation et calendrier d'introduction des mécanismes de fiabilisation — non tranchés.
- Q17 (voir [03-conventions-evenements.md](../04-conventions/03-conventions-evenements.md)) : besoin d'un
  registre de schémas d'événements.
