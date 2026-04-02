# Domaine — Customer Relationship Management (CRM)

## Responsabilité

`crm-service` gère les prospects (leads) et les clients d'une organisation. Le client final est une entité
métier gérée par l'équipe commerciale : **il n'a pas d'accès self-service** dans le MVP (voir
[00-cadrage/02-perimetre-mvp.md](../../00-cadrage/02-perimetre-mvp.md)).

## Modèle conceptuel

```mermaid
classDiagram
    class Lead {
        +id : string
        +tenant_id : string
        +nom : string
        +statut : StatutLead
        +converti : boolean
    }
    class Customer {
        +id : string
        +tenant_id : string
        +nom : string
        +contact : string
    }

    Lead "0..1" --> "0..1" Customer : conversion
```

- **Lead** (prospect) : contact commercial non encore qualifié comme client.
- **Customer** (client) : entité créée lors de la conversion d'un prospect, ou directement.

## Événements publiés

| Événement | Déclencheur |
|---|---|
| `LeadConverted` | Un prospect est converti en client |
| `CustomerCreated` | Un client est créé |

## Règles métier

Voir [regles-metier.md](regles-metier.md).

## Décisions ouvertes

- Q12. Un client peut-il être créé sans passer par un prospect (création directe), ou la conversion de
  prospect est-elle le seul chemin dans le MVP ? Le parcours de référence (voir
  [03-parcours-metier](../../03-parcours-metier/01-organisation-a-commande-confirmee.md)) suppose la
  conversion de prospect, sans exclure formellement la création directe.
