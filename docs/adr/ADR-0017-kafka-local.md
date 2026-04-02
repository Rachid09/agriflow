# ADR-0017 — Distribution Kafka locale et interface d'administration

## Statut

**Accepted**

## Contexte

[ADR-0003](ADR-0003-kafka.md) retient Kafka comme plateforme d'événements. Il reste à choisir la
distribution utilisée en développement local et l'interface d'inspection associée.

Contraintes : reproductibilité, image officielle ou reconnue, fonctionnement natif sur arm64 (Apple
Silicon), empreinte mémoire raisonnable.

## Décision

### Distribution

**`apache/kafka:4.3.1`** — image officielle Apache, en **mode KRaft** (sans ZooKeeper), broker unique.

### Interface d'administration

**`ghcr.io/kafbat/kafka-ui:v1.5.0`**.

### Création automatique de topics : désactivée

`KAFKA_AUTO_CREATE_TOPICS_ENABLE=false`.

Avec la création automatique, une faute de frappe dans un nom de topic crée silencieusement un topic
inutile au lieu de signaler l'erreur. Le défaut ne se manifeste alors qu'en production, sous la forme
d'un consommateur qui ne reçoit jamais rien. La désactivation transforme cette erreur silencieuse en
échec immédiat et explicite.

Les topics métier seront créés explicitement à partir de contrats déclarés dans
[`contracts/asyncapi/`](../../contracts/asyncapi/).

### Deux listeners

`kafka:9092` pour les conteneurs, `localhost:9094` pour l'hôte. Cette séparation est nécessaire :
l'adresse annoncée par le broker doit être résolvable à l'identique par le client, et ces deux
contextes réseau ne partagent pas la même résolution de noms.

## Alternatives envisagées

| Alternative | Raison de non-retenue |
|---|---|
| **`bitnami/kafka`** | Très répandue, mais empaquetage tiers avec des conventions de variables propres. L'image officielle Apache réduit les écarts avec la documentation de référence. |
| **`confluentinc/cp-kafka`** | Solide, mais orientée plateforme Confluent, plus lourde, et entraîne vers un écosystème (Schema Registry, Control Center) non retenu à ce stade. |
| **Kafka avec ZooKeeper** | ZooKeeper est déprécié pour Kafka et retiré des versions récentes. Un conteneur supplémentaire pour une architecture en fin de vie. |
| **Redpanda** | Compatible Kafka, plus légère et plus rapide à démarrer. Écartée pour rester sur l'implémentation de référence : le projet ayant une vocation pédagogique, un comportement strictement conforme à Kafka prime sur la légèreté. |
| **`provectuslabs/kafka-ui`** | Interface historiquement la plus utilisée, mais son développement s'est arrêté. `kafbat/kafka-ui` en est le successeur maintenu par une partie de l'équipe d'origine. |
| **Création automatique de topics activée** | Masquerait les erreurs de configuration (voir ci-dessus). |

## Conséquences

### Avantages

- Image officielle Apache, arm64 natif, comportement de référence.
- Mode KRaft : un seul conteneur, démarrage plus rapide, pas de composant déprécié.
- Versions figées dans `.env` : aucune image en `latest`.
- Les erreurs de configuration de topic échouent immédiatement.

### Risques

- **Broker unique** : aucune tolérance de panne, facteur de réplication limité à 1. Configuration
  strictement réservée au développement local ; un environnement partagé exige au minimum trois
  brokers.
- **PLAINTEXT** : aucun chiffrement ni authentification. Inacceptable hors du poste de développement.
- Kafka est sensible à la saturation disque. Un incident s'est produit pendant le bootstrap : la VM
  Docker étant pleine, le broker s'est arrêté et son volume a dû être recréé. Ce cas est documenté dans
  [le guide de dépannage](../05-developpement/08-depannage.md).
- La désactivation de la création automatique impose de créer explicitement chaque topic — c'est
  précisément l'effet recherché, mais cela demande de la rigueur.

## Décisions ouvertes

- Registre de schémas (Schema Registry) : à évaluer seulement si le versionnement strict des événements
  se révèle nécessaire (voir [ADR-0008](ADR-0008-evenements-metier.md)).
- Configuration de Kafka pour un environnement partagé (réplication, TLS, authentification,
  dimensionnement) : dépend de la cible de déploiement, non définie.
