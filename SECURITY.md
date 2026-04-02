# Sécurité

## Signaler une vulnérabilité

**Ne pas ouvrir de ticket public** pour une vulnérabilité de sécurité : cela exposerait le problème
avant qu'un correctif soit disponible.

Le canal de signalement privé n'est pas encore défini (le dépôt n'est pas hébergé). Options à mettre
en place lors de la publication du dépôt :

- GitHub Security Advisories (`Security` → `Report a vulnerability`) ;
- ou une adresse de contact dédiée, à documenter ici.

Un signalement devrait contenir : description, étapes de reproduction, impact estimé, versions
concernées.

## Périmètre actuel

Le dépôt est en phase de **bootstrap technique** : aucune fonctionnalité métier, aucune donnée réelle,
aucun déploiement. Les considérations ci-dessous portent sur les fondations mises en place.

## Mesures appliquées

### Secrets

- Aucun secret réel n'est versionné ; `.env` est ignoré par Git.
- `.env.example` ne contient que des valeurs de développement explicitement préfixées `dev_only_`.
- Aucun secret n'est intégré dans une image Docker (les variables sont injectées à l'exécution).
- Aucune clé privée n'est présente dans le dépôt.
- Le client Keycloak de la SPA est **public sans secret** : un secret dans un navigateur serait
  lisible et n'apporterait aucune sécurité. La protection repose sur PKCE (S256).

### Conteneurs

- Images officielles ou reconnues uniquement (`postgres`, `quay.io/keycloak`, `apache/kafka`,
  `eclipse-temurin`, `node`, `nginx`, `ghcr.io/kafbat`).
- Versions figées : aucune image critique en `latest`.
- Builds multi-étapes : les outils de construction n'existent pas dans l'image finale.
- **Exécution non-root** vérifiée pour les images applicatives (`uid=100 agriflow` côté Java,
  `uid=101 nginx` côté frontend).
- Aucun mode privilégié, aucune capacité additionnelle, aucun `chmod 777`.
- Ports exposés limités au strict nécessaire.

### Authentification

- Authentification déléguée à Keycloak (OAuth2 / OIDC) — voir
  [ADR-0004](docs/adr/ADR-0004-keycloak-et-jwt.md).
- Validation **locale** des JWT via JWKS : aucun appel réseau par requête, pas de point de défaillance
  supplémentaire.
- Services sans état ; aucune session côté serveur.
- CORS restreint à une liste explicite d'origines (jamais de caractère générique avec
  `allowCredentials`).

### Isolation des données

- Une base et un utilisateur PostgreSQL par service ; aucun accès croisé possible
  ([ADR-0001](docs/adr/ADR-0001-strategie-multi-tenant.md)).
- Isolation **vérifiée automatiquement** : `make verifier-isolation`.

### Traitement des erreurs

- Aucune trace d'exception renvoyée au client ; un correlation ID permet de retrouver le détail côté
  serveur.
- Le correlation ID entrant est validé avant usage, pour éviter toute injection dans les journaux.

## Points de vigilance connus

| Sujet | État |
|---|---|
| `sslRequired: none` sur le realm Keycloak | Acceptable **uniquement** en local sur `http://localhost` ; doit devenir `external` ou `all` dès qu'un environnement partagé existe. |
| Kafka en PLAINTEXT | Configuration locale ; TLS et authentification requis hors du poste de développement. |
| Vérification du `Membership` | Non implémentée (aucune fonctionnalité métier). Rappel : le `tenant_id` d'une requête n'est jamais fiable seul. |
| Révocation de jeton | Un JWT émis reste valide jusqu'à expiration (5 min). À traiter avec la propagation des droits. |

## Dépendances vulnérables

- Aucune vulnérabilité signalée par `npm audit` lors du bootstrap (0 vulnérabilité).
- Aucune analyse automatisée des dépendances n'est encore configurée. Options à évaluer : Dependabot
  ou Renovate côté fournisseur Git, `npm audit` et OWASP Dependency-Check en CI.

Vérification manuelle possible :

```bash
cd apps/web-admin && npm audit
```

## Durcissement futur

Chantiers identifiés, non traités dans le bootstrap :

- analyse des images (Trivy, Grype) et signature des images publiées ;
- politique de sécurité réseau entre services ;
- gestionnaire de secrets (voir
  [docs/05-developpement/15-variables-environnement.md](docs/05-developpement/15-variables-environnement.md)) ;
- TLS de bout en bout ;
- limites de ressources et `securityContext` lors du passage à un orchestrateur ;
- journalisation d'audit des opérations sensibles.
