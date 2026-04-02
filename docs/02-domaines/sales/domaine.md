# Domaine — Sales Management

## Responsabilité

`sales-service` gère les commandes de vente : création, réservation de production auprès de
`farm-service`, confirmation ou rejet. C'est le service **downstream** vis-à-vis de Farm Management
(Customer/Supplier) et de CRM (Customer/Supplier) — voir
[Context Map](../../01-architecture/02-context-map.md).

La facturation complète (émission de facture, règles fiscales) est **hors périmètre** de ce service dans
le MVP ; elle sera portée par un futur **Billing Service**.

## Modèle conceptuel

```mermaid
classDiagram
    class SaleOrder {
        +id : string
        +tenant_id : string
        +customer_id : string
        +statut : StatutCommande
    }
    class SaleOrderLine {
        +id : string
        +harvest_id : string
        +quantite : decimal
    }

    SaleOrder "1" -- "1..*" SaleOrderLine
```

- **SaleOrder** (commande de vente) : associée à un client (référence à `Customer` de CRM, via
  identifiant uniquement) et à une organisation.
- **SaleOrderLine** (ligne de commande) : référence une récolte disponible (`Harvest` de Farm Management,
  via identifiant uniquement) et une quantité.

`sales-service` ne réplique pas les modèles `Customer` ou `Harvest` : il conserve uniquement les
identifiants nécessaires et, si besoin, une projection locale minimale (ex. nom du client pour affichage).

## Interaction avec Farm Management

Au moment de la soumission d'une commande, `sales-service` appelle `farm-service` en **gRPC** pour
vérifier et réserver la quantité demandée sur la récolte concernée (réponse immédiate, voir
[ADR-0002](../../adr/ADR-0002-communications-synchrones.md)). Si la réservation échoue, la commande est
rejetée (`SaleOrderRejected`) ; si elle réussit, la commande est confirmée (`SaleOrderConfirmed`).

## Événements publiés

| Événement | Déclencheur |
|---|---|
| `SaleOrderSubmitted` | Une commande est soumise, avant réservation |
| `SaleOrderConfirmed` | La réservation a réussi, la commande est confirmée |
| `SaleOrderRejected` | La réservation a échoué |

## Règles métier

Voir [regles-metier.md](regles-metier.md).

## Décisions ouvertes

- Q13. Politique exacte de gestion des commandes partiellement livrables (quantité demandée supérieure à
  la disponibilité) — rejet total ou proposition de quantité partielle ? Le MVP suppose un rejet total par
  simplicité, à confirmer.
