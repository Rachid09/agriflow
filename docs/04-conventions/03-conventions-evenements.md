# Conventions des événements métier

Décision correspondante : [ADR-0008](../adr/ADR-0008-evenements-metier.md).

## Nommage

- Les événements sont nommés au **passé** (fait accompli) en anglais : `OrganizationCreated`,
  `HarvestRecorded`, `SaleOrderConfirmed`.
- Un événement décrit un **fait métier**, pas une commande ni une intention.

## Structure minimale attendue

Chaque événement métier doit porter au minimum :

- un identifiant d'événement unique ;
- le **type d'événement** et sa **version de schéma** ;
- le **`tenant_id`** concerné (sauf événements strictement transverses, ex. création d'une organisation
  elle-même) ;
- un **timestamp** ;
- un **Correlation ID** permettant de relier les événements et appels issus d'un même parcours métier
  (prévu pour les phases suivantes, voir [ADR-0006](../adr/ADR-0006-coherence-distribuee.md)) ;
- le **payload métier** minimal nécessaire aux consommateurs (Published Language — pas le modèle interne
  complet du service producteur).

## Format et topics

Enveloppe JSON, nommage `agriflow.<contexte>.<evenement>` : voir
[ADR-0019](../adr/ADR-0019-format-evenements-et-topics.md). Publication via Transactional Outbox :
[ADR-0020](../adr/ADR-0020-transactional-outbox.md).

## Catalogue des événements du MVP

Publiés : `OrganizationCreated`, `OrganizationSuspended`, `OrganizationReactivated`, `MembershipCreated`,
`MembershipRolesChanged`, `MembershipRevoked`, `PlotCreated`, `CropCycleStarted`, `HarvestRecorded`, `LeadConverted`, `CustomerCreated`.
Consommation (projections, idempotence, retry, DLT) : [ADR-0022](../adr/ADR-0022-tenant-courant-et-consommateurs.md). Les trois derniers ajouts sont justifiés par
[ADR-0021](../adr/ADR-0021-adhesions-et-propagation-des-droits.md).

| Événement | Producteur | Consommateurs envisagés |
|---|---|---|
| `OrganizationCreated` | organization-service | farm-service, crm-service, sales-service, notification-service |
| `MembershipCreated` | organization-service | notification-service, projections locales éventuelles |
| `OrganizationSuspended` | organization-service | farm-service, crm-service, sales-service |
| `OrganizationReactivated` | organization-service | farm-service, crm-service, sales-service |
| `MembershipRolesChanged` | organization-service | farm-service, crm-service, sales-service (projections) |
| `MembershipRevoked` | organization-service | farm-service, crm-service, sales-service (projections) |
| `PlotCreated` | farm-service | — (interne / futur reporting) |
| `CropCycleStarted` | farm-service | — (interne / futur reporting) |
| `HarvestRecorded` | farm-service | sales-service (projection de disponibilité) |
| `HarvestReserved` | farm-service | sales-service, notification-service |
| `LeadConverted` | crm-service | notification-service |
| `CustomerCreated` | crm-service | sales-service (projection locale) |
| `SaleOrderSubmitted` | sales-service | notification-service |
| `SaleOrderConfirmed` | sales-service | notification-service, farm-service (information) |
| `SaleOrderRejected` | sales-service | notification-service |

## Mécanismes prévus pour les phases suivantes (non implémentés dans le MVP)

Ces mécanismes sont **anticipés dans la documentation** mais **non requis pour le MVP** ; ils seront
introduits progressivement pour renforcer la fiabilité de l'événementiel :

- **Transactional Outbox** — garantir l'atomicité entre écriture métier et publication d'événement.
- **Idempotent Consumer** — tolérer la réception dupliquée d'un même événement.
- **Retry avec backoff** — gérer les échecs transitoires de consommation.
- **Dead Letter Queue** — isoler les événements en échec persistant.
- **Versionnement des événements** — faire évoluer un schéma d'événement sans casser les consommateurs
  existants.
- **Correlation ID** — traçabilité de bout en bout d'un parcours métier.
- **Saga** — coordination de processus métier distribués complexes (au-delà du cas de réservation traité
  en synchrone).

## Décisions ouvertes

- Q17. Registre de schémas d'événements (ex. Schema Registry) — à évaluer seulement si le besoin de
  versionnement strict se confirme.
