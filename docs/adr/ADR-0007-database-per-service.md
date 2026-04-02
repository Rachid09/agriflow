# ADR-0007 — Database per service et polyglot persistence progressive

## Statut

**Accepted** pour le principe database-per-service et le choix de PostgreSQL par défaut.
**Proposed** pour toute hétérogénéité technologique future (polyglot persistence).

## Contexte

Chaque microservice doit posséder ses propres données pour garantir son indépendance, conformément à la
contrainte initiale du projet ("chaque service possédera ses données"). Il faut aussi décider si le MVP
impose une même technologie de stockage pour tous les services ou laisse la porte ouverte à des choix
différenciés.

## Décision

- **Database per service** : chaque microservice possède sa propre base de données logique, son propre
  utilisateur de base de données et ses propres migrations. Aucun service n'accède directement à la base
  d'un autre service (détail dans [ADR-0001](ADR-0001-strategie-multi-tenant.md)).
- **PostgreSQL** est retenu comme technologie de stockage par défaut pour tous les services du MVP,
  cohérent avec les volumes visés (voir
  [00-cadrage/04-hypotheses-volumetrie.md](../00-cadrage/04-hypotheses-volumetrie.md)).
- **Polyglot persistence progressive** : aucune hétérogénéité n'est imposée dès le MVP, mais le choix
  reste ouvert service par service si un besoin technique spécifique apparaît plus tard (ex. moteur de
  recherche pour un futur bounded context Search and Reporting).

## Alternatives envisagées

| Alternative | Raison de non-retenue |
|---|---|
| Base de données partagée entre tous les services | Contredit directement la contrainte d'indépendance des services et de possession de leurs propres données ; créerait un couplage fort au niveau du schéma. |
| Imposer une hétérogénéité technologique dès le MVP (ex. MongoDB pour un service, PostgreSQL pour un autre) | Complexité opérationnelle non justifiée à ce stade ; aucun besoin technique différencié identifié dans le MVP (pas de recherche full-text avancée, pas de données fortement non structurées). |

## Conséquences

### Avantages

- Indépendance réelle de chaque service vis-à-vis des autres au niveau des données.
- Simplicité opérationnelle initiale (une seule technologie à maîtriser : PostgreSQL).
- Porte ouverte à une évolution technologique ciblée sans remise en cause du principe général.

### Risques

- Une hétérogénéité technologique future, si elle est introduite, augmentera la charge opérationnelle
  (compétences, supervision, sauvegardes) — à anticiper au moment de la décision, pas avant.
- L'absence de base partagée interdit les jointures SQL directes entre données de services différents :
  toute agrégation cross-service doit passer par API ou projection locale (voir
  [01-architecture/07-strategie-donnees.md](../01-architecture/07-strategie-donnees.md)).

## Décisions ouvertes

- Q8 (voir [07-strategie-donnees.md](../01-architecture/07-strategie-donnees.md)) : introduction d'un
  magasin de données polyglotte au moment du bounded context Search and Reporting.
