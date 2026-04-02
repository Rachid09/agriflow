# Domaine — Farm Management

## Responsabilité

`farm-service` gère les parcelles agricoles, les cycles de culture et les récoltes. Il est également
**fournisseur (Supplier)** pour `sales-service` concernant la disponibilité et la réservation de
production (voir [Context Map](../../01-architecture/02-context-map.md)).

## Modèle conceptuel

```mermaid
classDiagram
    class Plot {
        +id : string
        +tenant_id : string
        +nom : string
        +surface : decimal
    }
    class CropCycle {
        +id : string
        +date_debut : date
        +date_fin_prevue : date
    }
    class Harvest {
        +id : string
        +date_recolte : date
        +quantite_disponible : decimal
        +quantite_reservee : decimal
    }

    Plot "1" -- "0..*" CropCycle
    CropCycle "1" -- "0..*" Harvest
```

- **Plot** (parcelle) : appartient à une organisation (`tenant_id`), a une surface et une localisation.
- **CropCycle** (cycle de culture) : période délimitée de culture sur une parcelle.
- **Harvest** (récolte) : quantité récoltée à une date donnée, avec une quantité disponible pour la vente
  et une quantité déjà réservée.

## Interface exposée à Sales Management

- **gRPC (synchrone)** : vérification et réservation d'une quantité de récolte disponible — voir
  [04-communications.md](../../01-architecture/04-communications.md) et
  [ADR-0002](../../adr/ADR-0002-communications-synchrones.md).
- **Kafka (asynchrone)** : `HarvestRecorded` (nouvelle récolte disponible), `HarvestReserved`
  (confirmation de réservation).

## Règles métier

Voir [regles-metier.md](regles-metier.md).

## Décisions ouvertes

Aucune décision structurante ouverte propre à ce domaine au-delà de celles déjà listées dans l'architecture
transverse.
