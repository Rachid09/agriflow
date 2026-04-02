# Multi-tenancy

Décision détaillée dans [ADR-0001](../adr/ADR-0001-strategie-multi-tenant.md). Ce document en donne la
vue opérationnelle.

## Principes retenus

- **Une base de données logique différente par microservice** (pas de base partagée entre services).
- **À l'intérieur de la base d'un service, les organisations (tenants) partagent les mêmes tables** — pas
  de base ni de schéma dédié par tenant.
- Chaque donnée métier contient une colonne **`tenant_id`**.
- Les **index et contraintes d'unicité** doivent inclure `tenant_id` lorsque l'unicité est censée
  s'appliquer par organisation (ex. unicité du nom de parcelle *par organisation*, pas globalement).
- **Chaque requête métier doit être filtrée par le tenant courant** — aucune requête ne doit pouvoir lire
  ou modifier les données d'une autre organisation.
- **Aucun service n'accède directement à la base d'un autre service.**

## Correspondance service → base de données

| Service | Base de données |
|---|---|
| organization-service | `organization_db` |
| farm-service | `farm_db` |
| crm-service | `crm_db` |
| sales-service | `sales_db` |

## Environnement de développement local

En développement local, ces bases peuvent être hébergées dans **la même instance PostgreSQL**, mais elles
doivent conserver des **bases de données et des utilisateurs PostgreSQL distincts** — l'isolation logique
et les permissions doivent être respectées même en local, pour éviter de masquer des erreurs d'accès
inter-bases qui n'apparaîtraient qu'en production.

## Fiabilité du tenant_id reçu dans une requête

Le `tenant_id` transmis dans une requête (en-tête, paramètre, ou même un claim JWT) **ne doit jamais être
considéré comme fiable à lui seul**. Chaque service doit vérifier que l'utilisateur authentifié possède
effectivement une adhésion (`Membership`) ou une autorisation valable pour l'organisation visée, avant
d'exécuter toute opération. Voir [06-securite-identite.md](06-securite-identite.md) pour le détail du
mécanisme de vérification.

## Décisions ouvertes

Aucune sur les principes ci-dessus (tranchés par l'utilisateur). Le mécanisme précis d'application
automatique du filtre `tenant_id` (ex. filtre Hibernate, intercepteur de requête) sera défini au moment de
l'implémentation de chaque service.
