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

## Événements publiés

| Événement | Déclencheur |
|---|---|
| `OrganizationCreated` | Création d'une organisation |
| `MembershipCreated` | Une adhésion est créée (invitation acceptée) |
| `OrganizationSuspended` | Suspension d'une organisation |

Voir [04-conventions/03-conventions-evenements.md](../../04-conventions/03-conventions-evenements.md).

## Règles métier

Voir [regles-metier.md](regles-metier.md).

## Décisions ouvertes

- Q9. Granularité exacte des rôles métier (liste fermée vs. extensible par organisation) — à définir au
  moment de l'implémentation.
