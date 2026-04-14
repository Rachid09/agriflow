# Before publishing the COMPLETE draft

Each line is a claim in the draft. Verify it in the code, then tick it.

- [ ] `sales-service` and `notification-service` exist, build, and have their own database where relevant
- [ ] Membership implemented; every business table has `tenant_id`; every query filtered by tenant; a test proves tenant A cannot read tenant B
- [ ] Spring Kafka added; producers and consumers exist for **all 12** catalog events (otherwise change their "Built" to "Designed")
- [ ] AsyncAPI contracts exist in `contracts/asyncapi/` and topics are created from them
- [x] Transactional Outbox implemented (organization-service) — unit-tested; `OutboxKafkaIT` still to run with Docker
- [ ] Outbox present in every producing service (farm, crm, sales)
- [ ] Audit of business operations implemented
- [ ] ADR count is really 20 (or update the article)
- [ ] Idempotent consumer implemented and tested with a duplicate event
- [ ] Retry with backoff and a Dead Letter Queue implemented and tested with a poison message
- [ ] Event versioning field present and used
- [ ] Correlation ID present in event headers and logs of the consumer
- [ ] gRPC `.proto` exists; sales → farm reservation works; timeout behavior tested
- [ ] web-admin login works (Authorization Code + PKCE) against a real Keycloak
- [ ] `make verifier-isolation` run and green
- [ ] `make tests` and `make tests-integration` green; fill the real test count in `{{N}}`
- [ ] Screenshots taken (web-admin, Kafka UI) and TODO blocks replaced
- [ ] Timeline filled in with the real duration
- [ ] `README.md`, `AGENTS.md` updated so the repo itself no longer says these are not implemented
- [ ] Any claim above that is not true on the day of publishing is changed back to "Designed"
- [ ] Remove the draft banner comment
