# Infrastructure de déploiement

Ce dossier accueillera les configurations de déploiement hors du poste de développement.

## État actuel : vide, volontairement

**Aucune configuration de déploiement n'existe.** Kubernetes, Helm et Terraform sont explicitement
hors du périmètre du bootstrap.

Aucun fichier n'a été créé pour « préparer le terrain » : une configuration Kubernetes ou Terraform
jamais appliquée donnerait une fausse impression de capacité de déploiement. Une configuration
d'infrastructure non testée est au mieux inutile, au pire dangereuse — elle sera écrite lorsqu'une
cible de déploiement réelle sera définie.

## Environnement local

Le développement local repose sur Docker Compose :
[`platform/compose/`](../platform/compose/) — voir
[le guide associé](../docs/05-developpement/07-docker-compose.md).

## Contenu envisagé à terme

| Dossier | Contenu |
|---|---|
| `docker/` | Fichiers Docker partagés éventuels |
| `kubernetes/` | Manifestes par service et par environnement |
| `helm/` | Charts de déploiement |
| `terraform/` | Provisionnement des ressources cloud |

## Prérequis avant d'écrire ces configurations

Plusieurs décisions doivent être prises au préalable :

- la cible de déploiement (fournisseur cloud, Kubernetes managé ou non) ;
- la stratégie de gestion des secrets
  ([voir le guide](../docs/05-developpement/15-variables-environnement.md)) ;
- la stratégie d'observabilité en environnement partagé
  ([ADR-0016](../docs/adr/ADR-0016-observabilite.md)) ;
- le registry d'images et la politique de versionnement.

Ces décisions engagent des coûts et des ressources externes : elles relèvent d'un arbitrage humain, pas
d'un choix technique par défaut.

## Principe à conserver

Chaque service doit rester **déployable indépendamment** ([ADR-0005](../docs/adr/ADR-0005-monorepo.md)).
Toute configuration ajoutée ici doit préserver cette propriété : pas de déploiement global obligatoire.
