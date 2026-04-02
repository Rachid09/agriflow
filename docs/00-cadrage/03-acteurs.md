# Acteurs

| Acteur | Description | Portée |
|---|---|---|
| **Administrateur plateforme** | Gère les organisations au niveau SaaS : création, suspension. N'appartient à aucune organisation cliente. | Transverse (hors tenant) |
| **Administrateur d'organisation** | Gère les membres et les paramètres de son ou ses organisation(s) : invitations, rôles métier, activation. | Organization Management |
| **Exploitant / Agriculteur** | Saisit et gère les parcelles, cycles de culture et récoltes de son organisation. | Farm Management |
| **Commercial** | Gère les prospects, les clients et les commandes de vente de son organisation. | CRM / Sales Management |
| **Client final** | Acheteur des produits agricoles. Entité métier gérée par le commercial. **Pas d'accès self-service dans le MVP.** | CRM / Sales Management |
| **Utilisateur authentifié (technique)** | Identité gérée par Keycloak (`UserIdentity`), pouvant être associée à plusieurs organisations via des `Membership` distincts. | Transverse (Keycloak + Organization Management) |

## Précisions sur le multi-appartenance

Un utilisateur (une identité Keycloak) peut appartenir à **plusieurs organisations**, chacune via un
`Membership` distinct portant son propre statut et ses propres rôles métier. Voir
[02-domaines/organization/domaine.md](../02-domaines/organization/domaine.md).

## Décisions ouvertes

- Aucune sur le périmètre des acteurs listés ci-dessus. Le rôle exact et la granularité des permissions
  fines par rôle métier restent à détailler au moment de l'implémentation d'`organization-service`.
