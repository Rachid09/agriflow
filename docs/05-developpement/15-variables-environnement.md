# Variables d'environnement

## Principe

| Fichier | Versionné | Rôle |
|---|---|---|
| `.env.example` | **oui** | Modèle documenté, valeurs de développement non sensibles |
| `.env` | **non** (ignoré) | Configuration locale réelle |
| `apps/web-admin/.env.example` | **oui** | Modèle pour le frontend |
| `apps/web-admin/.env` | **non** (ignoré) | Configuration locale du frontend |

```bash
cp .env.example .env
cp apps/web-admin/.env.example apps/web-admin/.env
```

## Les valeurs fournies sont des valeurs de développement

Tous les mots de passe de `.env.example` (`dev_only_*`) sont **volontairement triviaux et publics**.
Ils n'ont de sens que sur un poste de développement isolé et ne doivent jamais être réutilisés dans un
environnement partagé, de recette ou de production.

## Catégories de variables

| Catégorie | Exemples |
|---|---|
| Versions d'images | `POSTGRES_IMAGE_VERSION`, `KEYCLOAK_IMAGE_VERSION`, `KAFKA_IMAGE_VERSION` |
| Bases de données | `ORGANIZATION_DB_*`, `FARM_DB_*`, `CRM_DB_*`, `KEYCLOAK_DB_*` |
| Keycloak | `KEYCLOAK_ADMIN`, `KEYCLOAK_REALM`, `KEYCLOAK_ISSUER_URI` |
| Kafka | `KAFKA_HOST_PORT`, `KAFKA_AUTO_CREATE_TOPICS` |
| Ports | `API_GATEWAY_PORT`, `ORGANIZATION_SERVICE_PORT`, … |
| Frontend (**publiques**) | `VITE_*` |
| Observabilité | `LOG_LEVEL_*`, `OTEL_SDK_DISABLED` |

Les versions d'images sont centralisées dans `.env` : aucune image critique n'utilise `latest`, et une
mise à jour se fait à un seul endroit.

## Isolation des identifiants de base

Chaque service ne reçoit **que** les identifiants de sa propre base
([ADR-0001](../adr/ADR-0001-strategie-multi-tenant.md)). `organization-service` reçoit
`ORGANIZATION_DB_*` et n'a aucune connaissance de `FARM_DB_*` ou `CRM_DB_*`.

Vérification automatique : `make verifier-isolation`.

## Variables frontend : publiques par nature

> Toute variable préfixée `VITE_` est **intégrée au bundle JavaScript** envoyé au navigateur. Elle est
> donc lisible par n'importe quel utilisateur. **Aucun secret ne doit y figurer**, même en
> développement.

C'est la raison pour laquelle le client Keycloak de la SPA est un **client public sans secret** : un
secret placé dans un navigateur n'apporterait aucune sécurité. La protection repose sur PKCE.

Ces variables sont figées **au moment du build** : une image construite pour un environnement ne peut
pas être réutilisée telle quelle ailleurs.

## Variables obligatoires

Docker Compose utilise la syntaxe `${VARIABLE:?message}` pour les mots de passe : le démarrage échoue
explicitement si la variable manque, plutôt que de créer un service avec un mot de passe vide.

Côté frontend, `src/config/environnement.ts` applique le même principe et échoue au démarrage si une
variable obligatoire est absente.

## Gestion des secrets réels — décision à venir

Aucune solution de gestion de secrets n'est mise en place : le bootstrap ne manipule aucun secret réel.

Options à évaluer le moment venu : secrets du fournisseur CI, gestionnaire dédié (Vault, AWS Secrets
Manager, GCP Secret Manager), ou secrets Kubernetes. Le choix dépendra de la cible de déploiement, non
encore définie.

Principes à conserver dans tous les cas :

- aucun secret dans Git ;
- aucun secret dans une image Docker ;
- aucun secret dans un journal ;
- rotation possible sans reconstruction des images ;
- valeurs distinctes par environnement.

## Ajouter une variable

1. La documenter dans `.env.example`, avec un commentaire expliquant son rôle.
2. L'ajouter au service concerné dans `docker-compose.yml`.
3. La référencer dans la configuration applicative (`application.yml` ou `environnement.ts`).
4. Mettre à jour ce document si elle introduit une catégorie nouvelle.

Ne jamais ajouter une valeur réelle directement dans `.env.example` : ce fichier est versionné.
