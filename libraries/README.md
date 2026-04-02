# Bibliothèques partagées

## État actuel : aucune bibliothèque

**Aucune bibliothèque partagée n'a été créée**, et ce n'est pas un oubli.

## Ce qui ne doit jamais être partagé

Une règle structurante du projet ([ADR-0005](../docs/adr/ADR-0005-monorepo.md),
[ADR-0007](../docs/adr/ADR-0007-database-per-service.md)) :

> Aucun modèle métier ni aucune entité ne doit être partagé entre services sous forme de bibliothèque.

Les classes `Organization`, `Membership`, `UserIdentity` de `organization-service` ne sont pas
partagées. Un service qui a besoin d'une information possédée par un autre l'obtient via une API
(Published Language) ou une projection locale alimentée par événements — jamais par import de code.

**Raison** : une bibliothèque de modèle métier partagée recrée le couplage qu'une architecture
microservices cherche à éliminer. Modifier une entité obligerait alors à redéployer tous les services
simultanément, ce qui annule l'indépendance de déploiement.

## Duplication assumée pendant le bootstrap

Les classes techniques (`CorrelationIdFilter`, `SecurityConfiguration`,
`TechnicalExceptionHandler`) sont **volontairement dupliquées** dans chaque service.

C'est un choix, pas une négligence : avec trois copies d'environ 50 lignes, extraire une bibliothèque
créerait une dépendance commune, un artefact à versionner et à publier, pour un bénéfice quasi nul.
La règle des trois occurrences invite plutôt à attendre que le besoin réel se manifeste.

## Ce qui pourrait légitimement être partagé plus tard

| Candidat | Condition |
|---|---|
| Socle technique commun (logs, correlation ID, erreurs) | Si la duplication devient coûteuse à maintenir sur 5+ services |
| Clients générés depuis les contrats | **Générés** depuis [`contracts/`](../contracts/), jamais écrits à la main |
| Utilitaires de test | Si des schémas de test se répètent réellement |

Dans tous les cas : **du technique, jamais du métier**.

## Organisation prévue

| Dossier | Écosystème |
|---|---|
| `java/` | Bibliothèques Java (Maven) |
| `typescript/` | Paquets TypeScript |
| `dotnet/` | Bibliothèques .NET (services spécialisés futurs) |

Ces dossiers seront créés au moment où une bibliothèque justifiée existera.
