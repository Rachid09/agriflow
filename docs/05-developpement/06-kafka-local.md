# Kafka local

## Configuration retenue

Kafka fonctionne en **mode KRaft** (sans ZooKeeper), avec un broker unique adapté au développement
local. Voir [ADR-0003](../adr/ADR-0003-kafka.md) et
[ADR-0017](../adr/ADR-0017-kafka-local.md).

| Élément | Valeur |
|---|---|
| Image | `apache/kafka:4.3.1` (officielle Apache, arm64 natif) |
| Depuis un conteneur | `kafka:9092` |
| Depuis l'hôte | `localhost:9094` |
| Interface d'inspection | http://localhost:8090 |

Deux listeners distincts sont configurés car l'adresse d'un broker doit être joignable **à l'identique**
par le client : `kafka:9092` n'est résolvable que dans le réseau Docker, `localhost:9094` que depuis
l'hôte.

## Création automatique de topics désactivée

`KAFKA_AUTO_CREATE_TOPICS_ENABLE` est volontairement à `false`.

Raison : avec la création automatique, une faute de frappe dans un nom de topic crée silencieusement un
topic inutile au lieu de signaler l'erreur. Le problème n'apparaît alors qu'en production, lorsqu'un
consommateur n'a jamais rien reçu.

Les topics métier seront créés explicitement, à partir de contrats déclarés dans
[`contracts/asyncapi/`](../../contracts/asyncapi/).

## Aucun topic métier dans le bootstrap

Aucun topic métier n'est créé et aucun événement n'est publié à ce stade : les événements décrits dans
[04-conventions/03-conventions-evenements.md](../04-conventions/03-conventions-evenements.md)
(`OrganizationCreated`, `HarvestRecorded`, etc.) sont **documentés mais non implémentés**.

## Vérifier le broker

```bash
COMPOSE="docker compose --env-file .env -f platform/compose/docker-compose.yml"

# Version et disponibilité
$COMPOSE exec kafka /opt/kafka/bin/kafka-broker-api-versions.sh --bootstrap-server localhost:9092

# Lister les topics (vide dans le bootstrap)
$COMPOSE exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --list
```

`make sante` inclut cette vérification.

## Interface d'inspection

**kafbat/kafka-ui** (http://localhost:8090) permet de visualiser topics, partitions, groupes de
consommateurs et messages.

Ce projet est le successeur maintenu de `provectuslabs/kafka-ui`, dont le développement s'est arrêté
(voir [ADR-0017](../adr/ADR-0017-kafka-local.md)).

## Limites de la configuration locale

| Aspect | Local | Production |
|---|---|---|
| Brokers | 1 | plusieurs |
| Facteur de réplication | 1 | ≥ 3 |
| Sécurité | PLAINTEXT | TLS + authentification |
| Persistance | volume Docker | stockage dédié |

Cette configuration **ne convient pas** à un environnement partagé ou de production. Un broker unique
signifie aucune tolérance de panne.

## Mécanismes de fiabilité prévus

Les mécanismes suivants sont documentés dans
[ADR-0008](../adr/ADR-0008-evenements-metier.md) mais **non implémentés** : Transactional Outbox,
Idempotent Consumer, Retry avec backoff, Dead Letter Queue, versionnement des événements, Saga.

Ils seront introduits avec les premiers flux événementiels réels.
