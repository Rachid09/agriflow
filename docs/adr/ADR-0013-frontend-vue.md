# ADR-0013 — Stack frontend Vue.js

## Statut

**Accepted**

## Contexte

L'application d'administration `web-admin` doit être développée avec Vue.js (contrainte fixe du
projet), en TypeScript, avec un outil de build moderne et maintenu.

Vérifications effectuées : **Vue 3.5.x** constitue la ligne stable de production ; Vue 3.6 apporte des
gains de performance et le mode Vapor n'est pas encore prêt pour la production. **Vite 8** est la
version stable de l'outil de build.

## Décision

| Élément | Version | Rôle |
|---|---|---|
| Vue.js | 3.5 | Framework |
| TypeScript | 6 | Typage statique |
| Vite | 8 | Build et serveur de développement |
| Vue Router | 5 | Routage |
| Pinia | 4 | Gestion d'état |
| Vitest | 4 | Tests unitaires |
| ESLint + oxlint + Prettier | — | Qualité et formatage |

Le projet est généré avec l'outil officiel `create-vue`, puis le contenu de démonstration est retiré.

## Alternatives envisagées

| Alternative | Raison de non-retenue |
|---|---|
| **Vue 3.6 / mode Vapor** | Non prêt pour la production au moment de la décision. Les versions expérimentales sont exclues. |
| **Nuxt** | Apporte le rendu côté serveur et une structure de fichiers conventionnelle, inutiles pour une application d'administration interne derrière authentification. Ajouterait une couche d'abstraction sans bénéfice. |
| **Pas de gestion d'état (sans Pinia)** | Pinia fait partie du modèle officiel et sera nécessaire dès l'introduction de l'état d'authentification. Le retirer pour le réintroduire peu après aurait été un faux gain. |
| **Axios** | Bibliothèque HTTP populaire, mais `fetch` natif couvre les besoins actuels. Une dépendance supplémentaire n'est pas justifiée tant que l'interception de requêtes n'est pas nécessaire. |

## Conséquences

### Avantages

- Stack standard de l'écosystème Vue : documentation abondante et outillage cohérent.
- Build de production rapide et léger (116 Ko générés, avec chargement différé par route).
- Vérification des types intégrée au build (`npm run build` exécute `vue-tsc`).
- Configuration validée au démarrage : une variable manquante produit une erreur explicite plutôt
  qu'un comportement incohérent.

### Risques

- Vite 8 utilise le nouveau moteur Rolldown : plus récent, donc potentiellement moins éprouvé sur des
  cas limites.
- Les variables `VITE_` sont figées au moment du build et **publiques** : une image Docker construite
  pour un environnement ne peut pas être réutilisée ailleurs. Ce point est documenté dans
  [le guide frontend](../05-developpement/10-frontend.md).
- Pinia est installé mais non utilisé à ce stade : dépendance en attente d'usage réel.

## Décisions ouvertes

- Bibliothèque d'intégration Keycloak (`keycloak-js` ou une bibliothèque OIDC générique) : à trancher
  lors de l'implémentation de l'authentification.
- Choix éventuel d'une bibliothèque de composants d'interface : hors périmètre du bootstrap, aucun
  design system n'étant requis.
