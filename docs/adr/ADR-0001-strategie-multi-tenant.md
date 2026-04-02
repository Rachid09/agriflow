# ADR-0001 — Stratégie multi-tenant

## Statut

**Accepted**

## Contexte

AgriFlow ERP est un SaaS multi-tenant : plusieurs organisations agricoles indépendantes doivent partager
la plateforme avec une isolation stricte des données. Les hypothèses de volumétrie retenues
(jusqu'à 1 000 organisations, jusqu'à 100 utilisateurs par organisation, quelques centaines de req/s
globales, pas de haute disponibilité multi-région requise — voir
[00-cadrage/04-hypotheses-volumetrie.md](../00-cadrage/04-hypotheses-volumetrie.md)) doivent guider un
choix raisonnable, sans surdimensionnement prématuré.

Trois stratégies classiques existent pour le multi-tenant au niveau des données :

1. **Base de données dédiée par tenant.**
2. **Schéma dédié par tenant, base partagée.**
3. **Tables partagées avec colonne `tenant_id`, base partagée par service.**

## Décision

- **Une base de données logique différente par microservice** (pas de base partagée entre services).
- **À l'intérieur de la base d'un service, les organisations partagent les mêmes tables**, avec une colonne
  **`tenant_id`** sur chaque donnée métier.
- Les **index et contraintes d'unicité** incluent `tenant_id` lorsque l'unicité doit s'appliquer par
  organisation.
- **Chaque requête métier est filtrée par le tenant courant.**
- **Aucun service n'accède directement à la base d'un autre service.**
- Correspondance : `organization-service` → `organization_db`, `farm-service` → `farm_db`,
  `crm-service` → `crm_db`, `sales-service` → `sales_db`.
- En développement local, ces bases peuvent partager la même instance PostgreSQL, mais conservent des
  bases et utilisateurs PostgreSQL distincts.

## Clarification — la table `organizations` ne porte pas de `tenant_id`

*Ajout postérieur à l'acceptation de cette décision. Il en précise l'application sans en modifier le
sens : le principe « chaque donnée métier contient un `tenant_id` » reste inchangé.*

`Organization` est la **racine du tenant** : `organizations.id` *est* le `tenantId` du système. La
table `organizations` ne contient donc aucune colonne `tenant_id`, sa clé primaire remplissant déjà
ce rôle.

Conventions dérivées :

- les tables filles d'Organization Management (`memberships`, `invitations`,
  `organization_settings`) utilisent une colonne **`organization_id`** ;
- les tables des autres microservices utilisent une colonne **`tenant_id`** dont la valeur
  correspond à `organizations.id`, **sans clé étrangère SQL** — les bases étant distinctes, une
  contrainte référentielle entre elles est impossible et contraire à
  [ADR-0007](ADR-0007-database-per-service.md).

Voir [02-domaines/organization/domaine.md](../02-domaines/organization/domaine.md).


## Alternatives envisagées

| Alternative | Raison de non-retenue |
|---|---|
| Base dédiée par tenant | Surdimensionnement pour 1 000 tenants et 100 utilisateurs/tenant ; coût opérationnel élevé (migrations à multiplier par tenant, gestion de connexions) sans bénéfice proportionné aux volumes visés. |
| Schéma dédié par tenant, base partagée | Complexité de gestion des migrations et des connexions par schéma, pour un bénéfice d'isolation marginal par rapport à un `tenant_id` correctement appliqué et vérifié. |

## Conséquences

### Avantages

- Simplicité opérationnelle : une seule base par service à faire évoluer et migrer.
- Coût d'infrastructure maîtrisé, cohérent avec les volumes visés.
- Montée en charge horizontale possible plus tard sans changement de modèle (ajout d'index, partitionnement
  par `tenant_id` si nécessaire).

### Risques

- **Risque d'oubli du filtre `tenant_id`** dans une requête, pouvant provoquer une fuite de données entre
  organisations. Ce risque doit être mitigé par des mécanismes systématiques (filtre appliqué au niveau de
  la couche d'accès aux données, tests dédiés) définis à l'implémentation.
- Une organisation à très forte volumétrie pourrait dégrader les performances des autres organisations du
  même service (bruit de voisinage) — non critique aux volumes visés, à surveiller si la volumétrie change.

## Décisions ouvertes

- Mécanisme technique précis d'application automatique du filtre `tenant_id` (filtre ORM, intercepteur) —
  à définir à l'implémentation de chaque service.
