# ADR-0019 — Format des événements et nommage des topics

## Statut

**Accepted**

## Contexte

[ADR-0008](ADR-0008-evenements-metier.md) fixe la structure minimale d'un événement mais laisse ouverts
le format de sérialisation, le nommage des topics et le besoin d'un registre de schémas (Q17).
La publication du premier événement (`OrganizationCreated`) impose de trancher.

## Décision

- **Sérialisation JSON** (UTF-8), clés et valeurs Kafka en chaînes. Pas de Schema Registry à ce stade.
- **Enveloppe commune** à tous les événements :

  | Champ | Rôle |
  |---|---|
  | `eventId` | UUID unique, clé de déduplication des consommateurs |
  | `eventType` | ex. `OrganizationCreated` |
  | `schemaVersion` | entier, incrémenté à chaque changement incompatible |
  | `tenantId` | organisation concernée |
  | `occurredAt` | instant ISO-8601 UTC |
  | `correlationId` | repris de la requête HTTP d'origine (`X-Correlation-Id`) |
  | `payload` | données métier minimales (Published Language) |

- **Nommage des topics** : `agriflow.<contexte>.<evenement-en-kebab-case>`, un topic par type
  d'événement. Ex. `agriflow.organization.organization-created`.
- **Clé de message** : identifiant de l'agrégat, pour garantir l'ordre des événements d'un même agrégat.
- **Création des topics** : déclarée par le service producteur (bean `NewTopic`), à partir du contrat
  AsyncAPI du contexte dans [`contracts/asyncapi/`](../../contracts/asyncapi/). La création automatique
  côté broker reste désactivée ([ADR-0017](ADR-0017-kafka-local.md)).
- **Topics de rejet** : suffixe `.dlt` (Dead Letter Topic), créés par le consommateur.

## Alternatives envisagées

| Alternative | Raison de non-retenue |
|---|---|
| Avro / Protobuf + Schema Registry | Composant supplémentaire et outillage de génération ; non justifiés pour une dizaine d'événements. Réévaluable si le versionnement devient difficile (Q17). |
| Un topic par contexte (tous types mélangés) | Oblige chaque consommateur à filtrer les types qu'il ignore et complique les DLQ. |
| CloudEvents | Pertinent pour l'interopérabilité externe, absente du MVP. L'enveloppe retenue en reprend l'esprit. |

## Conséquences

- Les contrats sont lisibles et testables sans outillage.
- Aucune validation de schéma côté broker : la compatibilité repose sur `schemaVersion` et sur les tests.
