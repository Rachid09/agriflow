# PostgreSQL local

## Principe

Conformément à [ADR-0001](../adr/ADR-0001-strategie-multi-tenant.md) et
[ADR-0007](../adr/ADR-0007-database-per-service.md), chaque microservice possède **sa propre base
logique et son propre utilisateur PostgreSQL**. Aucun service ne peut accéder à la base d'un autre.

En développement local, ces bases partagent la même instance PostgreSQL pour économiser les
ressources, mais **l'isolation logique reste stricte** : bases distinctes, utilisateurs distincts,
droits distincts.

## Bases créées

| Base | Utilisateur | Service |
|---|---|---|
| `organization_db` | `organization_user` | organization-service |
| `farm_db` | `farm_user` | farm-service |
| `crm_db` | `crm_user` | crm-service |
| `keycloak_db` | `keycloak_user` | Keycloak (système externe) |

L'initialisation est assurée par
[`platform/postgres/init/01-creation-bases-et-utilisateurs.sh`](../../platform/postgres/init/01-creation-bases-et-utilisateurs.sh),
exécuté automatiquement **au premier démarrage uniquement** (volume vide).

## Vérifier l'isolation

```bash
make verifier-isolation
```

Ce script contrôle deux propriétés :

1. chaque service accède bien à sa propre base ;
2. **aucun service ne peut accéder à la base d'un autre service**.

Le second point est le plus important : il transforme une règle documentée en garantie vérifiée.

## Se connecter manuellement

```bash
# Depuis l'hôte (port 5433)
psql -h localhost -p 5433 -U organization_user -d organization_db

# Depuis le conteneur
docker compose --env-file .env -f platform/compose/docker-compose.yml \
  exec postgres psql -U agriflow_admin -d postgres
```

Les mots de passe sont dans `.env`. Ce sont des **valeurs de développement local uniquement**.

## Migrations

**Flyway** est configuré dans chaque service (`spring.flyway`), mais **aucune migration métier
n'existe à ce stade** : le bootstrap ne crée aucune table fonctionnelle.

Aucune migration vide n'a été créée : une migration sans contenu n'apporterait aucune valeur et
polluerait l'historique. Les premières migrations seront créées avec les premières entités métier,
dans `src/main/resources/db/migration`.

Hibernate est configuré en `ddl-auto: validate` : il ne modifie jamais le schéma, seul Flyway en est
responsable.

## Réinitialiser les données

```bash
make nettoyer-donnees
```

Cette commande supprime les volumes. Au démarrage suivant, les bases sont recréées depuis zéro par le
script d'initialisation.

> Le script d'initialisation ne s'exécute **que** sur un volume vide. Si vous modifiez ce script,
> vous devez supprimer le volume pour que les changements prennent effet.

## Pourquoi le port 5433 ?

Le port 5432 est très souvent occupé par une instance PostgreSQL déjà installée sur le poste. Utiliser
5433 évite un conflit fréquent et déroutant. Le port est configurable via `POSTGRES_HOST_PORT`.
