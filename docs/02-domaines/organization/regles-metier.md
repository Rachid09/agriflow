# Règles métier — Organization Management

| ID | Règle |
|---|---|
| RG-ORG-01 | Un utilisateur (`UserIdentity`) peut appartenir à plusieurs organisations, via un `Membership` distinct par organisation. |
| RG-ORG-02 | Une organisation suspendue ne peut plus effectuer d'opérations métier (dans aucun bounded context). |
| RG-ORG-03 | Une invitation ne peut être acceptée qu'une seule fois ; elle crée un `Membership` avec un statut initial défini. |
| RG-ORG-04 | Un `Membership` révoqué ne donne plus aucun droit d'accès aux données de l'organisation concernée. |
| RG-ORG-05 | Seul un administrateur d'organisation (ou un rôle métier habilité) peut inviter un nouvel utilisateur ou modifier les rôles métier d'un `Membership`. |
| RG-ORG-06 | Seul un administrateur plateforme peut créer une organisation et décider de sa suspension ou de sa réactivation. |

## Précision sur RG-ORG-02

La suspension d'une organisation doit être **propagée** aux autres bounded contexts (Farm Management, CRM,
Sales Management) via l'événement `OrganizationSuspended`, afin que chaque service bloque localement les
opérations métier pour ce tenant sans dépendre d'un appel synchrone systématique à
`organization-service`. Voir [ADR-0006](../../adr/ADR-0006-coherence-distribuee.md) pour la discussion sur
le délai de propagation acceptable (cohérence à terme).

## Décisions ouvertes

- Q10. Délai maximal acceptable de propagation de `OrganizationSuspended` avant qu'une opération bloquée
  soit garantie dans tous les services (SLA de propagation interne).
