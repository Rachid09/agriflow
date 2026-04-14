# FACTS — inventaire factuel pour l'étude de cas

Source unique de vérité pour `agriflow-case-study.md`. Chaque ligne a été vérifiée dans le code,
la configuration ou la documentation du dépôt.

**Niveau de preuve** : `code+tests` = code présent et tests exécutés avec succès pendant cet inventaire ·
`code` = code ou configuration présents, non exécutés ici · `doc` = décrit dans la documentation seulement.

**Limite de cet inventaire** : Docker n'était pas disponible sur la machine. L'infrastructure locale
(`make infra-demarrer`, `make sante`, `make verifier-isolation`) n'a donc **pas** été lancée, et les
12 tests d'intégration Testcontainers n'ont pas tourné. Aucune capture d'écran n'a pu être prise.

## 1. Chiffres vérifiés

| Élément | Valeur | Comment c'est vérifié |
|---|---|---|
| Projets Spring Boot | **4** : `api-gateway`, `organization-service`, `farm-service`, `crm-service` | `services/*/pom.xml` |
| Application frontend | **1** : `web-admin` (Vue 3 + TypeScript) | `apps/web-admin/package.json` |
| `sales-service`, `notification-service` | **n'existent pas** | aucun dossier ; cités seulement dans la doc |
| ADR | **18**, tous `Accepted` au moins en partie ; parties `Proposed` dans ADR-0004, 0006, 0007, 0008 | `docs/adr/`, section « Statut » |
| Endpoints métier | **3** : `POST /api/v1/organizations`, `GET /api/v1/organizations/{id}`, `GET /api/v1/organizations/by-code/{code}` | `OrganizationController` ; aucun autre `@*Mapping` dans `services/*/src/main` |
| Endpoints techniques | actuator (health, info, metrics, prometheus sur organization) ; OpenAPI/Swagger UI sur les 3 services métier | `application.yml` |
| Migrations Flyway | **1** (`V1__create_organizations_table.sql`), uniquement `organization-service` | `src/main/resources/db/migration` |
| Bases PostgreSQL | **4** (organization, farm, crm, keycloak), un utilisateur dédié chacune | `platform/postgres/init/` |
| Services Docker Compose | **9** : postgres, keycloak, kafka, kafka-ui, 4 services Spring, web-admin (profils `infra`, `backend`, `frontend`, `full`) | `docker-compose.yml` |
| Tests exécutés (`make tests`) | **89 réussis, 0 échec** : gateway 2, organization 81, farm 1, crm 1, web-admin 4 | sortie Maven et Vitest |
| Tests d'intégration | **12** méthodes `@Test` dans `OrganizationPersistenceIT`, **non exécutées** (Docker) | décompte des annotations |
| Format et lint | `make verifier` (format, lint, tests, syntaxe Compose) : vert | exécuté |
| Rôles Keycloak | 2 : `agriflow-user`, `agriflow-platform-admin` ; 3 clients ; 2 utilisateurs de dev | `agriflow-realm.json` |
| Producers / consumers Kafka | **0 / 0** | voir §3 |
| Topics Kafka | **0** | voir §3 |
| Fichiers de contrat (OpenAPI, AsyncAPI, Protobuf, events) | **0** : seuls des `README.md` | `contracts/` |

## 2. Capacités : BUILT / DESIGNED / NEXT

