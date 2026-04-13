# Contrats — asyncapi

Contrats AsyncAPI décrivant les événements publiés sur Kafka.

## État actuel

| Contrat | Producteur | Événements |
|---|---|---|
| [organization-events.yaml](organization-events.yaml) | organization-service | `OrganizationCreated`, `OrganizationSuspended`, `OrganizationReactivated`, `MembershipCreated`, `MembershipRolesChanged`, `MembershipRevoked` |
| [farm-events.yaml](farm-events.yaml) | farm-service | `PlotCreated`, `CropCycleStarted`, `HarvestRecorded` |
| [crm-events.yaml](crm-events.yaml) | crm-service | `LeadConverted`, `CustomerCreated` |

Enveloppe et nommage : [ADR-0019](../../docs/adr/ADR-0019-format-evenements-et-topics.md). Les autres
événements prévus sont listés dans [les conventions](../../docs/04-conventions/03-conventions-evenements.md).
