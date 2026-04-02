# ADR-0005 — Monorepo avec déploiements indépendants

## Statut

**Accepted**

## Contexte

AgriFlow ERP est construit en microservices dès le départ. Il faut décider de l'organisation du code
source (monorepo vs multi-repo) sans que ce choix ne compromette l'indépendance de construction et de
déploiement de chaque service, exigée par le cadrage initial.

## Décision

Le projet est organisé en **monorepo**. Chaque microservice possède néanmoins :

- son propre projet (répertoire dédié) ;
- son propre fichier de build ;
- sa propre configuration ;
- sa propre image Docker ;
- sa propre base de données et son propre utilisateur de base de données ;
- ses propres migrations ;
- ses propres tests ;
- sa propre documentation ;
- la possibilité d'être **construit et déployé indépendamment** des autres services.

**Le fait d'être dans un monorepo n'impose pas un déploiement commun.** Chaque service dispose de son
propre pipeline de build/déploiement, déclenché indépendamment (typiquement sur détection de changement
dans son propre répertoire).

## Alternatives envisagées

| Alternative | Raison de non-retenue |
|---|---|
| Multi-repo (un dépôt Git par service) | Complexifierait la cohérence documentaire transverse (bounded contexts, context map, ADR partagés) recherchée dès la phase de cadrage ; overhead de gestion de multiples dépôts pour un projet démarrant avec seulement 3-4 services. |
| Monorepo avec build/déploiement unique pour tous les services | Contredit directement l'exigence d'indépendance de construction et de déploiement ; un changement mineur sur un service forcerait la reconstruction et le redéploiement de tous les autres. |

## Conséquences

### Avantages

- Documentation et décisions d'architecture centralisées et cohérentes (context map, ADR communs).
- Facilité de navigation transverse pour un projet encore de taille modeste (4-5 services).
- Refactorings transverses aux conventions (ex. mise à jour d'une convention d'événement) plus faciles à
  coordonner.

### Risques

- Sans discipline de tooling (détection de changement par dossier, pipelines scopés par service), le
  monorepo pourrait dériver vers des déploiements couplés de facto. Ce risque doit être surveillé au
  moment de la mise en place effective des pipelines CI/CD (hors périmètre de ce cadrage documentaire).
- Croissance future : si le nombre de services et d'équipes augmente fortement, un passage à multi-repo
  pourrait être reconsidéré — non nécessaire aux volumes et à l'organisation actuels du projet.

## Décisions ouvertes

- Outillage précis de monorepo (ex. structuration des dossiers de build, détection de changement par
  service pour CI/CD) — non requis pour la phase de cadrage documentaire actuelle.
