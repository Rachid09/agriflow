# Glossaire

| Terme | Définition |
|---|---|
| **Tenant** | Une organisation cliente de la plateforme. Toute donnée métier est rattachée à un tenant via un `tenant_id` (identifiant de l'organisation). |
| **Organization** | Entité métier représentant un tenant, gérée par `organization-service`. |
| **Membership** | Entité reliant un `UserIdentity` à une `Organization`, portant son statut et ses rôles métier dans cette organisation. |
| **UserIdentity** | Représentation locale d'une identité technique Keycloak, identifiée par `keycloak_subject_id`. |
| **Bounded Context** | Frontière explicite au sein de laquelle un modèle de domaine et son langage ubiquitaire sont cohérents et valides (DDD). |
| **Open Host Service** | Service exposant une API stable et documentée destinée à être consommée par d'autres bounded contexts (DDD). |
| **Published Language** | Format d'échange partagé et documenté (API, schéma d'événement) permettant l'intégration entre bounded contexts sans partage de modèle interne (DDD). |
| **Anti-Corruption Layer (ACL)** | Couche de traduction protégeant le modèle interne d'un bounded context des concepts d'un contexte externe ou tiers (DDD). |
| **Cohérence immédiate** | Garantie qu'une opération est validée de façon synchrone avant confirmation (ex. réservation de récolte). |
| **Cohérence à terme (eventual consistency)** | Garantie que les systèmes convergeront vers un état cohérent après propagation asynchrone (ex. mise à jour de projection). |
| **Projection locale** | Copie locale, en lecture seule, de données possédées par un autre service, alimentée par événements, utilisée pour éviter les appels synchrones répétés. |
| **Prospect (Lead)** | Contact commercial non encore qualifié comme client dans le CRM. |
| **Cycle de culture** | Période délimitée (semis/plantation → récolte) associée à une parcelle et une culture donnée. |
| **ADR (Architecture Decision Record)** | Document court figeant une décision d'architecture, son contexte, ses alternatives et son statut. |

## Décisions ouvertes

Aucune. Ce glossaire sera enrichi au fil de l'avancement du projet.
