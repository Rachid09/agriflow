# Sécurité et identité

Décision détaillée dans [ADR-0004](../adr/ADR-0004-keycloak-et-jwt.md).

## Répartition des responsabilités

### Keycloak (système externe)

Keycloak est responsable de :

- l'authentification des utilisateurs ;
- OAuth 2.0 et OpenID Connect ;
- la gestion des identités techniques (création de compte, mots de passe) ;
- les sessions ;
- les refresh tokens ;
- les rôles techniques généraux (rôles Keycloak, distincts des rôles métier par organisation).

Keycloak n'est **pas** un bounded context métier AgriFlow : c'est un système externe intégré via une
Published Language standard (JWT OAuth2/OIDC).

### organization-service (bounded context métier)

`organization-service` est responsable de :

- la création des organisations et la gestion des tenants ;
- les adhésions (`Membership`) entre utilisateurs et organisations ;
- les rôles **métier** au sein d'une organisation (distincts des rôles techniques Keycloak) ;
- les invitations, l'activation et la suspension des organisations ;
- les paramètres d'organisation et les futurs abonnements SaaS.

## Validation des tokens : locale, pas distribuée

Chaque microservice doit **valider localement** les JWT signés par Keycloak (vérification de signature via
les clés publiques de Keycloak — JWKS — et vérification des claims standards : expiration, audience,
émetteur).

**Aucun service ne doit effectuer d'appel HTTP vers `organization-service` ou vers Keycloak à chaque
requête** pour valider un token. Un tel appel systématique introduirait une dépendance synchrone critique
sur le chemin de chaque requête, dégraderait la latence et créerait un point de couplage fort — contraire
à l'objectif d'indépendance des services.

## Le tenant_id n'est jamais fiable seul

Voir aussi [05-multi-tenancy.md](05-multi-tenancy.md). Le principe de sécurité central :

> Le fait qu'une requête porte un `tenant_id` (en en-tête, en paramètre, ou même comme claim JWT) ne
> prouve pas que l'utilisateur authentifié a le droit d'agir sur cette organisation. Chaque service doit
> vérifier que l'utilisateur possède une adhésion (`Membership`) active et autorisée pour ce tenant avant
> d'exécuter une opération.

## Pistes pour la propagation des droits (à trancher en détail plus tard)

Deux approches complémentaires sont envisagées, sans arbitrage définitif à ce stade :

1. **Claims JWT enrichis** : Keycloak (ou un mécanisme de mapping) inclut dans le token des informations
   sur les organisations et rôles de l'utilisateur, revalidées côté service.
2. **Projections locales alimentées par événements** : chaque service maintient une copie locale minimale
   des adhésions pertinentes (`user_id`, `tenant_id`, rôle métier), mise à jour via les événements
   `MembershipCreated`, `MembershipRevoked`, etc. publiés par `organization-service`.

Ces deux approches ne sont pas mutuellement exclusives. Le choix précis et son articulation sont documentés
comme **Proposed** dans [ADR-0004](../adr/ADR-0004-keycloak-et-jwt.md), en attente d'un arbitrage détaillé
ultérieur.

## Décisions ouvertes

- Q6. Arbitrage définitif entre claims JWT enrichis et projections locales (ou combinaison des deux) pour
  la vérification de `Membership` dans chaque service downstream.
- Q7. Fréquence de rafraîchissement et gestion de la révocation d'une adhésion (délai de propagation
  acceptable via événements asynchrones).
