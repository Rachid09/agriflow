# ADR-0012 — Version de Node.js et gestionnaire de paquets

## Statut

**Accepted**

## Contexte

L'application `web-admin` et, plus tard, `notification-service` (NestJS) nécessitent Node.js et un
gestionnaire de paquets. Il faut choisir une version LTS et un gestionnaire, en privilégiant la
reproductibilité.

Vérifications effectuées : **Node 24 (Krypton)** est en Active LTS ; Node 22 est en Maintenance ; Node
20 et 18 sont en fin de vie. Le poste dispose de Node 24.11.0 et npm 11.6.1.

## Décision

- **Node.js 24 (Active LTS)**, déclaré dans `.nvmrc` et dans `engines` de `package.json`.
- **npm** comme gestionnaire de paquets.
- **`package-lock.json` versionné**, et `npm ci` utilisé en CI et dans les images Docker.

## Alternatives envisagées

| Alternative | Raison de non-retenue |
|---|---|
| **pnpm** | Plus rapide et plus économe en espace disque, avec une meilleure gestion des dépendances en monorepo. Écarté car npm est déjà présent, suffit pour un seul projet frontend, et éviterait d'ajouter un outil à installer. Ce choix serait à réévaluer si le nombre de projets Node augmentait sensiblement. |
| **Yarn** | Aucun avantage décisif sur npm pour ce périmètre ; ajouterait une dépendance d'outillage. |
| **Node 22 (Maintenance LTS)** | Reçoit uniquement des correctifs critiques ; démarrer un projet neuf sur une version en maintenance raccourcirait inutilement sa durée de vie. |
| **`npm install` en CI** | Peut faire évoluer les versions résolues ; `npm ci` installe exactement le lockfile. |

## Conséquences

### Avantages

- Aucun outil supplémentaire à installer.
- Reproductibilité assurée par le lockfile et `npm ci`.
- Version de Node déclarée à deux endroits complémentaires : `.nvmrc` (outils de gestion de version) et
  `engines` (avertissement au moment de l'installation).

### Risques

- npm est plus lent que pnpm et duplique davantage de fichiers dans `node_modules`. Acceptable pour un
  projet frontend unique ; à reconsidérer si plusieurs projets Node coexistent.
- Les conflits de dépendances pair (`ERESOLVE`) doivent être résolus en alignant les versions, jamais
  masqués par `--legacy-peer-deps`. Un cas concret a été rencontré pendant le bootstrap : le modèle
  officiel `create-vue` proposait `oxlint@1.74` alors que `eslint-plugin-oxlint` exigeait `~1.73`. La
  résolution a consisté à aligner la version, pas à forcer l'installation.

### Note sur `engines`

Le modèle généré déclarait `>=24.12.0`, ce qui excluait le Node 24.11 installé sans justification
fonctionnelle. La contrainte a été assouplie à `>=22.18.0`.

## Décisions ouvertes

- Passage à pnpm : à réévaluer lors de l'ajout de `notification-service` (NestJS), qui introduira un
  second projet Node et donc un véritable besoin de gestion multi-paquets.
