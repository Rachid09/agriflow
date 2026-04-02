# Qualité de code

Voir [ADR-0014](../adr/ADR-0014-outils-qualite.md) pour la justification des choix.

## Chaîne retenue

### Java

| Outil | Rôle |
|---|---|
| **Spotless** (format Palantir) | Formatage automatique |
| **JUnit 5** | Tests |
| **AssertJ** | Assertions lisibles |
| `-Xlint:all` | Avertissements du compilateur |

### TypeScript / Vue

| Outil | Rôle |
|---|---|
| **ESLint** | Analyse statique |
| **oxlint** | Analyse rapide complémentaire |
| **Prettier** | Formatage |
| **vue-tsc** | Vérification des types |
| **Vitest** | Tests |

## Commandes

```bash
make formater        # applique le formatage
make verifier-format # vérifie sans modifier (utilisé en CI)
make lint            # analyse statique + types
make verifier        # tout : format + lint + tests + Compose
```

## Le formatage est bloquant

Spotless est lié à la phase `verify` : une construction échoue si le code n'est pas formaté. Cela
supprime les discussions de style en revue et garantit un diff homogène.

```bash
make formater   # corrige automatiquement
```

## Ce qui n'a pas été ajouté, et pourquoi

Le brief demande de sélectionner une chaîne cohérente plutôt que d'accumuler les outils. Trois outils
courants ont été écartés à ce stade :

| Outil | Raison |
|---|---|
| **Checkstyle / PMD** | Redondant avec Spotless et `-Xlint` pour un code sans logique métier. À réévaluer quand des règles spécifiques deviendront utiles. |
| **ArchUnit** | Fait respecter des frontières entre couches métier qui n'existent pas encore. Pertinent dès les premières entités. |
| **SonarQube** | Nécessite un serveur à héberger. Disproportionné pour un bootstrap ; à considérer si le projet gagne des contributeurs. |

Ces outils ne sont pas rejetés définitivement : ils sont différés jusqu'à ce qu'ils apportent une
valeur réelle.

## Conventions de code

- **Java** : format Palantir, ligne à 120 caractères, packages `ma.agriflow.<service>`.
- **TypeScript/Vue** : Prettier, `<script setup lang="ts">`, alias `@/` pour `src/`.
- **Nommage** : identifiants et commentaires en français pour le code applicatif ; les termes
  techniques et les noms d'API restent en anglais (voir
  [ADR-0009](../adr/ADR-0009-documentation-francaise.md)).
- `.editorconfig` impose UTF-8 et des fins de ligne LF sur tous les fichiers.
