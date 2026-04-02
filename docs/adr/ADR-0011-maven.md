# ADR-0011 — Maven plutôt que Gradle

## Statut

**Accepted**

## Contexte

Les services Java ont besoin d'un outil de construction. Le choix entre Maven et Gradle est laissé à
l'appréciation technique. Aucun des deux n'était installé sur le poste, ce qui impose de recourir à un
wrapper dans les deux cas.

Contrainte structurante ([ADR-0005](ADR-0005-monorepo.md)) : chaque service doit être **construit
indépendamment**, sans dépendre des autres.

## Décision

- **Maven** comme outil de construction.
- **Wrapper Maven** (`services/mvnw`) versionné dans le dépôt, figé sur **Maven 3.9.16** (dernière
  version stable ; Maven 4 est encore en release candidate et donc écarté).
- Un **POM parent** (`services/pom.xml`) centralise les versions et la configuration de build.
- Ce POM parent n'est **volontairement pas un POM d'agrégation** : il ne déclare aucun `<modules>`.

Le dernier point est essentiel : un POM d'agrégation imposerait la présence et la validité de tous les
services pour en construire un seul, ce qui contredirait l'indépendance exigée.

## Alternatives envisagées

| Alternative | Raison de non-retenue |
|---|---|
| **Gradle** | Builds incrémentaux plus rapides et configuration plus souple. Écarté car Maven offre une structure déclarative plus prévisible, une intégration Spring Boot documentée de façon canonique, et une courbe d'apprentissage plus faible — critères pertinents pour un projet à vocation pédagogique. Le gain de performance de Gradle n'est pas déterminant sur quatre services de petite taille. |
| **Maven sans wrapper** | Imposerait une installation manuelle et exposerait à des différences de version entre postes et CI. Le wrapper garantit que tout le monde construit avec la même version. |
| **Maven 4 (RC)** | Encore en release candidate : les versions expérimentales sont explicitement exclues. |
| **POM d'agrégation** | Contredirait l'indépendance de construction des services. |

## Conséquences

### Avantages

- Aucune installation préalable : `./mvnw` télécharge la version exacte requise.
- Versions centralisées : une montée de version de Spring Boot se fait en un seul endroit.
- Chaque service se construit seul :
  `cd services/farm-service && ../mvnw clean test` fonctionne sans les autres services.
- Cohérence garantie entre poste de développement et CI.

### Risques

- Le POM parent constitue un point de couplage **technique** entre services (versions, configuration de
  build). Ce couplage est assumé et strictement limité : il ne contient aucune dépendance métier et ne
  force aucun déploiement commun.
- Maven est plus verbeux que Gradle ; les fichiers de build sont plus longs.
- Le wrapper ajoute quelques fichiers versionnés (`mvnw`, `mvnw.cmd`, `.mvn/wrapper/`).

## Décisions ouvertes

- Migration vers Maven 4 : à réévaluer une fois cette version disponible en GA.
