# Domaine — Organization Management

## Responsabilité

`organization-service` gère le cœur métier du multi-tenant : les organisations (tenants), les adhésions
des utilisateurs, les rôles métier, les invitations, le cycle de vie de l'organisation (activation,
suspension) et, à terme, les abonnements SaaS.

Ce service **ne gère pas** l'authentification : celle-ci est déléguée à Keycloak (voir
[01-architecture/06-securite-identite.md](../../01-architecture/06-securite-identite.md)).

## Modèle conceptuel

```mermaid
classDiagram
    class UserIdentity {
        +keycloak_subject_id : string
    }
    class Organization {
        +id : string
        +nom : string
        +statut : StatutOrganisation
    }
    class Membership {
        +id : string
        +statut : StatutMembership
        +roles : RoleMetier[]
    }

    UserIdentity "1" -- "0..*" Membership
    Organization "1" -- "0..*" Membership
```

- **UserIdentity** : identité technique venant de Keycloak, identifiée par `keycloak_subject_id`. Ce n'est
  **pas** une copie du modèle utilisateur de Keycloak, mais une référence locale minimale permettant de
  relier un utilisateur authentifié à ses adhésions.
- **Organization** : représente un tenant.
- **Membership** : relie un `UserIdentity` à une `Organization`. Contient le **statut** de l'adhésion
  (ex. invité, actif, révoqué) et les **rôles métier** de l'utilisateur dans cette organisation.

Un utilisateur peut posséder **plusieurs `Membership`**, un par organisation à laquelle il appartient.

> Ces classes ne sont **pas partagées** avec les autres microservices (pas de librairie commune). Les
> autres services ne conservent que les identifiants nécessaires (`tenant_id`, `user_id`) et, si besoin,
> des projections locales alimentées par événements.

## Organization est la racine du tenant

`organizations.id` **est** le `tenantId` utilisé dans l'ensemble du système AgriFlow.

Cela a une conséquence directe sur le modèle de données : la table `organizations` ne porte
**aucune colonne `tenant_id`**. Ce n'est pas un oubli — sa clé primaire joue déjà ce rôle, et
dupliquer l'identité d'une ligne dans une seconde colonne n'apporterait rien tout en créant un
risque d'incohérence.

Les conventions qui en découlent :

| Portée | Colonne utilisée |
|---|---|
| Table `organizations` | `id` (la racine, aucune colonne `tenant_id`) |
| Tables filles d'Organization Management (`memberships`, `invitations`, `organization_settings`) | `organization_id` |
| Tables des autres microservices (`farm_db`, `crm_db`, `sales_db`) | `tenant_id`, correspondant à `organizations.id` |

Les autres services référencent cet identifiant **sans clé étrangère SQL**, puisque leurs bases sont
distinctes (voir [ADR-0007](../../adr/ADR-0007-database-per-service.md)). L'intégrité référentielle
entre services est assurée par les contrats d'API et les événements, non par la base de données.

Voir [ADR-0001](../../adr/ADR-0001-strategie-multi-tenant.md).


## Événements publiés

| Événement | Déclencheur |
|---|---|
| `OrganizationCreated` | Création d'une organisation |
| `MembershipCreated` | Une adhésion est créée (invitation acceptée) |
| `OrganizationSuspended` | Suspension d'une organisation |
| `OrganizationReactivated` | Réactivation d'une organisation |
| `MembershipRolesChanged` | Modification des rôles métier d'un membre |
| `MembershipRevoked` | Révocation d'une adhésion |

Voir [04-conventions/03-conventions-evenements.md](../../04-conventions/03-conventions-evenements.md).

## Règles métier

Voir [regles-metier.md](regles-metier.md).

## Décisions ouvertes

- ~~Q9~~ tranchée par [ADR-0021](../../adr/ADR-0021-adhesions-et-propagation-des-droits.md) : liste fermée.
