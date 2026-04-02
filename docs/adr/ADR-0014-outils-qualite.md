# ADR-0014 — Outils de qualité de code

## Statut

**Accepted**

## Contexte

Le projet a besoin d'une chaîne de qualité exécutable localement et en CI, produisant des résultats
identiques dans les deux contextes. La consigne est explicite : sélectionner une chaîne **cohérente et
maintenue**, sans accumuler les outils disponibles.

Contexte particulier : le code du bootstrap ne contient **aucune logique métier**. Un outil dont la
valeur dépend de l'existence de règles métier n'a rien à analyser aujourd'hui.

## Décision

### Java

| Outil | Rôle |
|---|---|
| **Spotless** (format Palantir) | Formatage automatique, bloquant en phase `verify` |
| **JUnit 5** | Tests |
| **AssertJ** | Assertions |
| `-Xlint:all` | Avertissements du compilateur |

### TypeScript / Vue

| Outil | Rôle |
|---|---|
| **ESLint** | Analyse statique |
| **oxlint** | Analyse rapide complémentaire (fourni par le modèle officiel) |
| **Prettier** | Formatage |
| **vue-tsc** | Vérification des types |
| **Vitest** | Tests |

### Principe transverse

Le formatage est **bloquant** : `mvn verify` échoue si le code n'est pas formaté. Cela élimine les
discussions de style en revue de code et garantit des diffs homogènes.

Les commandes locales et de CI sont identiques (`make verifier`), pour qu'un échec soit toujours
reproductible.

## Outils écartés à ce stade

| Outil | Raison |
|---|---|
| **Checkstyle / PMD** | Redondants avec Spotless et `-Xlint` sur du code sans logique métier. À réévaluer quand des règles spécifiques au projet deviendront utiles. |
| **ArchUnit** | Sert à faire respecter des frontières entre couches métier **qui n'existent pas encore**. L'ajouter maintenant reviendrait à écrire des règles sans objet. Pertinent dès les premières entités et couches applicatives. |
| **SonarQube** | Nécessite un serveur à héberger et maintenir. Disproportionné pour un bootstrap ; à considérer si le projet gagne des contributeurs réguliers. |
| **Mockito** | Présent via le starter de test Spring Boot, mais inutilisé : il n'y a aucune collaboration métier à simuler. |

Ces outils ne sont pas rejetés définitivement — ils sont **différés jusqu'à ce qu'ils apportent une
valeur réelle**, conformément à la consigne de ne pas ajouter d'outil complexe sans bénéfice immédiat.

## Alternatives envisagées

| Alternative | Raison de non-retenue |
|---|---|
| **google-java-format** au lieu de Palantir | Équivalent en qualité. Palantir gère mieux les lignes longues et les chaînages d'appels fluides, fréquents avec Spring. |
| **Formatage non bloquant** | Un formatage optionnel n'est pas appliqué de façon fiable et produit du bruit dans les diffs. |
| **Ajouter toute la chaîne d'emblée** | Contraire à la consigne ; produirait des rapports vides et un temps de build inutilement long. |

## Conséquences

### Avantages

- Chaîne légère, rapide, sans service externe ni serveur à héberger.
- Cohérence garantie entre poste et CI.
- Aucun outil sans objet d'analyse.

### Risques

- L'absence d'ArchUnit signifie qu'aucune règle d'architecture n'est **automatiquement** vérifiée. La
  discipline repose aujourd'hui sur la revue et sur la documentation. Ce point devra être traité dès
  l'apparition des couches métier.
- oxlint et ESLint se recouvrent partiellement ; cette redondance vient du modèle officiel `create-vue`
  et a été conservée pour ne pas diverger de l'outillage standard.

## Décisions ouvertes

- Introduction d'ArchUnit : à faire avec les premières entités métier, pour faire respecter les
  frontières entre bounded contexts et l'interdiction de partage de modèle.
- Analyse automatisée des dépendances vulnérables (Dependabot, Renovate) : dépend du fournisseur Git,
  non identifié.
