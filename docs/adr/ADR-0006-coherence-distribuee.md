# ADR-0006 — Cohérence immédiate et cohérence à terme

## Statut

**Accepted** pour le principe de répartition et le cas de la réservation de récolte.
**Proposed** pour les mécanismes de fiabilisation avancés (Outbox, Saga, etc.), prévus mais non détaillés.

## Contexte

Dans un système distribué en microservices, toutes les interactions ne peuvent pas exiger une cohérence
immédiate sans recréer un couplage synchrone généralisé, contraire à l'objectif d'indépendance des
services. Il faut distinguer explicitement les cas qui exigent une réponse immédiate de ceux qui peuvent
tolérer un délai de propagation.

## Décision

- **La réservation d'une quantité de récolte** (par `sales-service` auprès de `farm-service`) doit être
  **immédiatement confirmée ou refusée** — cohérence immédiate, via l'appel gRPC synchrone (voir
  [ADR-0002](ADR-0002-communications-synchrones.md)).
- **Toutes les autres propagations** peuvent accepter une **cohérence à terme**, notamment :
  - l'envoi d'une notification ;
  - la mise à jour d'un tableau de bord ;
  - la propagation d'une modification descriptive d'un client (ex. `CustomerCreated` vers la projection
    locale de `sales-service`).

### Mécanismes prévus pour fiabiliser la cohérence à terme (phases suivantes)

Ces mécanismes sont **anticipés** mais **non implémentés dans le MVP** :

- **Transactional Outbox** — garantir qu'un événement n'est publié que si la transaction métier locale a
  réellement réussi.
- **Idempotent Consumer** — tolérer la réception dupliquée d'un événement sans effet de bord.
- **Retry avec backoff** — gérer les échecs transitoires de traitement d'un événement.
- **Dead Letter Queue** — isoler les événements en échec persistant pour investigation.
- **Versionnement des événements** — faire évoluer un schéma sans casser les consommateurs.
- **Correlation ID** — tracer un parcours métier de bout en bout à travers plusieurs services/événements.
- **Saga** — coordonner un processus métier distribué complexe impliquant plusieurs étapes compensables.

## Alternatives envisagées

| Alternative | Raison de non-retenue |
|---|---|
| Tout traiter en cohérence immédiate (appels synchrones partout) | Recréerait un couplage fort entre tous les services, fragilisant la disponibilité globale et contredisant l'objectif de découplage du système événementiel. |
| Tout traiter en cohérence à terme, y compris la réservation de récolte | Incompatible avec le besoin métier de confirmer ou rejeter immédiatement une commande (RG-FARM-04, RG-SALES-03) : une confirmation optimiste suivie d'une compensation en cas d'échec dégraderait l'expérience utilisateur et compliquerait inutilement le flux pour ce cas précis. |

## Conséquences

### Avantages

- Couplage synchrone limité au strict nécessaire métier (un seul cas dans le MVP).
- Le reste du système reste découplé et résilient à l'indisponibilité ponctuelle d'un service tiers.

### Risques liés au couplage synchrone retenu

- L'appel gRPC synchrone `sales-service` → `farm-service` crée une **dépendance de disponibilité** : si
  `farm-service` est indisponible, aucune commande ne peut être confirmée. Ce risque est jugé acceptable
  car il reflète une contrainte métier réelle, mais doit être mitigé par des timeouts clairs et une gestion
  d'erreur explicite (voir [04-conventions-erreurs.md](../04-conventions/04-conventions-erreurs.md)).
- Sans les mécanismes de fiabilisation prévus (Outbox, Idempotent Consumer, etc.), la cohérence à terme
  reste vulnérable à des pertes ou doublons d'événements en cas d'incident. Ces mécanismes sont documentés
  comme nécessaires mais reportés aux phases suivantes.

## Décisions ouvertes

- Calendrier et priorisation d'introduction des mécanismes de fiabilisation (Outbox en premier
  probablement, à confirmer) — non tranché, hors périmètre de cadrage documentaire actuel.
