# Règles métier — Sales Management

| ID | Règle |
|---|---|
| RG-SALES-01 | Une commande doit contenir au moins une ligne. |
| RG-SALES-02 | Les quantités commandées doivent être strictement positives. |
| RG-SALES-03 | Une quantité ne peut pas être réservée deux fois (règle portée techniquement par `farm-service`, voir RG-FARM-04, mais impactant directement le flux de confirmation de commande). |
| RG-SALES-04 | Une commande confirmée ne peut plus être modifiée librement (toute modification après confirmation suit un processus distinct, hors périmètre du MVP — ex. annulation). |
| RG-SALES-05 | Une organisation suspendue ne peut plus créer ni confirmer de commande. |
| RG-SALES-06 | Une commande ne peut être associée qu'à un client et à des lignes de production appartenant à la même organisation (`tenant_id`) que la commande. |

## Décisions ouvertes

- Q14. Processus d'annulation ou de modification d'une commande confirmée (hors MVP, mentionné pour
  mémoire — voir Q13 dans [domaine.md](domaine.md)).
