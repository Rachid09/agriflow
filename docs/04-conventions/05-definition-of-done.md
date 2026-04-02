# Definition of Done (documentation de cadrage)

Cette Definition of Done s'applique à l'étape actuelle du projet (documentation) et servira de base à une
future Definition of Done pour le code, qui sera définie séparément au démarrage de l'implémentation.

## Pour un document de cadrage ou d'architecture

- [ ] Rédigé en français.
- [ ] Placé dans le bon dossier selon la structure de [docs/README.md](../README.md).
- [ ] Les liens relatifs vers d'autres documents sont valides.
- [ ] Aucune duplication significative avec un autre document existant (renvoi par lien sinon).
- [ ] Les diagrammes Mermaid, s'il y en a, apportent une valeur réelle de compréhension.
- [ ] Une section "Décisions ouvertes" explicite les points non tranchés, s'il y en a.
- [ ] Aucune affirmation qu'une fonctionnalité est développée alors qu'elle ne l'est pas.
- [ ] Aucune technologie nouvelle introduite sans justification ni ADR si elle est structurante.

## Pour une règle métier documentée

- [ ] Formulée de façon vérifiable (pas une intention vague).
- [ ] Rattachée explicitement à un domaine (`docs/02-domaines/<domaine>/regles-metier.md`).
- [ ] Cohérente avec le parcours métier de référence.

## Pour un ADR

- [ ] Statut correct : `Accepted` uniquement si la décision a été explicitement tranchée par l'utilisateur ;
  `Proposed` sinon.
- [ ] Contexte, décision, conséquences et alternatives envisagées sont renseignés.
- [ ] Les risques identifiés sont documentés, pas seulement les bénéfices.

## Décisions ouvertes

Aucune. Cette Definition of Done sera complétée par une version orientée code au démarrage de
l'implémentation.
