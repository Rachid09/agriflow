# Keycloak local

## Rôle de Keycloak

Keycloak est un **système externe de gestion des identités**, pas un bounded context métier AgriFlow
(voir [ADR-0004](../adr/ADR-0004-keycloak-et-jwt.md) et
[01-architecture/06-securite-identite.md](../01-architecture/06-securite-identite.md)).

| Keycloak gère | `organization-service` gère |
|---|---|
| Authentification, OAuth2/OIDC | Organisations (tenants) |
| Mots de passe, sessions, refresh tokens | Adhésions (`Membership`) |
| Rôles techniques généraux | Rôles **métier** dans une organisation |
| | Invitations, activation/suspension |

## Accès

| Élément | Valeur |
|---|---|
| Console d'administration | http://localhost:8180 |
| Realm applicatif | `agriflow` |
| Issuer | `http://localhost:8180/realms/agriflow` |
| JWKS | `http://localhost:8180/realms/agriflow/protocol/openid-connect/certs` |

Les identifiants administrateur sont dans `.env` (`KEYCLOAK_ADMIN` / `KEYCLOAK_ADMIN_PASSWORD`).

## Utilisateurs de démonstration

| Utilisateur | Mot de passe | Rôles techniques |
|---|---|---|
| `dev-admin` | `dev-admin` | `agriflow-user`, `agriflow-platform-admin` |
| `dev-user` | `dev-user` | `agriflow-user` |

> Ces comptes sont **strictement réservés au développement local**. Leurs mots de passe sont triviaux
> et publics : ils ne doivent jamais exister ailleurs que sur un poste de développement.

## Clients configurés

### `agriflow-web-admin` — client public (SPA)

- **Public**, sans secret : un secret placé dans un navigateur serait lisible par n'importe qui et
  n'apporterait aucune sécurité. La protection repose sur **PKCE (S256)**.
- Flow : Authorization Code + PKCE.
- Redirect URI : `http://localhost:5173/*` (strictement limitée au développement local).

### `agriflow-api` — ressource protégée

Représente les API AgriFlow. Sert à définir l'**audience** (`aud`) attendue dans les jetons, vérifiée
localement par la gateway et les services.

## Client de test en ligne de commande

Un troisième client, **`agriflow-dev-cli`**, permet d'obtenir un jeton par script (curl, vérifications
manuelles) :

```bash
TOKEN=$(curl -s -X POST \
  "http://localhost:8180/realms/agriflow/protocol/openid-connect/token" \
  -d "client_id=agriflow-dev-cli" \
  -d "username=dev-admin" -d "password=dev-admin" \
  -d "grant_type=password" | jq -r .access_token)
```

Ce client active le *grant password*, que `agriflow-web-admin` interdit volontairement : une
application web ne doit jamais manipuler le mot de passe de l'utilisateur, elle passe par
Authorization Code + PKCE.

> **`agriflow-dev-cli` est réservé au développement local** et ne doit exister dans aucun
> environnement partagé.

## Issuer et validation entre conteneurs

L'issuer est `http://host.docker.internal:8180/realms/agriflow`.

Ce nom peut surprendre ; il résout un problème concret. Le champ `iss` d'un jeton doit être
**identique** à l'URL que le service utilise pour valider ce jeton. Or `localhost` ne convient pas :
dans un conteneur, il désigne le conteneur lui-même, pas Keycloak. `host.docker.internal` est
joignable à la fois depuis les conteneurs et depuis la machine hôte.

## Validation locale des jetons

Chaque service valide les JWT **localement**, via les clés publiques exposées par le JWKS. Aucun appel
HTTP n'est fait vers Keycloak à chaque requête (voir
[ADR-0004](../adr/ADR-0004-keycloak-et-jwt.md)).

Vérifier la configuration OIDC :

```bash
curl -s http://localhost:8180/realms/agriflow/.well-known/openid-configuration | python3 -m json.tool
```

## Pourquoi pas de rôles métier dans Keycloak ?

Les rôles métier dépendent de l'organisation : un même utilisateur peut être administrateur dans une
organisation et simple exploitant dans une autre. Ce type de droit est porté par l'entité `Membership`
de `organization-service`, pas par Keycloak, qui ne gère que des rôles techniques généraux.

Corollaire de sécurité (voir [ADR-0004](../adr/ADR-0004-keycloak-et-jwt.md)) : le `tenant_id` transmis
dans une requête **n'est jamais fiable à lui seul**. Chaque service doit vérifier que l'utilisateur
possède une adhésion valide pour l'organisation visée.

## Modifier la configuration du realm

Le realm est décrit dans
[`platform/keycloak/realms/agriflow-realm.json`](../../platform/keycloak/realms/agriflow-realm.json)
et importé au démarrage.

> **Attention** : le parseur de Keycloak est strict et **rejette toute clé inconnue**. N'ajoutez pas
> de champs de commentaire dans ce fichier : l'import échouerait et Keycloak ne démarrerait pas.

L'import utilise la stratégie `IGNORE_EXISTING` : un realm déjà présent n'est pas écrasé. Pour forcer
la réimportation après modification :

```bash
make nettoyer-donnees
make infra-demarrer
```

## Authentification dans l'application web

L'authentification **n'est pas implémentée** dans le bootstrap. Le frontend prévoit le point
d'intégration (`definirFournisseurDeJeton` dans
[`src/api/clientHttp.ts`](../../apps/web-admin/src/api/clientHttp.ts)), mais aucun flux de connexion
n'existe encore. Voir [10-frontend.md](10-frontend.md).
