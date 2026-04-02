# Observabilité

Décision et justification : [ADR-0016](../adr/ADR-0016-observabilite.md).

## Disponible dès maintenant

| Capacité | Mise en œuvre |
|---|---|
| **Logs structurés JSON** | Logstash Logback Encoder ; format lisible en profil `local`, JSON ailleurs |
| **Identité du service** | Champ `service` dans chaque entrée de journal |
| **Environnement** | Champ `environment` dans chaque entrée |
| **Correlation ID** | Généré ou repris à l'entrée, propagé, présent dans les logs et les réponses |
| **Endpoints de santé** | `/actuator/health` avec sondes `liveness` et `readiness` |
| **Métriques** | `/actuator/metrics` et `/actuator/prometheus` (Micrometer) |
| **Vue d'ensemble** | `make sante` et la page `/etat-services` du frontend |

Exemple d'entrée de journal :

```json
{
  "timestamp": "2026-09-16T04:20:23.421+01:00",
  "level": "INFO",
  "logger": "ma.agriflow.organization.OrganizationServiceApplication",
  "message": "Started OrganizationServiceApplication in 4.005 seconds",
  "service": "organization-service",
  "environment": "local",
  "correlationId": "a4c81d10-d8da-4883-8ec0-a3bbc4b67218"
}
```

## Correlation ID

Un identifiant est généré à l'entrée de la plateforme (gateway) ou du service, puis propagé.

- En-tête : `X-Correlation-Id`.
- Repris s'il est fourni et **valide** ; un identifiant entrant est une donnée non fiable, il est
  contrôlé (`^[A-Za-z0-9-]{1,64}$`) pour éviter toute injection dans les journaux.
- Renvoyé au client dans la réponse, ce qui permet de relier un incident signalé à une entrée précise.

Vérification :

```bash
curl -s -D - -o /dev/null http://localhost:8081/actuator/health | grep -i correlation
```

## Reporté : stack Prometheus / Grafana / Loki / Tempo

**Ce qui est reporté** : collecte centralisée des métriques, tableaux de bord, agrégation des logs,
traces distribuées, OpenTelemetry Collector.

**Pourquoi** : ces composants ajouteraient environ 4 conteneurs et 2 Go de RAM à une pile locale qui
en consomme déjà 4 Go, sur une machine de développement disposant de 7,6 Go alloués à Docker. Pour
quatre services sans trafic réel et sans fonctionnalité métier, cette stack produirait des tableaux de
bord vides tout en fragilisant le démarrage de l'infrastructure essentielle.

Le coût de l'ajouter plus tard est faible ; le coût de démarrer avec une pile locale instable est
immédiat.

**Quand l'introduire** : lorsque les premiers flux métier et événementiels existeront — c'est-à-dire
quand il y aura quelque chose à observer. Un point de décision naturel est l'arrivée de
`sales-service` et des premiers événements Kafka réels.

## OpenTelemetry — préparé, non actif

`OTEL_SDK_DISABLED=true` dans `.env`. Spring Boot 4.1 fournit `spring-boot-starter-opentelemetry` ;
l'instrumentation pourra être activée sans refonte, une fois un collecteur disponible.

Le correlation ID actuel est volontairement simple et indépendant : il reste utile avec ou sans
OpenTelemetry, et pourra cohabiter avec un `trace_id` standard.

## Limites actuelles à connaître

- Les journaux ne sont **pas centralisés** : `make journaux` ou `docker compose logs` par composant.
- Aucune **trace distribuée** : suivre une requête entre services repose sur le correlation ID
  recherché manuellement.
- Aucune **alerte** ni rétention : les journaux disparaissent avec les conteneurs.

Ces limites sont acceptables en développement local ; elles ne le seraient pas pour un environnement
partagé.
