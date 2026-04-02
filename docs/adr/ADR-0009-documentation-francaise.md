# ADR-0009 — Stratégie de documentation et langue française

## Statut

**Accepted**

## Contexte

AgriFlow ERP cible initialement le Maroc et les organisations francophones. Le projet a également une
vocation pédagogique, ce qui renforce l'intérêt d'une documentation immédiatement compréhensible par
l'équipe de référence.

## Décision

- Toute la documentation du dépôt (cadrage, architecture, domaines, parcours métier, conventions, ADR) est
  rédigée en **français**.
- Les éléments techniques (noms de services, classes, événements, champs) restent en **anglais**, par
  convention technique usuelle, y compris dans une documentation française — pour rester cohérents avec les
  pratiques standards de développement logiciel et faciliter une éventuelle internationalisation ultérieure
  du code.
- La documentation est organisée en Markdown, structurée en dossiers numérotés, avec des diagrammes Mermaid
  utilisés uniquement quand ils apportent une réelle valeur (voir
  [04-conventions/01-conventions-documentation.md](../04-conventions/01-conventions-documentation.md)).

## Alternatives envisagées

| Alternative | Raison de non-retenue |
|---|---|
| Documentation en anglais avec traduction future | Retarderait l'appropriation immédiate par l'équipe de référence francophone et ajouterait une charge de traduction sans bénéfice à ce stade du projet. |
| Documentation bilingue dès le départ | Effort de maintenance doublé pour un bénéfice non nécessaire tant que le projet n'a pas d'audience anglophone identifiée ; l'architecture technique reste de toute façon en anglais, ce qui limite déjà la barrière pour une audience technique internationale future. |

## Conséquences

### Avantages

- Documentation immédiatement exploitable par l'équipe francophone visée.
- Cohérence avec le positionnement produit (marché marocain et francophone).

### Risques

- Une internationalisation future de l'équipe ou du produit nécessitera un effort de traduction ou de
  double maintenance documentaire, non anticipé dans le MVP.

## Décisions ouvertes

Aucune.
