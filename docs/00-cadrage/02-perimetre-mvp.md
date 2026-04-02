# Périmètre fonctionnel du MVP

## Inclus dans le MVP

- **Gestion des organisations (tenants)** : création d'organisation, adhésion (Membership) d'utilisateurs
  à une ou plusieurs organisations, invitations, activation/suspension.
- **Gestion des exploitations** : parcelles, cycles de culture, récoltes.
- **CRM** : prospects, conversion de prospect en client, fiches client.
- **Ventes** : commande de vente associée à un client et à une production disponible, avec réservation de
  quantité et confirmation.
- **Événementiel métier** de base (publication d'événements Kafka pour les changements d'état importants).
- **Audit** des opérations métier importantes.

Le détail du parcours complet est décrit dans
[03-parcours-metier/01-organisation-a-commande-confirmee.md](../03-parcours-metier/01-organisation-a-commande-confirmee.md).

## Explicitement exclu du MVP (backlog)

- Facturation électronique et comptabilité complète (Billing and Accounting Service).
- Gestion avancée des stocks multi-entrepôts et traçabilité de lot (Inventory Management).
- Approvisionnement / achats (Procurement Management).
- Notifications multi-canal complètes (Notification Management) — un premier service `notification-service`
  sera introduit après les 4 premiers services métier, mais uniquement à titre d'exercice de consommation
  d'événements asynchrones (voir [01-architecture/03-vue-microservices.md](../01-architecture/03-vue-microservices.md)).
- Gestion documentaire (Document Management).
- Télémétrie / IoT.
- Recherche et reporting avancés (Search and Reporting).
- Portail self-service pour le client final.

## Portée précise du parcours end-to-end du MVP

Le parcours métier de référence couvre, de bout en bout : création d'organisation → invitation et adhésion
d'un utilisateur → création de parcelle → cycle de culture → récolte → prospect → client → commande de
vente → réservation → confirmation → événements → audit.

La facturation n'est **pas** incluse dans ce parcours : une commande confirmée constitue le point final du
MVP côté ventes.

## Décisions ouvertes

- Aucune décision structurante n'est laissée ouverte sur le périmètre du MVP à ce stade : le périmètre
  ci-dessus est validé par l'utilisateur.
