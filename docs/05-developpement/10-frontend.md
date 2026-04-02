# Frontend — web-admin

Application d'administration AgriFlow. Voir [ADR-0013](../adr/ADR-0013-frontend-vue.md).

## Stack

| Élément | Version |
|---|---|
| Vue.js | 3.5 |
| TypeScript | 6 |
| Vite | 8 |
| Vue Router | 5 |
| Pinia | 4 |
| Vitest | 4 |
| ESLint + oxlint + Prettier | — |

## Démarrage

```bash
cd apps/web-admin
cp .env.example .env
npm ci
npm run dev        # http://localhost:5173
```

## Structure

```
apps/web-admin/src/
├── api/
│   ├── clientHttp.ts        # client HTTP centralisé
│   ├── santeServices.ts     # vérification d'état des composants
│   └── __tests__/
├── config/
│   └── environnement.ts     # configuration validée au démarrage
├── router/index.ts
├── views/
│   ├── AccueilView.vue
│   └── EtatServicesView.vue
└── App.vue
```

## Pages disponibles

| Route | Contenu |
|---|---|
| `/` | Page technique d'accueil (environnement, URL configurées) |
| `/etat-services` | État de connexion aux composants de la plateforme |

La page d'état interroge directement les endpoints `/actuator/health` et affiche la disponibilité de
la gateway, des trois services métier et de Keycloak. Elle est utile pour vérifier rapidement ce qui
tourne, sans consulter les journaux Docker.

## Aucun écran métier

Conformément au périmètre du bootstrap, il n'existe **aucun écran métier** : ni CRM, ni parcelles, ni
organisations, ni design system. L'interface reste volontairement minimale.

## Configuration

Les variables sont lues via [`src/config/environnement.ts`](../../apps/web-admin/src/config/environnement.ts),
qui **échoue explicitement au démarrage** si une variable obligatoire manque — plutôt que de produire
des erreurs incompréhensibles à l'usage.

> **Sécurité** : toute variable préfixée `VITE_` est intégrée au bundle JavaScript et donc
> **publique**. Aucun secret ne doit y figurer, même en développement.

Ces variables sont figées **au moment du build** : une image Docker construite pour un environnement
ne peut pas être réutilisée telle quelle dans un autre.

## Client HTTP

[`src/api/clientHttp.ts`](../../apps/web-admin/src/api/clientHttp.ts) centralise tous les appels API :
génération du correlation ID, en-têtes communs, gestion homogène des erreurs.

L'API `fetch` native est utilisée plutôt qu'une bibliothèque tierce : les besoins actuels ne
justifient pas une dépendance supplémentaire. Ce choix pourra être revu si l'interception de requêtes
devient réellement nécessaire.

## Intégration Keycloak — non implémentée

L'authentification **n'est pas implémentée**. Le point d'intégration est prévu :
`definirFournisseurDeJeton()` permet d'injecter la source du jeton sans modifier le client HTTP.

Restent à réaliser : flux Authorization Code + PKCE, garde de navigation, rafraîchissement du jeton,
déconnexion. Le client Keycloak `agriflow-web-admin` est déjà configuré
([05-keycloak-local.md](05-keycloak-local.md)).

## Commandes

```bash
npm run dev          # développement
npm run build        # build de production (type-check inclus)
npm run test:unit    # tests unitaires
npm run lint         # oxlint + ESLint
npm run type-check   # vérification TypeScript
npm run format       # Prettier
```

## Image Docker

Build multi-étapes : Node pour la construction, nginx pour servir les fichiers statiques. L'image
finale (~62 Mo) s'exécute en **non-root**, écoute sur le port 8080 et gère le routage SPA
(toute route inconnue renvoie `index.html`).
