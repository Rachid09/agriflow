# Bounded contexts

## Bounded contexts retenus pour le MVP

1. **Organization Management** — création des organisations (tenants), gestion des adhésions
   (`Membership`) entre utilisateurs et organisations, rôles métier, invitations, activation/suspension,
   paramètres d'organisation, futurs abonnements SaaS.
2. **Farm Management** — parcelles, cycles de culture, récoltes.
3. **Customer Relationship Management (CRM)** — prospects, conversion en client, fiches client.
4. **Sales Management** — commandes de vente, réservation de production, confirmation de commande.

> **Précision importante** : **Keycloak est un système externe de gestion des identités** (authentification,
> OAuth2/OIDC, sessions, mots de passe). Il ne constitue **pas** un bounded context métier d'AgriFlow. Le
> bounded context métier correspondant est **Organization Management**, qui gère le tenant, les adhésions
> et les rôles métier — pas l'authentification elle-même. Voir
> [06-securite-identite.md](06-securite-identite.md).

## Bounded contexts en backlog (hors MVP)

- Inventory Management
- Procurement Management
- Billing and Accounting
- Notification Management
- Document Management
- Telemetry and IoT
- Search and Reporting

Ces contextes ne sont pas détaillés à ce stade. Ils seront documentés au moment de leur mise en chantier.

## Correspondance avec les microservices

Pour le MVP, chaque bounded context métier correspond à exactement un microservice (voir
[03-vue-microservices.md](03-vue-microservices.md)). Cette correspondance 1:1 est un choix de simplicité
initial, pas une règle absolue : un bounded context futur plus complexe pourrait être scindé en plusieurs
services, ou l'inverse pour des contextes très simples — à réévaluer au cas par cas.

## Décisions ouvertes

Aucune sur la liste des bounded contexts du MVP, validée par l'utilisateur.
