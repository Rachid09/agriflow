# ADR-0018 — Organisation de Docker Compose

## Statut

**Accepted**

## Contexte

L'environnement de développement local repose sur Docker Compose (contrainte fixe du projet). Il faut
définir son organisation : découpage en fichiers, profils, gestion des dépendances, des versions et des
données.

Contrainte structurante : le monorepo ne doit pas imposer de démarrage global. Un développeur doit
pouvoir ne lancer que l'infrastructure et exécuter les applications depuis son IDE.

## Décision

### Fichier unique avec profils

Un seul fichier, [`platform/compose/docker-compose.yml`](../../platform/compose/docker-compose.yml),
organisé par **profils Compose** :

| Profil | Composants |
|---|---|
| `infra` | PostgreSQL, Keycloak, Kafka, Kafka UI |
| `backend` | api-gateway, organization-service, farm-service, crm-service |
| `frontend` | web-admin |
| `full` | l'ensemble |

### Attente de disponibilité réelle

Chaque composant d'infrastructure déclare un `healthcheck`, et `depends_on` utilise
`condition: service_healthy`. Les services attendent donc que leurs dépendances soient **réellement
prêtes**, et non seulement que le conteneur existe.

### Versions centralisées

Toutes les versions d'images proviennent de `.env`. **Aucune image critique n'utilise `latest`.**

### Variables obligatoires

La syntaxe `${VARIABLE:?message}` est employée pour les mots de passe : Compose refuse de démarrer si
la variable manque, plutôt que de créer un service avec un mot de passe vide.

### Pas de `container_name`

Compose génère des noms préfixés par le projet, évitant les collisions avec d'autres piles présentes
sur le poste.

### Volumes nommés et persistance

`agriflow-postgres-data` et `agriflow-kafka-data` persistent entre les redémarrages. `make arreter` les
conserve ; seul `make nettoyer-donnees`, explicitement destructif et confirmé, les supprime.

### Ports par défaut décalés

PostgreSQL sur **5433** et api-gateway sur **8000**, plutôt que 5432 et 8080. Ces deux ports sont très
fréquemment occupés sur un poste de développement — un conflit de port produit une erreur déroutante
pour qui découvre le projet. Le cas s'est effectivement présenté pendant le bootstrap : les deux ports
étaient déjà pris.

## Alternatives envisagées

| Alternative | Raison de non-retenue |
|---|---|
| **Plusieurs fichiers combinés par `-f`** | Découpage plus modulaire, mais impose de mémoriser les combinaisons de fichiers. Les profils offrent la même modularité avec une seule source de vérité. |
| **Fichier unique sans profils** | Imposerait de démarrer toute la pile (environ 4 Go de RAM) même pour un besoin limité à l'infrastructure. |
| **`depends_on` simple (sans condition)** | N'attend que la création du conteneur : les services démarreraient avant que PostgreSQL ou Keycloak soient prêts, provoquant des échecs intermittents. |
| **Tags `latest`** | Rendrait l'environnement non reproductible : une image peut changer sans préavis. |
| **`container_name` explicite** | Empêche plusieurs piles de coexister et complique l'isolation entre projets. |

## Conséquences

### Avantages

- Un développeur peut ne démarrer que ce dont il a besoin.
- Démarrage ordonné et fiable grâce aux healthchecks.
- Environnement reproductible : versions figées, variables obligatoires vérifiées.
- Les données survivent aux redémarrages ; leur suppression est un acte délibéré.

### Risques

- La pile complète consomme environ 4 Go de RAM : significatif sur une machine limitée. Le mode
  « infrastructure seule » est recommandé au quotidien.
- Le healthcheck de Keycloak utilise le descripteur réseau de bash, l'image ne contenant ni `curl` ni
  `wget`. Cette construction est moins lisible qu'un simple appel HTTP et pourrait casser si l'image
  changeait de base.
- Les profils exigent d'être explicitement passés : `docker compose up` sans profil ne démarre rien,
  ce qui peut surprendre. Les cibles `make` encapsulent cette contrainte.

## Décisions ouvertes

- Ajout d'un profil `observabilite` : lié à [ADR-0016](ADR-0016-observabilite.md), reporté.
- Limites de ressources par conteneur (`deploy.resources`) : non définies, la pile restant gérable à
  cette échelle. À reconsidérer si le nombre de services augmente.
