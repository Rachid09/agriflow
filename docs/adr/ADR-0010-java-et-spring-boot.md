# ADR-0010 — Version de Java et de Spring Boot

## Statut

**Accepted**

## Contexte

Les microservices métier sont construits avec Spring Boot (contrainte fixe du projet). Il faut choisir
une version de Java et une version de Spring Boot compatibles, stables et durables, en évitant les
versions expérimentales, milestone ou release candidate.

Vérifications effectuées dans les sources officielles au moment de la décision :

- **Spring Boot 4.1.1** est la dernière version GA (Spring Framework 7.0).
- Spring Boot 4.1 requiert **Java 17 minimum**, supporte jusqu'à Java 26, avec un support de première
  classe pour Java 25.
- **Java 21** est une version LTS, présente sur le poste de développement.
- Java 25 est également LTS, mais n'est pas installé localement.

## Décision

- **Java 21 (LTS)** comme version cible (`maven.compiler.release=21`).
- **Spring Boot 4.1.1** pour tous les services Java.
- **Spring Cloud 2025.1.2** (train Oakwood) pour l'API Gateway, seul train compatible Spring Boot 4.1.

Une version unique et cohérente est utilisée pour l'ensemble de l'écosystème Java.

## Alternatives envisagées

| Alternative | Raison de non-retenue |
|---|---|
| **Java 25 (LTS)** | Techniquement préférable à terme (support de première classe dans Spring Boot 4.1), mais absent du poste de développement. L'imposer aurait ajouté une étape d'installation sans bénéfice fonctionnel immédiat pour un bootstrap. Migration simple ultérieurement : la version est centralisée dans le POM parent. |
| **Java 17 (LTS)** | Minimum supporté, mais prive des threads virtuels matures et d'améliorations de performance disponibles en 21, sans contrepartie. |
| **Spring Boot 3.5.x** | Écosystème plus rodé, mais série précédente. Pour un projet démarrant de zéro, sans code à migrer, commencer sur la branche antérieure raccourcirait inutilement la durée de vie du socle. |

## Conséquences

### Avantages

- Java 21 LTS : support long, threads virtuels activés (`spring.threads.virtual.enabled=true`), adapté
  à des services majoritairement bloquants sur des appels d'entrée/sortie.
- Spring Boot 4.1 : socle récent, durée de support devant nous, accès natif aux starters modernes
  (`spring-boot-starter-opentelemetry` notamment).
- Versions centralisées dans `services/pom.xml` : une montée de version se fait à un seul endroit.

### Risques

- **Spring Boot 4.1 est récent** : l'écosystème tiers est moins rodé que celui de la branche 3.x. Un
  cas concret a été rencontré pendant le bootstrap — le BOM Spring Boot 4.1 ne gère plus les versions
  Testcontainers, ce qui a nécessité l'import explicite du BOM Testcontainers.
- Spring Boot ne désigne aucune version comme LTS : chaque version mineure suit un cycle de support
  open source de 12 mois. Une montée de version régulière sera nécessaire.
- L'écart entre Java 21 (retenu) et Java 25 (support de première classe) devra être réévalué.

## Décisions ouvertes

- Migration vers Java 25 LTS : à envisager lorsque l'environnement de développement l'inclura. Aucun
  obstacle technique identifié.
