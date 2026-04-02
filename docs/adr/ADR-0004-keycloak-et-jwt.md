# ADR-0004 — Keycloak, JWT et propagation de l'identité

## Statut

Décision d'usage de Keycloak, de validation locale des JWT et de non-fiabilité du `tenant_id` seul :
**Accepted**.
Mécanisme précis de propagation des droits (claims enrichis vs projections locales) : **Proposed**.

## Contexte

AgriFlow ERP est multi-tenant, avec des utilisateurs pouvant appartenir à plusieurs organisations. Il faut
décider qui gère l'authentification technique et comment les microservices vérifient l'identité et les
droits d'un utilisateur sans créer de couplage synchrone systématique.

## Décision

### Répartition des responsabilités

- **Keycloak** gère : authentification, OAuth 2.0, OpenID Connect, gestion des identités, mots de passe,
  sessions, refresh tokens, rôles techniques généraux.
- **`organization-service`** (bounded context métier, pas Keycloak) gère : création des organisations,
  gestion des tenants, `Membership`, rôles métier dans une organisation, invitations,
  activation/suspension, paramètres d'organisation, futurs abonnements SaaS.

### Validation des tokens

Chaque microservice **valide localement** les JWT signés par Keycloak (vérification de signature via
JWKS, vérification des claims standards). **Aucun appel HTTP systématique** vers `organization-service` ou
Keycloak n'est effectué à chaque requête pour valider un token.

### Fiabilité du tenant_id

Le `tenant_id` reçu dans une requête **n'est jamais considéré comme fiable à lui seul**. Chaque service
doit vérifier que l'utilisateur authentifié possède une adhésion (`Membership`) ou une autorisation valable
pour l'organisation visée.

### Propagation des droits (Proposed)

Deux pistes non exclusives sont envisagées, sans arbitrage définitif :

1. **Claims JWT enrichis** (organisations et rôles inclus dans le token, revalidés côté service).
2. **Projections locales** alimentées par les événements `MembershipCreated`, etc., publiés par
   `organization-service`.

Le choix précis et son articulation seront tranchés lors de l'implémentation détaillée de la sécurité
inter-services.

## Alternatives envisagées

| Alternative | Raison de non-retenue |
|---|---|
| Développer un service d'identité maison (`identity-service`) | Réinventerait des fonctionnalités matures et sensibles en sécurité (OAuth2/OIDC, gestion de mots de passe, sessions) déjà correctement couvertes par Keycloak ; risque de sécurité et effort disproportionné. |
| Validation du token par appel synchrone à Keycloak (introspection) à chaque requête | Introduirait une dépendance synchrone critique sur le chemin de chaque requête de chaque service, dégradant latence et disponibilité ; la validation locale par signature (JWKS) est standard et suffisante. |
| Faire confiance au `tenant_id` transmis dans la requête sans vérification de `Membership` | Faille de sécurité majeure : permettrait à un utilisateur authentifié d'agir sur une organisation à laquelle il n'appartient pas en falsifiant un paramètre. |

## Conséquences

### Avantages

- Sécurité de l'authentification déléguée à un système mature et éprouvé (Keycloak).
- Pas de dépendance synchrone critique pour la validation de token, préservant l'indépendance des services.
- Séparation claire entre identité technique (Keycloak) et appartenance métier (`organization-service`).

### Risques

- Si la piste "projections locales" est retenue, un délai de propagation existera entre une modification
  de `Membership` et sa prise en compte effective dans les autres services (cohérence à terme) — à
  documenter comme acceptable ou non selon le cas d'usage (ex. révocation urgente).
- Complexité de gestion de la révocation (un JWT déjà émis reste valide jusqu'à expiration si aucun
  mécanisme de révocation explicite n'est ajouté) — à traiter dans le détail d'implémentation.

## Décisions ouvertes

- Arbitrage définitif entre claims JWT enrichis et projections locales (ou combinaison).
- Délai de propagation acceptable pour la révocation d'un `Membership`.
