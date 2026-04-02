# ADR-0016 — Stratégie d'observabilité du bootstrap

## Statut

**Accepted** pour le niveau retenu et le report de la stack complète.
**Proposed** pour les modalités précises d'introduction ultérieure.

## Contexte

Le bootstrap doit définir un niveau minimal d'observabilité. Les applications doivent au minimum
prévoir des logs exploitables, l'identité du service, l'environnement, un correlation ID, des
endpoints de santé, des métriques et une préparation pour OpenTelemetry.

L'ajout d'une stack complète (OpenTelemetry Collector, Prometheus, Grafana, Loki, Tempo) est autorisé
**uniquement si le résultat reste raisonnablement léger et fiable en local**.

Contraintes matérielles constatées : Docker Desktop dispose de 7,6 Go de RAM et 4 CPU ; la pile
d'infrastructure actuelle consomme déjà environ 4 Go.

## Décision

### Retenu dans le bootstrap

| Capacité | Mise en œuvre |
|---|---|
| Logs structurés | JSON via Logstash Logback Encoder ; format lisible en profil `local` |
| Identité du service | Champ `service` dans chaque entrée |
| Environnement | Champ `environment` dans chaque entrée |
| Correlation ID | Généré ou repris (après validation), propagé, journalisé, renvoyé au client |
| Santé | `/actuator/health` avec sondes `liveness` et `readiness` |
| Métriques | `/actuator/metrics` et `/actuator/prometheus` (Micrometer) |
| Vue d'ensemble | `make sante` et page `/etat-services` du frontend |

### Reporté

La stack OpenTelemetry Collector / Prometheus / Grafana / Loki / Tempo est **reportée**.

OpenTelemetry est **préparé mais désactivé** (`OTEL_SDK_DISABLED=true`) : Spring Boot 4.1 fournit
`spring-boot-starter-opentelemetry`, l'instrumentation pourra être activée sans refonte.

## Justification du report

Ajouter cette stack représenterait environ quatre conteneurs supplémentaires et près de 2 Go de RAM,
sur une machine qui en alloue 7,6 Go à Docker et dont la pile actuelle en consomme déjà 4.

Surtout, **il n'y a rien à observer** : aucune fonctionnalité métier, aucun trafic réel, aucun
événement Kafka publié. Le résultat serait des tableaux de bord vides et des traces sans parcours
métier, au prix d'un démarrage local plus lourd et plus fragile.

La fiabilité de l'infrastructure essentielle (PostgreSQL, Keycloak, Kafka) prime sur l'ajout anticipé
d'outils de supervision. Cette préoccupation s'est confirmée pendant le bootstrap : la saturation du
disque de la VM Docker a provoqué l'arrêt de Kafka. Quatre conteneurs de plus auraient aggravé cette
fragilité.

Le coût d'ajouter cette stack plus tard est faible ; le coût d'une pile locale instable est immédiat et
quotidien.

## Quand l'introduire

Lorsqu'il y aura quelque chose à observer, c'est-à-dire avec les premiers flux métier et événementiels.
Point de décision naturel : l'arrivée de `sales-service` et des premiers événements Kafka réels, qui
créeront un parcours distribué dont le suivi apportera une valeur concrète.

Ordre d'introduction suggéré :

1. **Prometheus + Grafana** — les métriques Micrometer sont déjà exposées, le gain est immédiat.
2. **OpenTelemetry Collector + Tempo** — traces distribuées, utiles dès qu'un parcours traverse
   plusieurs services.
3. **Loki** — agrégation des logs, pertinente quand `docker compose logs` devient insuffisant.

## Alternatives envisagées

| Alternative | Raison de non-retenue |
|---|---|
| **Stack complète dès le bootstrap** | Autorisée sous condition de rester légère et fiable — condition non remplie compte tenu des ressources disponibles et de l'absence de données à observer. |
| **Prometheus + Grafana seulement** | Plus léger, mais produirait des tableaux de bord sans contenu significatif. Reste la première étape recommandée. |
| **Aucune observabilité** | Inacceptable : sans correlation ID ni logs structurés, le débogage d'un système distribué devient très coûteux, et rétrofitter un correlation ID est bien plus difficile que de le prévoir dès le départ. |

## Conséquences

### Avantages

- Pile locale légère et fiable.
- Les fondations difficiles à ajouter après coup (correlation ID, logs structurés, identité de service)
  sont en place dès le départ.
- Les métriques sont déjà exposées : brancher Prometheus ne demandera aucune modification applicative.

### Limites assumées

- Logs non centralisés : consultation par composant.
- Aucune trace distribuée : le suivi d'une requête inter-services repose sur une recherche manuelle du
  correlation ID.
- Aucune alerte ni rétention : les journaux disparaissent avec les conteneurs.

Ces limites sont acceptables en développement local ; elles ne le seraient pas pour un environnement
partagé.

## Décisions ouvertes

- Choix définitif des composants (Grafana Stack, ELK, ou solution managée) au moment de l'introduction.
- Stratégie d'observabilité pour un environnement partagé, liée à la cible de déploiement, non définie.
