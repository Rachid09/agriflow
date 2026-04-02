# Prérequis

## Outils requis

| Outil | Version | Vérification |
|---|---|---|
| **Java** | 21 (LTS) | `java -version` |
| **Node.js** | 24 (LTS) | `node -v` |
| **npm** | 10+ | `npm -v` |
| **Docker** | 20.10+ | `docker --version` |
| **Docker Compose** | v2 (plugin) | `docker compose version` |
| **Make** | présent par défaut sur macOS/Linux | `make --version` |

**Maven n'est pas requis** : le dépôt fournit un wrapper (`services/mvnw`) qui télécharge
automatiquement la version exacte de Maven (3.9.16). Voir [ADR-0011](../adr/ADR-0011-maven.md).

Une commande vérifie automatiquement l'ensemble des prérequis :

```bash
make verifier-prerequis
```

## Ressources matérielles

| Ressource | Minimum | Recommandé |
|---|---|---|
| RAM disponible pour Docker | 4 Go | 8 Go |
| Espace disque libre | 5 Go | 15 Go |

> **Attention** : Docker Desktop dispose de son propre espace disque, distinct de celui de la machine.
> Un disque hôte libre ne garantit pas que Docker dispose d'espace. En cas d'erreur
> `No space left on device` dans un conteneur, voir
> [08-depannage.md](08-depannage.md).

## Versions retenues et justifications

| Choix | Version | ADR |
|---|---|---|
| Java | 21 LTS | [ADR-0010](../adr/ADR-0010-java-et-spring-boot.md) |
| Spring Boot | 4.1.1 | [ADR-0010](../adr/ADR-0010-java-et-spring-boot.md) |
| Maven (wrapper) | 3.9.16 | [ADR-0011](../adr/ADR-0011-maven.md) |
| Node.js / npm | 24 LTS / npm | [ADR-0012](../adr/ADR-0012-node-et-npm.md) |
| Vue.js / Vite | 3.5 / 8 | [ADR-0013](../adr/ADR-0013-frontend-vue.md) |

## Ports utilisés

| Port hôte | Composant | Remarque |
|---|---|---|
| 5433 | PostgreSQL | 5432 évité (souvent déjà occupé) |
| 8000 | api-gateway | 8080 évité (souvent déjà occupé) |
| 8081 | organization-service | |
| 8082 | farm-service | |
| 8083 | crm-service | |
| 8090 | Kafka UI | |
| 8180 | Keycloak | |
| 9094 | Kafka (depuis l'hôte) | |
| 5173 | web-admin | |

Tous ces ports sont configurables dans le fichier `.env`.

## Étape suivante

[02-installation-locale.md](02-installation-locale.md)
