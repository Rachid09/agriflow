1. **Title:** AgriFlow: a multi-tenant ERP/CRM for agricultural organizations, built as microservices from day one
2. **Chapô:** I skipped the monolith and started with four services, one database each, and one identity provider. The foundation is real and tested. The event layer is designed, and not built yet.
3. **TL;DR:** Problem: isolate many organizations' data and let domains evolve independently. Solution: monorepo of Spring Boot services, DB per service, Keycloak/JWT, Kafka chosen, 18 ADRs. Status: foundation + 1 slice (3 endpoints) built; no Kafka events, no gRPC, no Membership, no tenant filtering, no SPA login.
4. **Files to copy:** `docs/case-study/agriflow-case-study.md` (+ `FACTS.md` for reference). Images: none yet (`docs/case-study/img/` is empty; 2 TODO screenshots need Docker).
5. **Technologies proven by the repo:** Java 21, Spring Boot 4, Spring Cloud Gateway, Spring Security OAuth2 resource server, Spring Data JPA, PostgreSQL, Flyway, Keycloak, springdoc OpenAPI, Testcontainers, Docker Compose, Maven, Vue 3, TypeScript, Vite, Vitest, Pinia (declared dependency), Apache Kafka (broker config only).
6. **Do not add to the profile:** Kafka event streaming, gRPC, Outbox, multi-tenant data filtering: designed, not built.
7. **Honest status:** bootstrap + first vertical slice. 89 tests pass; 12 integration tests unrun (no Docker). Infra never launched during this write-up.
8. **To fill:** Timeline (Git dates were rewritten), screenshots, and the stale `README.md` ("no business feature") before linking it.
