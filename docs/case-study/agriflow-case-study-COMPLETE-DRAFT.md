<!--
DRAFT. Describes the MVP end state. Only Organization (create/read) and the
Outbox → Kafka publication of OrganizationCreated are built today.
Do NOT publish until every line of PUBLISH-CHECKLIST.md is verified true.
Replace every {{placeholder}} with a measured value. Delete this comment last.
-->

Architecture case study

# AgriFlow: a multi-tenant agricultural ERP/CRM, from a new organization to a confirmed sale, across event-driven microservices

I built the full MVP journey: organization → member → plot → harvest → customer → order → reservation → confirmation. Each step lives in its own service, and the services talk through contracts, not shared tables.

| | |
|---|---|
| **Role** | Solo: architecture, backend, frontend, infrastructure, documentation |
| **Timeline** | {{TIMELINE}} |
| **Product** | Multi-tenant ERP/CRM SaaS for agricultural organizations (farms, cooperatives, traders), Morocco first |
| **Code** | [github.com/Rachid09/agriflow](https://github.com/Rachid09/agriflow) |
| **Stack** | Java 21 · Spring Boot 4 · Spring Cloud Gateway · PostgreSQL · Flyway · Keycloak (OIDC/JWT) · Kafka (KRaft) · gRPC · Vue 3 · TypeScript · Docker Compose · Testcontainers |

## TL;DR

- **Problem:** an agricultural ERP must keep many organizations' data apart and let farm, CRM and sales evolve independently. A monolith blurs both.
- **Solution:** six independent services behind one gateway. One database per service, Keycloak for identity, Kafka for state changes, and gRPC for the single call that cannot wait. 20 ADRs record each decision.
- **Status:** MVP complete: tenants and memberships, farms, CRM, sales with harvest reservation, events and audit. Billing, inventory and procurement are out of scope by design. {{N}} tests pass.

## 01 Context & goal

Agricultural organizations run on spreadsheets and phone calls. Plots, harvests, customers and orders live in different places. A trader promises a tonnage nobody has checked.

A SaaS ERP adds a harder constraint: many organizations on one platform, none allowed to see another.

- **Before:** spreadsheet → phone call → "we think we have 20 tonnes" → order → surprise
- **After:** harvest recorded → quantity reserved → order confirmed or rejected, immediately

**The goal**

- **Independence.** Each capability is its own service, buildable and deployable alone. No ERP core.
- **Isolation.** A service cannot read another service's database. Enforced by credentials, not convention.
- **Delegated identity.** Keycloak owns authentication. No service reinvents it.
- **A tight scope.** One end-to-end journey, finished. Billing, inventory and procurement wait.

## 02 The product

The MVP covers one journey, end to end:

create organization → invite a user → membership → create plot → start crop cycle → record harvest → lead → customer → sale order → reserve quantity → confirm → events → audit

- **Organization:** tenants, members across several organizations, invitations, activation and suspension.
- **Farm:** plots, crop cycles, harvests, available quantity.
- **CRM:** leads, conversion, customer records.
- **Sales:** orders tied to a customer and a harvest, with reservation and confirmation.
- **Notification:** reacts to events. It is the first pure consumer.
- **Audit:** important business operations are recorded.

A confirmed order is the end of the MVP. No invoice yet, on purpose.

> TODO (screenshot): web-admin dashboard after login.
> *Caption: one tenant, one view of plots, harvests and orders.*

> TODO (screenshot): Kafka UI with the topics and a consumed event.
> *Caption: every topic exists because a contract declared it.*

## 03 Architecture

```
Request path
  web-admin ──REST+JWT─▶ api-gateway ──▶ organization-service ──▶ organization_db
   (Vue 3)               JWT check        farm-service         ──▶ farm_db
                         X-Correlation-Id crm-service          ──▶ crm_db
                              ▲           sales-service        ──▶ sales_db
                         Keycloak (JWKS, local signature check)

The one synchronous exception
  sales-service ──gRPC: reserve harvest──▶ farm-service ──▶ confirmed | rejected

Event path
  use case ─▶ outbox_events (same transaction) ─▶ relay ─▶ Kafka topic ─▶ consumers
                                                                         └─ retry ─▶ .dlt
```

### Why this architecture

- **Microservices in a monorepo.** Independent builds, one repository to reason about. → ADR-0005
- **One database per service.** Separate databases, separate users, `REVOKE ALL FROM PUBLIC`. `make verifier-isolation` proves every cross-service connection is refused. → ADR-0007, ADR-0001
- **Keycloak + JWT.** Authentication is a solved problem. Each service checks signatures locally against the JWKS, with no call to Keycloak per request. → ADR-0004
- **Kafka over RabbitMQ.** A replayable history lets me rebuild projections and audit what happened. RabbitMQ is a task queue. → ADR-0003
- **gRPC for one case only.** A sale cannot be confirmed on "probably available". The reservation answers now, with a typed contract and a timeout. Everything else stays REST or async. → ADR-0002, ADR-0006
- **KRaft, no ZooKeeper.** One container, no deprecated component. → ADR-0017
- **Topic auto-creation disabled.** A typo in a topic name fails loudly instead of creating a ghost topic. → ADR-0017

## 04 How events work

**Naming.** Past tense, one business fact: `OrganizationCreated`, `HarvestRecorded`. An event is a fact, not a command.

**Topics.** One topic per event type: `agriflow.<context>.<event>`. For example `agriflow.organization.organization-created`. The producing service declares its topics. Nothing appears by accident. → ADR-0019

**Envelope.** JSON, the same for every event:

| Field | Why |
|---|---|
| `eventId` | consumers deduplicate on it |
| `eventType`, `schemaVersion` | route and evolve without breaking consumers |
| `tenantId` | every fact belongs to one organization |
| `occurredAt` | UTC instant |
| `correlationId` | the id of the HTTP request that caused it |
| `payload` | the minimum consumers need, never the internal model |

The message key is the aggregate id. All events of one organization land on one partition, in order.

**Catalog**

| Event | Producer | Consumers |
|---|---|---|
| `OrganizationCreated` | organization | farm, crm, sales, notification |
| `MembershipCreated` | organization | notification, local projections |
| `OrganizationSuspended` | organization | farm, crm, sales |
| `PlotCreated`, `CropCycleStarted` | farm | internal / reporting |
| `HarvestRecorded` | farm | sales |
| `HarvestReserved` | farm | sales, notification |
| `LeadConverted` | crm | notification |
| `CustomerCreated` | crm | sales |
| `SaleOrderSubmitted`, `SaleOrderConfirmed`, `SaleOrderRejected` | sales | notification (and farm for confirmed) |

**Reliability**

- **Transactional Outbox.** The use case never talks to Kafka. It writes the event into `outbox_events` in the same transaction as the business row. Roll back the order and the event disappears with it. → ADR-0020
- **Ordered relay.** A scheduled relay reads pending events oldest first, sends them with `acks=all` and an idempotent producer, then marks them published. One failure stops the batch. A later event never overtakes an earlier one.
- **Several instances, no double send.** The relay locks rows with `FOR UPDATE SKIP LOCKED`.
- **At least once, then idempotent.** A crash between send and commit re-sends the event. Consumers deduplicate on `eventId`. Duplicates cost nothing.
- **Retry, then dead letter.** Transient failures retry with backoff. Persistent ones go to a `.dlt` topic for investigation instead of blocking the partition.
- **Versioned schemas.** `schemaVersion` changes only on a breaking change. Contracts live in `contracts/asyncapi/`.
- **Housekeeping.** Published outbox rows are purged after 7 days.

An event that can be lost or doubled is a bug waiting for traffic.

## 05 Security & isolation

- **Keycloak / OIDC.** The SPA signs in with Authorization Code + PKCE (S256). The API client is confidential. Roles are realm roles.
- **Defense in depth.** The gateway checks the token, and so does every service. Bypass the gateway and the service still refuses.
- **Tenant isolation.** `organizations.id` *is* the tenant id. Every business table carries a `tenant_id`, and every query is filtered by the current tenant.
- **A tenant id proves nothing.** Access requires a Membership. A user cannot reach an organization they don't belong to by editing a parameter. → ADR-0004
- **Database isolation.** Each service has one database user that can reach exactly one database. `make verifier-isolation` checks it.
- **Correlation ID.** Created or validated at the gateway, logged by every service, carried into every event.
- **Audit.** Important business operations are recorded with who, what, when and which tenant.

## 06 My role & actions

**What I owned**

- **Architecture and decisions.** Bounded contexts, context map, 20 ADRs.
- **Backend.** Gateway, five business services, domains, persistence, security, events, gRPC.
- **Platform.** Compose stack, PostgreSQL bootstrap, Keycloak realm, Kafka broker.
- **Frontend and quality.** Vue admin app, formatting, linting, test strategy, conventions.

**Key decisions**

- **Outbox before the first event, not after the first incident.** → ADR-0020
- **JSON envelope, no Schema Registry.** A dozen events don't justify one. `schemaVersion` does the job. → ADR-0019
- **Real PostgreSQL in tests, not H2.** H2 hides differences in constraints and regex checks. → test strategy
- **Constraints duplicated in the database.** The domain validates. The schema validates again. → ADR-0007
- **No tenant column on `organizations`.** Its primary key already is the tenant. → ADR-0001
- **Auth in every service, not only the gateway.** → ADR-0004
- **One synchronous call, justified in writing.** → ADR-0002
- **Billing out of the MVP.** A confirmed order is the finish line. → MVP scope

## 07 Status & what's next

| Built (MVP) | Next |
|---|---|
| 5 business services + gateway, Vue admin app | Billing and accounting |
| Tenants, memberships, invitations, suspension | Multi-warehouse inventory, lot traceability |
| Plots, crop cycles, harvests | Procurement |
| Leads, customers, sale orders | Multi-channel notifications |
| gRPC harvest reservation | Search and reporting |
| Outbox → Kafka, idempotent consumers, retry, DLQ | Full observability stack (ADR-0016) |
| Keycloak, Membership-based access, isolated databases | |
| Audit of business operations | |
| {{N}} tests passing | |

No users, no production traffic, no performance numbers. This is a complete MVP with its decisions written down.

---

Case study · AgriFlow ERP · Architecture · [source on GitHub](https://github.com/Rachid09/agriflow)