| Capacité | BUILT | DESIGNED | NEXT |
|---|---|---|---|
| Monorepo, 4 services + 1 app | ✔ `code` : structure, poms, Dockerfiles, build Maven (ADR-0005) | — | — |
| Création / lecture d'organisation | ✔ `code+tests` : domaine (`Organization`, `OrganizationCode`, `OrganizationName`, `OrganizationStatus`), cas d'usage, contrôleur, persistance JPA, migration | — | Modification, suspension via API, suppression, liste (non implémentés) |
| Statut `SUSPENDED` | ✔ valeur autorisée par le domaine et la contrainte SQL | Transition de suspension non exposée (aucune méthode de domaine, aucun endpoint) | Suspension (événement `OrganizationSuspended` prévu) |
| Une base par service | ✔ `code` : bases, utilisateurs et `REVOKE ALL FROM PUBLIC` créés à l'init ; `organization-service` ne reçoit que ses identifiants (ADR-0007) | — | — |
| Vérification d'isolation | ✔ `code` : `scripts/verifier-isolation-bases.sh` teste 3 accès autorisés et 7 accès refusés (**non exécuté ici**) | — | — |
| Authentification Keycloak / JWT | ✔ `code` : realm importable (client SPA public avec PKCE S256, client confidentiel, rôles) ; validation **locale** du JWT par JWKS sur gateway et 3 services ; convertisseur `realm_access.roles` ; tests 401 / 403 / 200 (`code+tests`) | Propagation des droits (claims enrichis vs projections) : ADR-0004 `Proposed` | Connexion dans la SPA |
| Autorisation | ✔ `code+tests` : `agriflow-platform-admin` requis sur `/api/v1/organizations/**`. Farm et CRM : « authentifié » seulement, sans endpoint métier | Contrôle d'adhésion (`Membership`) | `Membership`, invitations |
| Login dans web-admin | ✘ aucune bibliothèque OIDC, aucun flux de connexion ; seule la page « État des services » existe | — | Intégration Keycloak (le routeur le mentionne comme futur) |
| Multi-tenance | Partiel : `organizations.id` joue le rôle de `tenantId` (commentaire de migration, ADR-0001) | Colonne `tenant_id` sur chaque donnée métier ; filtrage de chaque requête par tenant ; `tenantId` du JWT jamais suffisant | Tout cela dépend de `Membership` ; **aucune colonne `tenant_id`, aucun filtre par tenant dans le code** |
| API Gateway | ✔ `code+tests` : routes organization / farm / crm, JWT obligatoire, CORS, timeouts (connexion 3 s, réponse 10 s) | — | La route `/memberships/**` existe sans endpoint derrière |
| Correlation ID (HTTP) | ✔ `code` : filtre sur la gateway (validation regex, génération UUID) et dans chaque service (MDC), logs JSON (logstash encoder) | — | — |
| Correlation ID (événements) | ✘ | Champ prévu dans la structure d'événement (ADR-0008, statut `Proposed`) | Avec la première publication |
| Gestion d'erreurs | ✔ `code+tests` sur organization (ProblemType, ErrorCode, handler technique) | Conventions : `docs/04-conventions/04-conventions-erreurs.md` | — |
| Kafka : broker | ✔ `code` : `apache/kafka` 4.3.1 en KRaft, broker unique, 2 listeners, **création automatique de topics désactivée** (`false`), Kafka UI (**non démarré ici**) | — | — |
| Kafka : producers, consumers, topics | ✘ **aucun** : pas de `spring-kafka`, pas de `KafkaTemplate`, pas de `@KafkaListener`, pas de création de topic | Catalogue de 12 événements, nommage, structure minimale (ADR-0003, ADR-0008, conventions) | Premier événement : `OrganizationCreated` |
| Contrats AsyncAPI / OpenAPI / Protobuf | ✘ dossiers avec README uniquement. OpenAPI est généré à l'exécution par springdoc, pas versionné | Rôle des contrats décrit dans `contracts/README.md` | Contrats AsyncAPI avant la création des topics (ADR-0017) |
| Transactional Outbox | ✘ | Anticipé (ADR-0006, ADR-0008 `Proposed`) | Non planifié (« calendrier non tranché », ADR-0008) |
| Idempotent Consumer, Retry/backoff, DLQ, versionnement | ✘ | Anticipés, `Proposed` | Non planifiés |
| Saga | ✘ | Anticipée | Non planifiée |
| gRPC (réservation de récolte) | ✘ aucun `.proto`, aucune dépendance gRPC | ADR-0002 `Accepted` : cas unique `sales-service` → `farm-service` | Dépend de `sales-service`, inexistant |
| `farm-service`, `crm-service` | Squelettes : sécurité, health, filtre de corrélation, Flyway/JPA configurés, **0 endpoint, 0 migration**, 1 test de démarrage chacun | Domaines et règles métier documentés | Aucun calendrier dans le dépôt |
| Observabilité | ✔ `code` : actuator, logs JSON, corrélation | Stack complète reportée (ADR-0016) | — |
| Qualité | ✔ Spotless / palantir-java-format, Oxlint, ESLint, Prettier, Vitest, Testcontainers | — | — |
| CI | ✘ seul `.github/workflows/ci.yml.exemple` (non actif) | `docs/05-developpement/13-ci.md` | Activation |
| Documentation | ✔ 18 ADR, docs de cadrage, architecture, 4 domaines, conventions, développement, en français (ADR-0009) | — | — |

## 3. Preuves négatives (recherches réalisées)

- `spring-kafka`, `kafka-clients`, `KafkaTemplate`, `KafkaListener`, `KafkaProducer`, `KafkaConsumer`
  dans `services/` et `apps/` (poms, Java, YAML, TS, Vue, JSON) : **aucune occurrence**.
- `SPRING_KAFKA_BOOTSTRAP_SERVERS` est défini dans le bloc d'environnement commun de Compose, mais aucun
  service n'embarque de client Kafka : la variable n'est lue par rien.
- `kafka-topics`, `NewTopic` ou toute création de topic dans services, platform, scripts, Makefile : **aucune**.
- `*.proto` et dépendances gRPC : **aucun**.
- `outbox` : une seule mention, dans `services/organization-service/README.md` (texte).
- `tenant` dans `services/*/src/main` : seulement un commentaire et une description OpenAPI (`id` utilisé
  comme `tenantId`). Aucune logique.

## 4. Incohérences relevées dans le dépôt (à ne pas reprendre telles quelles)

1. `README.md` affirme « Aucune fonctionnalité métier n'est implémentée… aucun endpoint métier ». C'est
   **faux** depuis la première tranche (3 endpoints). `AGENTS.md` et `CLAUDE.md` sont à jour.
2. `AGENTS.md` annonce « 101 tests ». Mesuré : 81 unitaires (organization) + 12 d'intégration non exécutés
   = 93 pour ce service ; 89 exécutés au total sur le dépôt.
3. Les conventions d'événements et ADR-0008 décrivent le Correlation ID comme « prévu ». Il est déjà
   implémenté pour le HTTP ; seule sa présence dans les événements reste à faire.
4. La valeur par défaut de l'image Kafka UI dans Compose (`v1.4.0`) diffère de `.env.example` et ADR-0017
   (`v1.5.0`).
5. Les dates des commits Git (2 avril 2026) ont été réécrites pour l'historique public ; elles ne
   décrivent pas la durée réelle du travail. La section Timeline de l'étude est donc un **TODO** à
   renseigner par l'auteur.
