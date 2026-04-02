# ADR-0015 — Make comme interface de commandes

## Statut

**Accepted**

## Contexte

Le dépôt a besoin d'une interface de commandes unique et cohérente à la racine, couvrant l'ensemble du
parcours développeur : vérification des prérequis, installation, formatage, tests, construction,
démarrage de l'environnement, vérification de santé, arrêt et nettoyage.

Cette interface doit fonctionner sur des écosystèmes hétérogènes : Java (Maven), TypeScript (npm),
Docker Compose et scripts shell. Elle doit rester portable et ne pas ajouter de dépendance lourde.

## Décision

- **Make** comme interface de commandes, via un `Makefile` unique à la racine.
- Les cibles sont **nommées en français**, conformément à
  [ADR-0009](ADR-0009-documentation-francaise.md).
- `make aide` (cible par défaut) génère la liste des commandes à partir des commentaires `##`, ce qui
  garantit une aide toujours synchronisée avec le contenu réel.
- La correspondance avec les noms usuels anglais est documentée dans
  [le guide des commandes](../05-developpement/03-commandes.md).

### Règle sur les opérations destructives

Une seule commande est destructive : `make nettoyer-donnees`. Elle est :

- nommée explicitement (le nom indique la conséquence) ;
- séparée de `make nettoyer`, qui ne supprime que des artefacts de build ;
- protégée par une confirmation explicite (saisie du mot `supprimer`) ;
- précédée de l'affichage de la liste exacte de ce qui sera perdu.

`make arreter` conserve systématiquement les volumes et les données.

## Alternatives envisagées

| Alternative | Raison de non-retenue |
|---|---|
| **Taskfile (go-task)** | Syntaxe YAML plus lisible et meilleure gestion des dépendances entre tâches. Écarté car il faut l'installer, ce qui ajouterait un prérequis avant même de pouvoir exécuter `verifier-prerequis` — précisément la commande censée vérifier l'environnement. |
| **Scripts shell dans `scripts/`** | Fonctionnel, mais sans point d'entrée unifié ni aide intégrée : le développeur doit connaître les noms de fichiers. Make offre la découvrabilité via `make aide`. |
| **npm scripts à la racine** | Placerait le point d'entrée d'un projet majoritairement Java dans l'écosystème Node, et imposerait un `package.json` racine sans autre justification. |
| **Nx, Bazel, Pants** | Orchestrateurs de monorepo. Leur valeur (build incrémental, graphe de dépendances, cache distribué) concerne des dépôts de grande taille avec de nombreux modules interdépendants. Pour cinq projets indépendants par construction, ils ajouteraient une complexité importante sans bénéfice — la consigne demandait explicitement de ne les introduire que si leur valeur est démontrée. |

## Conséquences

### Avantages

- Aucune installation : Make est présent par défaut sur macOS et Linux.
- Point d'entrée unique et découvrable pour tous les écosystèmes du dépôt.
- L'aide ne peut pas se désynchroniser puisqu'elle est générée depuis le fichier lui-même.
- Les commandes de CI réutilisent les mêmes cibles, garantissant la reproductibilité.

### Risques

- **Make n'est pas disponible nativement sous Windows** (hors WSL ou outillage additionnel). Les
  commandes sous-jacentes (`mvnw.cmd`, `npm`, `docker compose`) restent utilisables directement, et le
  guide des commandes les documente.
- La syntaxe Make est peu lisible pour des scripts complexes. Cette limite est contenue en déportant
  la logique élaborée dans `scripts/` (vérification de santé, vérification d'isolation).
- Les cibles en français peuvent surprendre un développeur habitué aux conventions anglaises, d'où le
  tableau de correspondance documenté.

## Décisions ouvertes

Aucune. Un passage à Taskfile resterait possible sans rupture, les cibles n'étant que des enveloppes
autour de commandes standard.
