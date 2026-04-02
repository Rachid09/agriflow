# Installation locale

Ce guide permet de passer d'un dépôt cloné à un environnement complet et fonctionnel.

## Parcours complet

```bash
# 1. Vérifier les prérequis
make verifier-prerequis

# 2. Créer le fichier d'environnement local
cp .env.example .env
cp apps/web-admin/.env.example apps/web-admin/.env

# 3. Installer les dépendances (Java et Node)
make installer

# 4. Démarrer l'infrastructure (PostgreSQL, Keycloak, Kafka, Kafka UI)
make infra-demarrer

# 5. Vérifier que tout répond
make sante

# 6. Construire les applications
make construire

# 7. Exécuter les tests
make tests

# 8. Vérifier la qualité du code
make verifier

# 9. Démarrer l'environnement complet (infrastructure + applications)
make dev-demarrer

# 10. Arrêter proprement
make arreter
```

> Le premier `make installer` télécharge Maven, les dépendances Java et les paquets npm : comptez
> plusieurs minutes selon la connexion. Les exécutions suivantes utilisent le cache.

## Deux modes de travail

### Mode « infrastructure seule » (recommandé au quotidien)

L'infrastructure tourne dans Docker, les applications sont lancées depuis l'IDE ou en ligne de
commande. C'est le mode le plus léger et le plus confortable pour développer (rechargement rapide,
débogage direct).

```bash
make infra-demarrer
cd services/organization-service && ../mvnw spring-boot:run
cd apps/web-admin && npm run dev
```

### Mode « environnement complet »

Tout tourne dans Docker, y compris les applications. Utile pour valider le comportement conteneurisé
et les interactions réseau réelles.

```bash
make construire-images
make dev-demarrer
```

> Ce mode consomme environ 4 Go de RAM. Sur une machine limitée, préférez le mode précédent.

## Accès aux interfaces

| Interface | URL | Identifiants |
|---|---|---|
| web-admin | http://localhost:5173 | — (authentification non implémentée) |
| API Gateway | http://localhost:8000 | JWT requis sur les routes métier |
| Keycloak (administration) | http://localhost:8180 | voir `.env` (`KEYCLOAK_ADMIN`) |
| Kafka UI | http://localhost:8090 | — |

Les utilisateurs de démonstration Keycloak sont décrits dans
[05-keycloak-local.md](05-keycloak-local.md).

## Vérifier l'isolation des bases

Cette vérification contrôle automatiquement le respect de [ADR-0001](../adr/ADR-0001-strategie-multi-tenant.md) :

```bash
make verifier-isolation
```

## Réinitialiser l'environnement

```bash
make nettoyer          # supprime les artefacts de build (sans toucher aux données)
make nettoyer-donnees  # DESTRUCTIF : supprime les volumes et toutes les données locales
```

`make nettoyer-donnees` demande une confirmation explicite avant toute suppression.

## En cas de problème

Voir [08-depannage.md](08-depannage.md).
