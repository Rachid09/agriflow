# ADR-0002 — REST externe et communication synchrone interne

## Statut

**Accepted**

## Contexte

AgriFlow ERP doit exposer une API externe standard et permettre des communications synchrones entre
microservices lorsque nécessaire, sans généraliser un protocole plus complexe (gRPC) sans justification
précise.

## Décision

### Externe

- **REST/JSON** pour toutes les API exposées aux clients.
- **Documentation OpenAPI** obligatoire.
- **API Gateway** comme point d'entrée unique (routage, TLS, première validation du JWT).
- **JWT OAuth2/OIDC émis par Keycloak** requis pour toute requête authentifiée.

### Interne synchrone

- **REST reste autorisé** pour les opérations simples ne nécessitant pas de garantie de réponse immédiate
  stricte au sens transactionnel.
- **gRPC est introduit pour un unique cas identifié dans le MVP** : `sales-service` demande à
  `farm-service` de **vérifier et réserver** une quantité de récolte disponible.

### Justification du cas gRPC

La confirmation d'une commande de vente ne peut pas être prononcée sans savoir de façon certaine et
immédiate si la quantité demandée est disponible et a été effectivement réservée. Une communication
asynchrone introduirait une fenêtre d'incertitude incompatible avec le résultat attendu par l'utilisateur
(confirmation ou rejet immédiat). gRPC est retenu pour ce cas précis pour :

- un contrat fortement typé (Protobuf), réduisant les risques d'erreur d'intégration ;
- de meilleures performances et une gestion native des délais d'attente (timeouts) sur un appel critique
  du parcours de vente.

Aucun autre cas d'usage gRPC n'est retenu pour le MVP.

## Alternatives envisagées

| Alternative | Raison de non-retenue |
|---|---|
| Généraliser gRPC à toutes les communications internes | Complexité d'outillage et de gouvernance non justifiée pour des échanges simples ; REST reste suffisant et plus simple à faire évoluer pour ces cas. |
| Traiter la réservation en asynchrone avec compensation (saga) | Complexité de mise en œuvre disproportionnée par rapport au besoin immédiat de confirmation ; introduirait une expérience utilisateur dégradée (attente incertaine) pour un cas où la réponse peut être obtenue en quelques millisecondes. |

## Conséquences

### Avantages

- Un seul protocole (REST) à maîtriser pour la majorité des échanges, gRPC réservé et bien justifié pour le
  seul cas qui l'exige réellement.
- Contrat strict et performant sur le chemin critique de confirmation de commande.

### Risques

- Couplage temporel fort entre `sales-service` et `farm-service` sur l'appel gRPC : une indisponibilité de
  `farm-service` bloque la confirmation de commande. Ce risque est accepté car il reflète une contrainte
  métier réelle (on ne peut pas confirmer sans savoir), à mitiger par des timeouts et une gestion d'erreur
  claire (voir [04-conventions-erreurs.md](../04-conventions/04-conventions-erreurs.md)).
- Introduire un deuxième protocole (gRPC) ajoute une complexité d'outillage (génération de stubs,
  observabilité dédiée) qu'il faut assumer même pour un seul cas d'usage.

## Décisions ouvertes

- Q5 (voir [04-communications.md](../01-architecture/04-communications.md)) : arbitrage au cas par cas
  entre appel REST ponctuel et projection locale pour les lectures inter-services non critiques.
