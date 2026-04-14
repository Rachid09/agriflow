Architecture case study

# AgriFlow: a multi-tenant ERP/CRM for agricultural organizations, built as microservices from day one

I skipped the monolith and started with four services, one database each, and one identity provider. The foundation is real and tested. The event layer is designed, and not built yet.

| | |
|---|---|
| **Role** | Solo: architecture, backend, frontend, infrastructure, documentation |
| **Timeline** | TODO: author to fill in (Git dates were rewritten, they do not reflect real duration) |
| **Product** | Multi-tenant ERP/CRM SaaS for agricultural organizations (farms, cooperatives, traders), Morocco first |
| **Code** | [github.com/Rachid09/agriflow](https://github.com/Rachid09/agriflow) |
| **Stack** | Java 21 · Spring Boot 4 · Spring Cloud Gateway · PostgreSQL · Flyway · Keycloak (OIDC/JWT) · Kafka (KRaft) · Vue 3 · TypeScript · Docker Compose · Maven · Testcontainers |

## TL;DR

- **Problem:** an agricultural ERP has to isolate many organizations' data and let farm, CRM and sales evolve independently. A monolith blurs both.
- **Solution:** a monorepo of independent Spring Boot services behind one gateway. One database per service, Keycloak for identity, Kafka chosen for events. 18 ADRs record why.
- **Status:** built today = gateway, Keycloak-secured services, one vertical slice (create and read an organization, 3 endpoints), 4 isolated databases, a Kafka broker. **Not built:** any Kafka event, gRPC, Membership, tenant filtering, login in the web app. 89 tests pass.

## 01 Context & goal

Agricultural organizations run on spreadsheets and phone calls. Plots, harvests, customers and orders live in different places. The data never meets.

An ERP fixes that. A SaaS ERP adds a harder problem: many organizations on one platform, none allowed to see another.

- **Before:** spreadsheets → phone calls → no shared view of harvest and orders
- **After:** one platform → one tenant per organization → services that own their data

**The goal**

- **Independence.** Each capability is its own service, buildable and deployable alone. No ERP core.
- **Isolation.** A service cannot read another service's database. Enforced by credentials, not by convention.
- **Delegated identity.** Keycloak owns authentication. No service reinvents it.
- **Honest decisions.** Every structural choice gets an ADR, including the ones I have not built yet.

## 02 The product

AgriFlow targets four bounded contexts: Organization Management, Farm Management, CRM and Sales. Today one of them has a working slice. An administrator can create an organization and read it back by id or by code. That is the whole business surface: three endpoints.

The web app is an admin shell. Its only page checks the health of each component. It has no login yet.

> TODO (screenshot): web-admin "Service status" page. Needs `make infra-demarrer` and `make sante`, which were not run when this was written (no Docker available).
> *Caption: the admin shell checks every component directly.*

> TODO (screenshot): Kafka UI showing the empty broker. Same prerequisite.
> *Caption: the broker is up. No topic exists yet, by design.*

## 03 Architecture

```
Request path
  web-admin ──REST+JWT─▶ api-gateway ──▶ organization-service ──▶ organization_db
   (Vue 3)             JWT check        farm-service        ──▶ farm_db
                       X-Correlation-Id crm-service         ──▶ crm_db
                            ▲
                       Keycloak (JWKS, signature checked locally)

Event path (designed, not built)
  producer service ──▶ Kafka topic ──▶ consumer services
  (no producer, no consumer, no topic exists in the code today)
```

### Why this architecture

- **Microservices in a monorepo.** Independent builds, one repository to reason about. A solo project does not need ten repos. → ADR-0005
- **One database per service.** Four PostgreSQL databases, four users, `REVOKE ALL FROM PUBLIC`. A script tries 10 connections: 3 must succeed, 7 must fail. → ADR-0007, ADR-0001
- **Keycloak + JWT.** Authentication is a solved problem. Each service validates the token signature locally against the JWKS. No call to Keycloak per request. → ADR-0004
- **Kafka over RabbitMQ.** Kafka keeps a replayable history. I want to rebuild projections and audit events. RabbitMQ is a task queue. → ADR-0003
- **gRPC for one case only.** Confirming a sale must know *now* whether the harvest quantity is reserved. Everything else stays REST or async. The case needs `sales-service`, which does not exist yet. → ADR-0002, ADR-0006
- **KRaft, no ZooKeeper.** One container, no deprecated component. Image `apache/kafka` 4.3.1. → ADR-0017
- **Topic auto-creation disabled.** A typo in a topic name should fail loudly, not create a silent ghost topic. → ADR-0017

## 04 How events work

This is the part that is designed. It is not the part that runs.

**State today: the broker and the contracts of the design are in place. Events are designed but not implemented.** The code has no Kafka client, no producer, no consumer and no topic. Compose starts a broker and Kafka UI, and that is all.

**Naming.** Past tense, English, one business fact: `OrganizationCreated`, `HarvestRecorded`. An event is a fact, not a command.

**Minimal structure** (ADR-0008, `Accepted`):

- unique event id
- event type + schema version
- `tenant_id` (except cross-tenant facts such as an organization's own creation)
- timestamp
- Correlation ID
- minimal business payload, as a published language, not the producer's internal model

**Catalog** (12 events in the MVP design)

| Event | Producer | Consumers | Status |
|---|---|---|---|
| `OrganizationCreated` | organization-service | farm, crm, sales, notification | Designed |
| `MembershipCreated` | organization-service | notification, local projections | Designed |
| `OrganizationSuspended` | organization-service | farm, crm, sales | Designed |
| `PlotCreated`, `CropCycleStarted` | farm-service | none (internal / reporting) | Designed |
| `HarvestRecorded` | farm-service | sales | Designed |
| `HarvestReserved` | farm-service | sales, notification | Designed |
| `LeadConverted` | crm-service | notification | Designed |
| `CustomerCreated` | crm-service | sales | Designed |
| `SaleOrderSubmitted`, `SaleOrderConfirmed`, `SaleOrderRejected` | sales-service | notification (and farm for confirmed) | Designed |

Zero events are Built. `sales-service` and `notification-service` do not exist.

**Reliability path**

| Mechanism | Status |
|---|---|
| Transactional Outbox | Designed, `Proposed`, not scheduled |
| Idempotent Consumer | Designed, `Proposed`, not scheduled |
| Retry with backoff, Dead Letter Queue | Designed, `Proposed`, not scheduled |
| Event versioning | Designed, `Proposed`, not scheduled |
| Correlation ID, HTTP | **Built**: generated or validated at the gateway, kept in the logs of every service |
| Correlation ID, events | Designed |

I accepted the risk in writing: without Outbox and idempotent consumers, events can be lost or duplicated. That is acceptable before the first event exists. It stops being acceptable before real traffic. → ADR-0008, ADR-0006

## 05 Security & isolation

- **Keycloak / OIDC: Built.** Importable realm, a public SPA client with PKCE (S256), a confidential API client, two realm roles. Gateway and services validate JWT signatures locally. Tests cover 401, 403 and 200.
- **Defense in depth: Built.** The service checks the token itself. If the gateway is bypassed, the service still refuses. Organization endpoints require the `agriflow-platform-admin` role.
- **Login in the web app: not built.** The SPA has no OIDC flow.
- **Database isolation: Built, not re-run for this write-up.** `make verifier-isolation` tests that each service reaches its own database and no other. It needs Docker.
- **Multi-tenancy: Designed.** The identifier is in place: `organizations.id` *is* the tenant id. But no table carries a `tenant_id`, and no query is filtered by tenant. ADR-0001 specifies both. The first table that needs them is not written yet.
- **Tenant id is never trusted alone: Designed.** ADR-0004 says a tenant id in a request proves nothing without a Membership check. Membership is not implemented.
- **Correlation ID: Built** for HTTP. Designed for events.

## 06 My role & actions

**What I owned**

- **Architecture and decisions.** Bounded contexts, context map, 18 ADRs.
- **Backend.** Gateway, three services, the organization domain, persistence, security.
- **Platform.** Compose stack, PostgreSQL bootstrap, Keycloak realm, Kafka broker.
- **Quality and docs.** Formatting, linting, test strategy, conventions, French documentation.

**Key decisions**

- **Real PostgreSQL in tests, not H2.** H2 hides differences in constraints and regex checks. Persistence tests use Testcontainers. → test strategy, see the profile comment in `application.yml`
- **Constraints duplicated in the database.** The domain validates. The schema validates again. The database is the last line of defense. → ADR-0007
- **No tenant column on `organizations`.** Its primary key already is the tenant. Not an omission. → ADR-0001
- **Auth in every service, not only the gateway.** → ADR-0004
- **Topics created from contracts, never automatically.** → ADR-0017
- **Reliability patterns deferred on purpose.** Build the first flow, observe it, then harden it. → ADR-0008
- **Documentation in French.** Chosen for the target market and for consistency. → ADR-0009

## 07 Status & what's next

| Built | Designed | Next |
|---|---|---|
| 4 Spring Boot services, 1 Vue app, monorepo | 12-event catalog and conventions | First event: `OrganizationCreated` |
| Create and read organization (3 endpoints, 1 migration) | Transactional Outbox, idempotent consumer, retry, DLQ, versioning | AsyncAPI contract, then explicit topic creation |
| Keycloak realm, local JWT validation, role-based access | Tenant column and per-tenant filtering | Membership and invitations |
| 4 isolated databases + isolation check script | gRPC harvest reservation | Login in web-admin |
| Kafka broker (KRaft), Kafka UI | Membership-based authorization | Farm and CRM business slices |
| Correlation ID over HTTP, JSON logs | `sales-service`, `notification-service` | Active CI (a template exists) |
| 89 tests passing (12 integration tests need Docker) | Full observability stack (deferred, ADR-0016) | |

No users, no production traffic, no performance numbers. This is a foundation with decisions attached.

---

Case study · AgriFlow ERP · Architecture · [source on GitHub](https://github.com/Rachid09/agriflow)
