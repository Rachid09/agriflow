# web-admin

Application d'administration AgriFlow ERP.

| Élément | Valeur |
|---|---|
| Port (développement) | 5173 |
| Port (conteneur) | 8080 |
| Stack | Vue 3.5 · TypeScript · Vite 8 |

## État : squelette technique

**Aucun écran métier n'est implémenté** : ni CRM, ni parcelles, ni organisations, ni design system.
L'interface se limite à deux pages techniques.

| Route | Contenu |
|---|---|
| `/` | Page d'accueil technique (environnement, URL configurées) |
| `/etat-services` | État de connexion aux composants de la plateforme |

L'**authentification n'est pas implémentée**. Le point d'intégration Keycloak est prévu dans
[`src/api/clientHttp.ts`](src/api/clientHttp.ts) (`definirFournisseurDeJeton`).

## Démarrage

```bash
cp .env.example .env
npm ci
npm run dev
```

L'infrastructure doit tourner par ailleurs (`make infra-demarrer` depuis la racine) pour que la page
d'état affiche des composants disponibles.

## Commandes

```bash
npm run dev          # serveur de développement
npm run build        # build de production (type-check inclus)
npm run test:unit    # tests unitaires
npm run lint         # oxlint + ESLint
npm run type-check   # vérification TypeScript
npm run format       # Prettier
```

## Configuration

Les variables sont validées au démarrage par [`src/config/environnement.ts`](src/config/environnement.ts) :
une variable manquante produit une erreur explicite.

> **Sécurité** : toute variable préfixée `VITE_` est intégrée au bundle et donc **publique**. Aucun
> secret ne doit y figurer. Ces valeurs sont figées au moment du build.

## Documentation

Guide complet : [docs/05-developpement/10-frontend.md](../../docs/05-developpement/10-frontend.md)
