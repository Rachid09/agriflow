# Commandes développeur

Toutes les commandes s'exécutent depuis la racine du dépôt. `make aide` affiche la liste à jour.

## Prérequis et installation

| Commande | Description |
|---|---|
| `make verifier-prerequis` | Vérifie les outils installés, le daemon Docker, le fichier `.env` et l'espace disque |
| `make installer` | Installe les dépendances Java et Node |

## Qualité de code

| Commande | Description |
|---|---|
| `make formater` | Applique le formatage automatique (Spotless + Prettier) |
| `make verifier-format` | Vérifie le formatage sans modifier les fichiers |
| `make lint` | Analyse statique du frontend et vérification des types |
| `make verifier` | Enchaîne format + lint + tests + validation Compose (équivalent CI) |

## Tests

| Commande | Description |
|---|---|
| `make tests` | Tests unitaires (aucune infrastructure requise) |
| `make tests-integration` | Tests d'intégration (Docker requis) |

## Construction

| Commande | Description |
|---|---|
| `make construire` | Construit tous les projets (JAR + bundle frontend) |
| `make construire-images` | Construit les images Docker de tous les composants |

## Environnement local

| Commande | Description |
|---|---|
| `make infra-demarrer` | Démarre PostgreSQL, Keycloak, Kafka et Kafka UI |
| `make dev-demarrer` | Démarre l'environnement complet (infrastructure + applications) |
| `make sante` | Vérifie la disponibilité de tous les composants |
| `make verifier-isolation` | Vérifie l'isolation des bases de données |
| `make journaux` | Affiche les journaux en continu |
| `make arreter` | Arrête l'environnement **en conservant les données** |

## Nettoyage

| Commande | Description |
|---|---|
| `make nettoyer` | Supprime les artefacts de build — **ne touche pas aux données** |
| `make nettoyer-donnees` | **DESTRUCTIF** — supprime les volumes et toutes les données locales |

> `make nettoyer-donnees` est la seule commande destructive. Elle exige une confirmation explicite
> (saisie du mot `supprimer`) et affiche la liste précise de ce qui sera perdu.

## Travailler sur un seul service

L'appartenance au monorepo n'impose aucune construction globale : chaque service se construit seul.

```bash
cd services/organization-service

../mvnw test                    # tests unitaires
../mvnw spring-boot:run         # démarrage
../mvnw spotless:apply          # formatage
../mvnw verify -Pintegration    # tests d'intégration (Docker requis)

# Image Docker : le contexte est services/ (POM parent partagé)
docker build -f Dockerfile -t agriflow/organization-service:dev ..
```

## Frontend

```bash
cd apps/web-admin

npm run dev          # serveur de développement
npm run build        # build de production (type-check inclus)
npm run test:unit    # tests unitaires
npm run lint         # analyse statique
npm run format       # formatage
```

## Correspondance avec les noms usuels

Les commandes sont nommées en français, conformément à
[ADR-0009](../adr/ADR-0009-documentation-francaise.md).

| Nom usuel | Commande AgriFlow |
|---|---|
| `make help` | `make aide` |
| `make doctor` | `make verifier-prerequis` |
| `make install` | `make installer` |
| `make format` | `make formater` |
| `make lint` | `make lint` |
| `make test` | `make tests` |
| `make test-integration` | `make tests-integration` |
| `make build` | `make construire` |
| `make verify` | `make verifier` |
| `make infra-up` | `make infra-demarrer` |
| `make dev-up` | `make dev-demarrer` |
| `make health` | `make sante` |
| `make logs` | `make journaux` |
| `make dev-down` | `make arreter` |
| `make clean` | `make nettoyer` |
