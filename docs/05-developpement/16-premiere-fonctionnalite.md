# Première fonctionnalité de bout en bout : les cycles de culture

Exercice guidé. Le backend existe déjà (`farm-service`, `/api/v1/crop-cycles`). Il s'agit de construire
l'écran en reproduisant la fonctionnalité de référence **Parcelles**, puis de comprendre le trajet
complet d'une requête.

## 1. Le trajet d'une requête

```mermaid
sequenceDiagram
    participant UI as web-admin (Vue)
    participant KC as Keycloak
    participant GW as api-gateway :8000
    participant FS as farm-service
    participant DB as farm_db
    participant K as Kafka
    UI->>KC: connexion (PKCE) → jeton JWT
    UI->>GW: POST /api/v1/crop-cycles<br/>Authorization + X-Tenant-Id
    GW->>GW: valide la signature du JWT (JWKS)
    GW->>FS: route la requête (jeton conservé)
    FS->>DB: adhésion active dans tenant_members ? rôle autorisé ?
    FS->>DB: INSERT crop_cycles + INSERT outbox_events (même transaction)
    FS-->>UI: 201 + cycle créé
    FS->>K: relais outbox → agriflow.farm.crop-cycle-started
```

Points clés :

- La gateway **authentifie** (jeton valide), le service **autorise** (adhésion, rôle, tenant).
- `farm-service` n'appelle jamais `organization-service` : il lit sa **projection locale**, alimentée
  par les événements Kafka ([ADR-0021](../adr/ADR-0021-adhesions-et-propagation-des-droits.md)).
- L'événement n'est publié qu'après le commit, via l'outbox
  ([ADR-0020](../adr/ADR-0020-transactional-outbox.md)).

## 2. À construire

| Étape | Fichier | Modèle |
|---|---|---|
| Types + appels API | `apps/web-admin/src/api/cyclesCulture.ts` | `src/api/parcelles.ts` |
| Écran | `apps/web-admin/src/views/CyclesCultureView.vue` | `src/views/ParcellesView.vue` |
| Route `/cycles-culture` (`meta.exigeOrganisation`) | `src/router/index.ts` | route `parcelles` |
| Lien de navigation | `src/App.vue` | lien Parcelles |
| Test du module API | `src/api/__tests__/cyclesCulture.spec.ts` | `clientHttp.spec.ts` |

Fonctions attendues dans `cyclesCulture.ts`, avec `avecTenant: true` :

- `listerCycles(plotId?)` : `GET /api/v1/crop-cycles?plotId=…` ;
- `demarrerCycle({ plotId, crop, startDate, expectedEndDate? })` : `POST /api/v1/crop-cycles` ;
- `cloreCycle(id, endDate)` : `POST /api/v1/crop-cycles/{id}/close`.

Les types viennent de `CropCycleResponse`, `StartCropCycleRequest` et `CloseCropCycleRequest` dans
`services/farm-service/.../api/FarmDtos.java`. Les dates sont des chaînes `YYYY-MM-DD`, et `status`
vaut `ACTIVE` ou `CLOSED` (`CropCycle.Status`).

L'écran doit :

1. lister les cycles et filtrer par parcelle (liste déroulante remplie par `listerParcelles()`) ;
2. démarrer un cycle (formulaire réservé à `ORG_ADMIN` et `FARM_MANAGER`) ;
3. clore un cycle actif ;
4. afficher les erreurs du service, avec leur message et leur `correlationId`.

Pour tester les erreurs, essayez de clore un cycle deux fois, ou de saisir une date de fin
antérieure au début. Ce sont les règles de `CropCycle.java`. Le service répond par un Problem
Details, à afficher tel quel.

## 3. À faire / à ne pas faire

| À faire | À ne pas faire |
|---|---|
| Passer par `appelerApi` | `fetch` direct dans un composant |
| `avecTenant: true` pour farm et crm | Construire `X-Tenant-Id` à la main |
| Recharger quand `organisationCouranteId` change | Garder en mémoire des données d'une autre organisation |
| Masquer un bouton avec `aRole()` | Considérer ce masquage comme une sécurité |
| Reprendre les noms et types des DTO | Inventer des champs que le service ne renvoie pas |
| Laisser la règle métier au domaine Java | Dupliquer la logique métier côté Vue (une validation de saisie simple suffit) |

## 4. Vérifier

```bash
cd apps/web-admin
npm run type-check && npm run lint && npm run test:unit
```

Ensuite, dans le navigateur :

1. connectez-vous en `dev-user` (rôle FARM_MANAGER dans l'organisation de test) ;
2. créez un cycle ;
3. vérifiez l'événement dans Kafka UI (http://localhost:8090), topic `agriflow.farm.crop-cycle-started`.

## 5. Suite du parcours

Chaque étape introduit une notion d'architecture nouvelle :

1. **Récoltes** (frontend seul) : `POST /api/v1/harvests`, rattachées à un cycle actif.
2. **Clients CRM** (frontend seul) : autre service, mêmes règles de tenant ; rôle `SALES_MANAGER`.
3. **Archivage d'une parcelle** (backend + frontend) : nouvel endpoint, règle de domaine, migration
   Flyway, nouvel événement dans l'outbox, contrat AsyncAPI mis à jour.
4. **Consommer un événement** : faire réagir `crm-service` à un événement `farm`. Cette étape couvre
   la projection locale, l'idempotence et le DLT ([ADR-0022](../adr/ADR-0022-tenant-courant-et-consommateurs.md)).
5. **sales-service** (phase 5 du plan) : premier appel synchrone gRPC.
