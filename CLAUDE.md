# Consignes Claude Code — AgriFlow ERP

Ce fichier complète [AGENTS.md](AGENTS.md) avec des consignes spécifiques à Claude Code sur ce dépôt.

## Contexte du projet

Voir [README.md](README.md) et [docs/README.md](docs/README.md) pour la présentation complète du projet.

Le bootstrap technique est terminé et la **première tranche verticale métier** est implémentée dans
`organization-service` (création et consultation d'organisations). Les autres services restent des
squelettes techniques sans fonctionnalité métier.

## Comportement attendu

- Respecter strictement les règles listées dans [AGENTS.md](AGENTS.md).
- Ne pas étendre le périmètre métier sans demande explicite. L'utilisateur a demandé la réalisation
  complète du plan, par phases (phase 1 : socle événementiel, livrée). Chaque phase reste soumise à sa
  validation avant de passer à la suivante.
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
