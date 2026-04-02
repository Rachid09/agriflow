# Consignes Claude Code — AgriFlow ERP

Ce fichier complète [AGENTS.md](AGENTS.md) avec des consignes spécifiques à Claude Code sur ce dépôt.

## Contexte du projet

Voir [README.md](README.md) et [docs/README.md](docs/README.md) pour la présentation complète du projet.
AgriFlow ERP est actuellement en phase de cadrage documentaire uniquement.

## Comportement attendu

- Respecter strictement les règles listées dans [AGENTS.md](AGENTS.md).
- Ne pas initier de code applicatif, de fichier de build, de Dockerfile ou de docker-compose tant que la
  phase documentaire n'est pas explicitement close par l'utilisateur.
- Avant toute proposition d'architecture ou de code futur, vérifier la cohérence avec :
  - [docs/01-architecture/](docs/01-architecture/)
  - [docs/adr/](docs/adr/)
  - les fichiers `regles-metier.md` du domaine concerné dans [docs/02-domaines/](docs/02-domaines/)
- Si une demande contredit une décision `Accepted` d'un ADR, le signaler explicitement à l'utilisateur
  plutôt que d'appliquer silencieusement une déviation.
- Pour toute nouvelle décision structurante (technologie, protocole, stratégie de données), proposer un
  ADR plutôt que de décider implicitement.

## Style de documentation

Suivre [docs/04-conventions/01-conventions-documentation.md](docs/04-conventions/01-conventions-documentation.md) :
français, Markdown, Mermaid pour les diagrammes utiles, pas de duplication significative entre documents
(préférer un lien vers le document source).
