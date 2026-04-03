# ADR-0020 — Transactional Outbox par polling

## Statut

**Accepted**

## Contexte

Publier sur Kafka dans la même méthode qu'une écriture en base expose à deux défauts
([ADR-0006](ADR-0006-coherence-distribuee.md)) : événement publié pour une transaction annulée, ou
transaction validée sans événement si Kafka est indisponible.

## Décision

- Chaque service producteur possède une table **`outbox_events`** dans **sa propre base**.
- Le cas d'utilisation écrit l'événement dans cette table **dans la même transaction** que l'écriture
  métier. Il ne parle jamais à Kafka.
- Un **relais planifié** (`@Scheduled`) lit les événements non publiés par lot, dans l'ordre de
  création, les envoie à Kafka (envoi synchrone, `acks=all`, producteur idempotent), puis marque
  `published_at`.
- En cas d'échec d'envoi, le relais incrémente `attempts`, enregistre `last_error` et interrompt le
  lot pour préserver l'ordre. Le lot suivant réessaie.
- Garantie obtenue : **au moins une fois**. Les doublons sont absorbés par les consommateurs
  idempotents (déduplication sur `eventId`).
- Les événements publiés sont purgés après une rétention configurable.

## Alternatives envisagées

| Alternative | Raison de non-retenue |
|---|---|
| Change Data Capture (Debezium) | Kafka Connect et un connecteur par base : complexité opérationnelle disproportionnée à ce stade. |
| Transactions Kafka + base (XA / « best effort ») | Pas d'atomicité réelle entre PostgreSQL et Kafka. |
| Publication directe après commit | Perte d'événement si le processus s'arrête entre le commit et l'envoi. |

## Conséquences

- Latence de publication bornée par l'intervalle de polling (1 s par défaut).
- Avec plusieurs instances d'un service, le verrouillage `FOR UPDATE SKIP LOCKED` évite les doubles envois
  concurrents.
