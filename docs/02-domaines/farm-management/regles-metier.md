# Règles métier — Farm Management

| ID | Règle |
|---|---|
| RG-FARM-01 | La surface d'une parcelle doit être strictement positive. |
| RG-FARM-02 | Une date de récolte ne peut pas être antérieure à la date de début du cycle de culture associé. |
| RG-FARM-03 | Une récolte appartient obligatoirement à la même organisation (`tenant_id`) que la parcelle sur laquelle elle est enregistrée. |
| RG-FARM-04 | Une quantité ne peut pas être réservée deux fois (la réservation doit être atomique et vérifier la quantité réellement disponible au moment de la demande). |
| RG-FARM-05 | Une organisation suspendue ne peut plus créer de parcelle, de cycle de culture, ni enregistrer de récolte. |

## Précision sur RG-FARM-04

Cette règle est la justification métier directe du choix d'une communication **synchrone (gRPC)** entre
`sales-service` et `farm-service` pour la réservation : seule une vérification et une réservation
atomiques, avec réponse immédiate, permettent de garantir qu'une même quantité disponible n'est jamais
réservée deux fois en cas de commandes concurrentes. Voir
[ADR-0002](../../adr/ADR-0002-communications-synchrones.md).

## Décisions ouvertes

- Q11. Mécanisme technique précis de verrouillage/atomicité pour la réservation (verrou pessimiste,
  contrainte d'unicité, ou champ de version optimiste) — à trancher à l'implémentation.
