# Environnement Docker Compose

Fichier : [`platform/compose/docker-compose.yml`](../../platform/compose/docker-compose.yml)

## Profils

| Profil | Composants | Usage |
|---|---|---|
| `infra` | PostgreSQL, Keycloak, Kafka, Kafka UI | Développement quotidien |
| `backend` | api-gateway, organization-service, farm-service, crm-service | Validation conteneurisée |
| `frontend` | web-admin | Validation du build de production |
| `full` | tout | Démonstration complète |

```bash
make infra-demarrer   # profil infra
make dev-demarrer     # infra + backend + frontend
```

## Choix de conception

### Healthchecks et démarrage ordonné

Chaque composant d'infrastructure déclare un `healthcheck`, et `depends_on` utilise
`condition: service_healthy`. Les services attendent donc la **disponibilité réelle** de leurs
dépendances, pas seulement la création du conteneur — ce qui évite les échecs au démarrage.

Le healthcheck de Keycloak utilise le descripteur réseau de bash plutôt que `curl` ou `wget` : l'image
Keycloak ne contient ni l'un ni l'autre.

### Versions d'images centralisées

Toutes les versions sont définies dans `.env`. **Aucune image critique n'utilise `latest`** : une
image non versionnée peut changer sans prévenir et rendre un environnement non reproductible.

### Pas de `container_name`

Compose génère des noms préfixés par le projet, ce qui évite les collisions avec d'autres piles Docker
sur le même poste.

### Variables obligatoires

La syntaxe `${VARIABLE:?message}` est utilisée pour les mots de passe : Compose refuse de démarrer si
la variable est absente, au lieu de créer un service avec un mot de passe vide.

### Volumes nommés

`agriflow-postgres-data` et `agriflow-kafka-data` sont des volumes nommés, donc persistants entre les
redémarrages. `make arreter` les conserve ; seul `make nettoyer-donnees` les supprime.

## Isolation des identifiants

Chaque service reçoit **uniquement** les identifiants de sa propre base
([ADR-0001](../adr/ADR-0001-strategie-multi-tenant.md)). Vérification :

```bash
make verifier-isolation
```

## Ressources

La pile complète consomme environ 4 Go de RAM. Sur une machine limitée, démarrer uniquement
`make infra-demarrer` et lancer les applications hors Docker.

> Docker Desktop dispose de son propre disque virtuel. Un disque hôte libre ne garantit pas que Docker
> ait de l'espace — voir [08-depannage.md](08-depannage.md).

## Valider la configuration

```bash
make verifier-compose
```

## Ce qui n'est pas configuré

- Aucune stack d'observabilité (reportée — voir [ADR-0016](../adr/ADR-0016-observabilite.md)).
- Aucun `notification-service` (prévu après les quatre services métier).
- Aucune configuration Kubernetes ou Helm.
