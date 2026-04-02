# Contrats d'interface

Ce dossier centralise les **contrats publics** entre bounded contexts. Conformément à
[ADR-0005](../docs/adr/ADR-0005-monorepo.md), les services ne partagent aucun modèle métier sous forme
de bibliothèque : ils s'accordent sur des contrats explicites (Published Language).

| Dossier | Contenu prévu |
|---|---|
| [`openapi/`](openapi/) | Spécifications OpenAPI des API REST |
| [`asyncapi/`](asyncapi/) | Contrats AsyncAPI des événements Kafka |
| [`protobuf/`](protobuf/) | Définitions gRPC (`.proto`) |
| [`events/`](events/) | Schémas JSON des événements métier |

## État actuel

**Aucun contrat n'existe encore.** Le bootstrap ne définit aucune API métier, aucun événement et aucun
service gRPC. Ces dossiers sont créés pour établir l'emplacement conventionnel, conformément aux
exigences de préparation du bootstrap.

## Contrats prévus

| Contrat | Contexte |
|---|---|
| OpenAPI par service | Généré par springdoc, à figer ici une fois les API stabilisées |
| AsyncAPI des événements | `OrganizationCreated`, `HarvestRecorded`, … — voir [conventions](../docs/04-conventions/03-conventions-evenements.md) |
| gRPC réservation de récolte | `sales-service` → `farm-service` — voir [ADR-0002](../docs/adr/ADR-0002-communications-synchrones.md) |

## Principe

Un contrat est un engagement : il doit être versionné et évoluer sans casser les consommateurs
existants. C'est la raison pour laquelle la création automatique de topics Kafka est désactivée — un
topic sans contrat n'a pas de raison d'exister.
