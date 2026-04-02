# Conventions de documentation

Décision correspondante : [ADR-0009](../adr/ADR-0009-documentation-francaise.md).

## Langue

Toute la documentation du dépôt est rédigée en **français**. Les noms de services, classes, événements et
champs techniques restent en anglais (convention technique usuelle), conformément aux exemples utilisés
dans l'ensemble du cadrage (`organization-service`, `HarvestRecorded`, `tenant_id`, etc.).

## Format

- **Markdown** pour tous les documents.
- **Mermaid** pour les diagrammes, utilisé uniquement lorsqu'il apporte une réelle valeur de
  compréhension (architecture, séquence, modèle conceptuel) — pas systématiquement.
- Chaque document se termine, si pertinent, par une section **"Décisions ouvertes"** listant explicitement
  les points non tranchés le concernant.

## Structure

- Un document traite un seul sujet à la granularité de son dossier (cadrage, architecture, domaine,
  parcours, convention, ADR).
- Éviter la duplication : si une information existe déjà dans un autre document, y renvoyer par un lien
  relatif plutôt que de la recopier.
- Les liens entre documents sont **relatifs** au dépôt, pour rester valides indépendamment de l'hébergement.

## Nommage des fichiers

- Dossiers numérotés (`00-cadrage`, `01-architecture`, etc.) pour indiquer un ordre de lecture logique.
- Fichiers en minuscules, mots séparés par des tirets (`kebab-case`).
- ADR nommés `ADR-XXXX-titre-court.md`, numérotés séquentiellement, jamais renumérotés après création.

## Décisions ouvertes

Aucune.
