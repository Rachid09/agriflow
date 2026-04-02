# Communications

Trois canaux de communication sont utilisés, chacun justifié par un besoin précis. Détail des décisions
dans [ADR-0002](../adr/ADR-0002-communications-synchrones.md) et [ADR-0003](../adr/ADR-0003-kafka.md).

## Communication externe (client ↔ plateforme)

- **REST/JSON** pour toutes les API exposées aux clients (interface web, intégrations tierces).
- **Documentation OpenAPI** obligatoire pour chaque API exposée.
- **API Gateway** comme point d'entrée unique : routage vers les microservices, terminaison TLS,
  validation initiale du JWT.
- **JWT OAuth2/OIDC émis par Keycloak** requis pour toute requête authentifiée.

## Communication synchrone interne (service à service)

- **REST reste autorisé** pour les opérations simples ne nécessitant pas de garantie de performance
  particulière (ex. lecture d'une fiche organisation par un autre service).
- **gRPC est introduit uniquement pour un cas métier précis** nécessitant une réponse immédiate et un
  contrat fortement typé : **`sales-service` demande à `farm-service` de vérifier et réserver une
  quantité de récolte disponible.**

### Pourquoi gRPC ici et pas ailleurs

La confirmation d'une commande de vente ne peut pas se faire sans savoir, de façon certaine et immédiate,
si la quantité demandée est disponible et a été effectivement réservée. Un mécanisme asynchrone
introduirait une fenêtre d'incertitude incompatible avec l'expérience attendue (confirmation immédiate ou
rejet immédiat de la commande). gRPC est retenu pour ce cas précis pour son contrat strict (Protobuf), sa
performance et sa gestion native des délais d'attente (timeouts) — pas par principe général de
remplacement de REST.

Aucun autre cas d'usage gRPC n'est identifié pour le MVP. Tout nouveau cas devra être justifié
individuellement plutôt que d'étendre gRPC par défaut.

## Communication asynchrone (événementielle)

- **Kafka** est retenu comme plateforme d'événements métier (justification dans
  [ADR-0003](../adr/ADR-0003-kafka.md)).

### Exemples d'événements métier

| Événement | Producteur |
|---|---|
| `OrganizationCreated` | organization-service |
| `MembershipCreated` | organization-service |
| `OrganizationSuspended` | organization-service |
| `PlotCreated` | farm-service |
| `CropCycleStarted` | farm-service |
| `HarvestRecorded` | farm-service |
| `HarvestReserved` | farm-service |
| `LeadConverted` | crm-service |
| `CustomerCreated` | crm-service |
| `SaleOrderSubmitted` | sales-service |
| `SaleOrderConfirmed` | sales-service |
| `SaleOrderRejected` | sales-service |

Voir les conventions détaillées dans
[04-conventions/03-conventions-evenements.md](../04-conventions/03-conventions-evenements.md) et
[ADR-0008](../adr/ADR-0008-evenements-metier.md).

### Usages de l'asynchrone

- Propager les changements d'état entre bounded contexts.
- Alimenter des projections locales en lecture seule.
- Déclencher des notifications (consommées par `notification-service`).
- Mettre à jour des modèles de lecture / tableaux de bord.
- Découpler les traitements ne nécessitant pas de réponse immédiate.

## Vue d'ensemble

```mermaid
flowchart TB
    subgraph Externe
        Client[Client web / intégration]
    end
    Client -->|"REST/JSON + JWT\n(OpenAPI)"| GW[API Gateway]
    GW --> OM[organization-service]
    GW --> FM[farm-service]
    GW --> CRM[crm-service]
    GW --> SM[sales-service]

    SM -->|"gRPC (réservation)\nréponse immédiate"| FM
    OM -->|REST simple\nsi besoin ponctuel| FM

    OM -. Kafka .-> Topics[(Topics Kafka)]
    FM -. Kafka .-> Topics
    CRM -. Kafka .-> Topics
    SM -. Kafka .-> Topics
    Topics -. Kafka .-> NS[notification-service]
```

## Décisions ouvertes

- Q5. Choix définitif entre requêtes REST ponctuelles et projections locales pour les lectures
  inter-services non critiques (au cas par cas selon la fréquence d'appel).
