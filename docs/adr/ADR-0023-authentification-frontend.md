# ADR-0023 — Authentification du frontend et organisation courante

## Statut

**Accepted**

## Contexte

[ADR-0013](ADR-0013-frontend-vue.md) laissait ouvert le choix de la bibliothèque d'intégration
Keycloak. [ADR-0004](ADR-0004-keycloak-et-jwt.md) impose des jetons JWT émis par Keycloak, et
[ADR-0022](ADR-0022-tenant-courant-et-consommateurs.md) impose l'en-tête `X-Tenant-Id` sur les appels
aux services cloisonnés.

## Décision

- **`keycloak-js`** (adaptateur officiel, version alignée sur le serveur) en mode `login-required`,
  flux **Authorization Code + PKCE S256**. Le client `agriflow-web-admin` reste public : aucun secret
  dans le navigateur.
- Le jeton d'accès reste **en mémoire**, jamais dans `localStorage` ni `sessionStorage`. Il est
  rafraîchi avant chaque appel s'il expire dans moins de 30 s.
- Un seul point d'appel HTTP (`clientHttp.ts`) ajoute le jeton, le correlation ID et, à la demande,
  `X-Tenant-Id`.
- L'organisation courante est choisie parmi `GET /api/v1/memberships/me`. Son identifiant est mémorisé
  dans `localStorage` : ce n'est pas un secret, chaque service revérifie l'adhésion.
- Les rôles connus du frontend servent uniquement à l'ergonomie. L'autorisation reste côté service.
- Le realm importé ne contient pas les client scopes standards (`basic`, `profile`, `email`). Les claims
  `sub`, `email` et `preferred_username` sont donc ajoutés par des mappers explicites du scope
  `agriflow-api-audience`.

## Alternatives écartées

| Option | Raison |
|---|---|
| Bibliothèque OIDC générique (`oidc-client-ts`) | Plus de configuration pour un seul fournisseur d'identité, sans gain actuel. |
| Backend-for-Frontend (jeton côté serveur, cookie de session) | Plus sûr face au XSS, mais ajoute un composant à exploiter. À réévaluer avant une mise en production. |
| Jeton dans `localStorage` | Lisible par tout script injecté (XSS). |

## Conséquences

- Positives : connexion standard, aucune donnée sensible persistée par l'application, règles
  transverses centralisées dans un module testé.
- Négatives : un rechargement de page relance l'échange avec Keycloak (session SSO conservée, donc
  sans ressaisie). L'adaptateur doit suivre les montées de version de Keycloak.
