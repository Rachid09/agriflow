# Conventions de gestion des erreurs

## Principes généraux

- Toute violation d'une règle métier (voir les fichiers `regles-metier.md` de chaque domaine) doit être
  remontée comme une **erreur métier explicite**, distincte d'une erreur technique.
- Les erreurs métier et techniques sont **distinguées** dans la réponse API (ex. code d'erreur métier
  stable, indépendant du code HTTP) pour permettre aux clients de réagir de façon fiable.
- Un rejet métier attendu (ex. `SaleOrderRejected` suite à une quantité indisponible) n'est **pas** une
  erreur technique : c'est un résultat métier valide qui doit être documenté comme tel dans l'API.

## Codes HTTP (API REST)

Usage standard attendu, à détailler précisément à l'implémentation :

- `400` — requête invalide (validation technique).
- `401` / `403` — authentification ou autorisation insuffisante (y compris absence de `Membership`
  valide pour le tenant demandé).
- `404` — ressource inexistante ou non visible pour le tenant courant.
- `409` — conflit métier (ex. tentative de double conversion d'un prospect, tentative de double réservation).
- `422` — violation d'une règle métier de validation (ex. surface négative, quantité non positive).

## Format de réponse appliqué

Implémenté dans `organization-service`, à reprendre par les services suivants.

```json
{
  "type": "urn:agriflow:problem:organization-code-already-used",
  "title": "Code d'organisation déjà utilisé",
  "status": 409,
  "detail": "Une organisation utilise deja le code COOP-CASA-12.",
  "instance": "/api/v1/organizations",
  "errorCode": "ORGANIZATION_CODE_ALREADY_USED",
  "correlationId": "797e3540-2395-43fc-ae41-4d36d35157cc"
}
```

Une erreur de validation ajoute une liste `errors` :

```json
{
  "status": 400,
  "errorCode": "INVALID_REQUEST",
  "errors": [{ "field": "name", "message": "Le nom de l'organisation est obligatoire." }]
}
```

Codes d'erreur définis à ce jour : `INVALID_REQUEST`, `ORGANIZATION_NOT_FOUND`,
`ORGANIZATION_CODE_ALREADY_USED`, `TECHNICAL_ERROR`.

> Les erreurs **inattendues** ne sont jamais traduites en erreur métier : un gestionnaire technique
> distinct les capture, les journalise et renvoie un 500 sans divulguer de trace d'exception. Masquer
> un défaut réel derrière un message métier trompeur rendrait le diagnostic impossible.

## Auditabilité

Les opérations métier importantes (listées dans le parcours end-to-end, voir
[03-parcours-metier/01-organisation-a-commande-confirmee.md](../03-parcours-metier/01-organisation-a-commande-confirmee.md))
doivent être auditées. Le format et le support précis de cet audit (journalisation structurée locale à
chaque service dans un premier temps) restent à définir à l'implémentation.

## Décisions ouvertes

- Q18. Mécanisme d'audit centralisé ou distribué (log structuré par service vs service d'audit dédié) —
  non requis pour le MVP, à réévaluer avec le bounded context Search and Reporting.
- Q15 (rappel, voir parcours métier) : format exact de traçabilité pour l'audit.
