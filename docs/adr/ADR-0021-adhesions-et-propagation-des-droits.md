# ADR-0021 — Adhésions, rôles métier et propagation des droits

## Statut

**Accepted**. Tranche la partie `Proposed` d'[ADR-0004](ADR-0004-keycloak-et-jwt.md) et la question Q9.

## Contexte

[ADR-0004](ADR-0004-keycloak-et-jwt.md) impose qu'un `tenant_id` ne suffise jamais à autoriser une
opération, mais laisse ouvert le mécanisme de propagation des droits vers les autres services (claims
enrichis ou projections locales). Q9 laisse ouverte la granularité des rôles métier.

## Décision

### Rôles métier (Q9)

Liste **fermée** : `ORG_ADMIN`, `FARM_MANAGER`, `SALES_MANAGER`, `MEMBER`. Un membre porte au moins un
rôle. Les rôles techniques Keycloak (`agriflow-platform-admin`, `agriflow-user`) restent distincts.

### Source de vérité

`organization-service` est seul propriétaire des adhésions. Dans ce service, chaque opération sur une
organisation vérifie une adhésion **active** de l'utilisateur (`sub` du JWT) ; l'administrateur
plateforme passe outre pour l'amorçage et le support.

### Propagation : projections locales

Les autres services **ne lisent pas** les rôles dans le jeton. Ils maintiennent une projection locale
`(tenant_id, user_id) → rôles` et `tenant_id → statut`, alimentée par :

`OrganizationCreated`, `OrganizationSuspended`, `OrganizationReactivated`, `MembershipCreated`,
`MembershipRolesChanged`, `MembershipRevoked`.

Chaque requête métier y lit l'adhésion et le statut du tenant, sans appel synchrone.

### Amorçage

L'administrateur plateforme crée l'organisation puis invite son premier `ORG_ADMIN`.

## Alternatives envisagées

| Alternative | Raison de non-retenue |
|---|---|
| Claims JWT enrichis (organisations et rôles dans le jeton) | Une révocation ne prend effet qu'à l'expiration du jeton ; mapper Keycloak dépendant du modèle métier ; jetons volumineux pour un utilisateur multi-organisations. |
| Appel synchrone à `organization-service` à chaque requête | Couplage de disponibilité sur toutes les opérations, contraire à ADR-0006. |
| Rôles extensibles par organisation | Aucun besoin identifié dans le MVP ; complexité d'administration. |

## Conséquences

- Une révocation ou une suspension s'applique dans les autres services avec le délai de propagation
  Kafka (cohérence à terme, Q10), et non à l'expiration du jeton.
- Trois événements s'ajoutent au catalogue : `OrganizationReactivated`, `MembershipRolesChanged`,
  `MembershipRevoked`.
