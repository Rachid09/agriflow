# Parcours métier — De la création d'organisation à la commande confirmée

Ce document décrit le parcours end-to-end de référence du MVP, traversant les quatre bounded contexts
métier et illustrant l'usage combiné de REST, gRPC et Kafka.

## Étapes

1. Un **administrateur plateforme** crée une organisation (`organization-service`).
2. Un **administrateur d'organisation** invite un utilisateur (`organization-service`).
3. L'utilisateur accepte l'invitation et rejoint l'organisation — création d'un `Membership`
   (`organization-service`).
4. Un **exploitant** crée une parcelle (`farm-service`).
5. Il crée un cycle de culture pour cette parcelle (`farm-service`).
6. Il enregistre une récolte disponible (`farm-service`).
7. Un **commercial** crée un prospect dans le CRM (`crm-service`).
8. Il convertit le prospect en client (`crm-service`).
9. Il crée une commande de vente associée au client et à la production disponible (`sales-service`).
10. Le système vérifie et réserve la quantité disponible — appel **gRPC** de `sales-service` vers
    `farm-service` (réponse immédiate).
11. La commande est confirmée (ou rejetée si la réservation échoue).
12. Des **événements métier** sont publiés à chaque étape significative (voir tableau ci-dessous).
13. Les opérations importantes sont **auditées**.

## Diagramme de séquence

```mermaid
sequenceDiagram
    actor AdminPF as Administrateur plateforme
    actor AdminOrg as Administrateur d'organisation
    actor Exploitant
    actor Commercial
    participant OM as organization-service
    participant FM as farm-service
    participant CRM as crm-service
    participant SM as sales-service
    participant Kafka

    AdminPF->>OM: Créer organisation
    OM-->>Kafka: OrganizationCreated
    AdminOrg->>OM: Inviter utilisateur
    OM-->>Kafka: (invitation, hors liste d'événements figée)
    Note over OM: Utilisateur accepte l'invitation
    OM-->>Kafka: MembershipCreated

    Exploitant->>FM: Créer parcelle
    FM-->>Kafka: PlotCreated
    Exploitant->>FM: Créer cycle de culture
    FM-->>Kafka: CropCycleStarted
    Exploitant->>FM: Enregistrer récolte
    FM-->>Kafka: HarvestRecorded

    Commercial->>CRM: Créer prospect
    Commercial->>CRM: Convertir prospect en client
    CRM-->>Kafka: LeadConverted
    CRM-->>Kafka: CustomerCreated

    Commercial->>SM: Créer commande de vente
    SM-->>Kafka: SaleOrderSubmitted
    SM->>FM: gRPC — Vérifier et réserver quantité
    FM-->>SM: Réservation OK / KO
    FM-->>Kafka: HarvestReserved

    alt Réservation réussie
        SM-->>Kafka: SaleOrderConfirmed
    else Réservation échouée
        SM-->>Kafka: SaleOrderRejected
    end

    Note over OM,SM: Chaque opération importante est auditée
```

## Répartition synchrone / asynchrone

| Étape | Type de communication | Justification |
|---|---|---|
| Vérification + réservation de quantité (10) | **Synchrone (gRPC)** | Réponse immédiate requise pour confirmer ou rejeter la commande — voir [ADR-0002](../adr/ADR-0002-communications-synchrones.md) |
| Toutes les autres propagations (événements du tableau ci-dessus) | **Asynchrone (Kafka)** | Cohérence à terme acceptable — voir [ADR-0006](../adr/ADR-0006-coherence-distribuee.md) |

## Hors périmètre de ce parcours

- Facturation de la commande confirmée (Billing Service, backlog).
- Portail self-service pour le client final (le client reste un objet métier géré par le commercial).

## Décisions ouvertes

- Q15. Format et destination exacte de l'audit (service dédié futur, ou log structuré par service dans le
  MVP) — non tranché, voir [04-conventions/04-conventions-erreurs.md](../04-conventions/04-conventions-erreurs.md)
  pour les conventions générales de traçabilité applicables en attendant.
