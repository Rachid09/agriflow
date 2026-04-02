# Hypothèses de volumétrie

> **Important** : les chiffres ci-dessous sont des **hypothèses de conception non contractuelles**,
> utilisées pour guider des choix d'architecture raisonnables. Ce ne sont **ni des objectifs commerciaux,
> ni des exigences de charge immédiates**. Ils servent uniquement à éviter deux écueils symétriques : le
> sous-dimensionnement naïf et le surdimensionnement prématuré.

## Hypothèses retenues

- Jusqu'à **1 000 organisations clientes** (tenants).
- Jusqu'à **100 utilisateurs par organisation**.
- **Quelques centaines de requêtes par seconde** au niveau global de la plateforme.
- Une **croissance progressive** (pas de pic massif attendu dès le lancement).
- **Pas de besoin de haute disponibilité multi-région** dans le MVP.

## Conséquences sur les choix d'architecture

- Les volumes envisagés restent compatibles avec une architecture **base partagée par service avec
  `tenant_id`** plutôt qu'une base dédiée par tenant (voir
  [ADR-0001](../adr/ADR-0001-strategie-multi-tenant.md)).
- Pas de besoin, à ce stade, de sharding, de réplication multi-région ou de bases de données distribuées.
- Kafka et un cluster PostgreSQL standard (un par service, potentiellement mutualisés en développement)
  sont suffisants pour ces ordres de grandeur (voir
  [ADR-0003](../adr/ADR-0003-kafka.md) et [ADR-0007](../adr/ADR-0007-database-per-service.md)).
- La haute disponibilité multi-région est explicitement reportée : l'architecture ne doit pas l'empêcher
  à terme, mais ne doit pas non plus être complexifiée pour l'anticiper dès le MVP.

## Décisions ouvertes

- Q2. Ces hypothèses seront à revalider dès qu'un signal réel d'usage (nombre d'organisations inscrites,
  charge observée) sera disponible.
