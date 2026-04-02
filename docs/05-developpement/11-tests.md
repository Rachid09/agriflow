# Tests

## Deux catégories

| Catégorie | Suffixe | Infrastructure | Commande |
|---|---|---|---|
| **Unitaires** | `*Test.java`, `*.spec.ts` | aucune | `make tests` |
| **Intégration** | `*IT.java` | Docker | `make tests-integration` |

Cette séparation est structurante : `make tests` doit rester exécutable sur un poste sans Docker et en
CI sans service externe. Les tests d'intégration sont exclus par défaut (configuration Surefire) et
activés via le profil Maven `integration`.

## Tests existants

| Projet | Test | Vérifie |
|---|---|---|
| organization-service | `OrganizationServiceApplicationTest` | Démarrage du contexte |
| farm-service | `FarmServiceApplicationTest` | Démarrage du contexte |
| crm-service | `CrmServiceApplicationTest` | Démarrage du contexte |
| api-gateway | `GatewayRoutingConfigurationTest` | Routes chargées ; aucune route ne cible une base |
| web-admin | `santeServices.spec.ts` | Logique de vérification d'état (4 cas) |

**Total : 9 tests unitaires.**

## Exécution sans infrastructure

Les services Java utilisent un profil `test` qui remplace PostgreSQL par H2 en mémoire et désactive
Flyway. La gateway utilise un JWKS fictif : aucun jeton n'étant validé dans ces tests, Keycloak n'est
pas nécessaire.

## Vérifications non couvertes par les tests automatisés

Certaines propriétés sont vérifiées par des scripts dédiés plutôt que par des tests unitaires :

| Vérification | Commande |
|---|---|
| Isolation des bases de données | `make verifier-isolation` |
| Disponibilité des composants | `make sante` |
| Validité de la configuration Compose | `make verifier-compose` |

`make verifier-isolation` mérite une attention particulière : il contrôle qu'aucun service ne peut
accéder à la base d'un autre, transformant la règle de [ADR-0001](../adr/ADR-0001-strategie-multi-tenant.md)
en garantie vérifiée (10 contrôles).

## Outillage disponible

| Outil | Statut |
|---|---|
| JUnit 5 + AssertJ | utilisé |
| Mockito | disponible (inutilisé : aucune logique métier à simuler) |
| Testcontainers | configuré, non utilisé (aucune migration ni entité à tester) |
| Vitest + Vue Test Utils | utilisé |

**ArchUnit n'a pas été ajouté.** Il sert à faire respecter des règles d'architecture entre couches
métier qui n'existent pas encore ; l'introduire maintenant reviendrait à écrire des règles sans objet.
Il sera pertinent dès les premières entités et couches applicatives.

## Écrire un nouveau test

```java
// Test unitaire — s'exécute avec `make tests`
@SpringBootTest
@ActiveProfiles("test")
class MonServiceTest { }

// Test d'intégration — s'exécute avec `make tests-integration`
@SpringBootTest
@Testcontainers
class MonServiceIT { }
```

Le suffixe (`Test` ou `IT`) détermine la catégorie : il n'y a pas d'autre configuration à prévoir.

## Cohérence locale / CI

`make verifier` exécute la même séquence que la CI : format, lint, tests unitaires, validation
Compose. Un échec local correspond à un échec CI, et réciproquement.
