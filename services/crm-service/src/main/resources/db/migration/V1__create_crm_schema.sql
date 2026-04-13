-- =============================================================================
-- V1 — Schema Customer Relationship Management
--
-- Toutes les tables metier portent tenant_id = organizations.id (RG-CRM-02),
-- sans cle etrangere vers organization_db (ADR-0001, ADR-0007).
-- =============================================================================

-- Projections locales (ADR-0021, ADR-0022).
CREATE TABLE tenants (
    tenant_id         UUID         NOT NULL,
    status            VARCHAR(20)  NOT NULL,
    -- Instant du dernier evenement applique : un evenement plus ancien est ignore.
    last_event_at     TIMESTAMPTZ  NOT NULL,
    CONSTRAINT pk_tenants PRIMARY KEY (tenant_id),
    CONSTRAINT ck_tenants_status CHECK (status IN ('ACTIVE', 'SUSPENDED'))
);

CREATE TABLE tenant_members (
    membership_id     UUID          NOT NULL,
    tenant_id         UUID          NOT NULL,
    user_id           VARCHAR(64)   NOT NULL,
    roles             VARCHAR(200)  NOT NULL,
    active            BOOLEAN       NOT NULL,
    last_event_at     TIMESTAMPTZ   NOT NULL,
    CONSTRAINT pk_tenant_members PRIMARY KEY (membership_id)
);
CREATE INDEX ix_tenant_members_lookup ON tenant_members (tenant_id, user_id) WHERE active;

-- Idempotent Consumer : un evenement deja traite est ignore (ADR-0022).
CREATE TABLE processed_events (
    event_id          UUID          NOT NULL,
    event_type        VARCHAR(100)  NOT NULL,
    processed_at      TIMESTAMPTZ   NOT NULL,
    CONSTRAINT pk_processed_events PRIMARY KEY (event_id)
);


-- ---------------------------------------------------------------------------
-- Domaine
-- ---------------------------------------------------------------------------
CREATE TABLE customers (
    id            UUID          NOT NULL,
    tenant_id     UUID          NOT NULL,
    name          VARCHAR(150)  NOT NULL,
    email         VARCHAR(254),
    phone         VARCHAR(30),
    city          VARCHAR(100),
    lead_id       UUID,
    created_at    TIMESTAMPTZ   NOT NULL,
    CONSTRAINT pk_customers PRIMARY KEY (id),
    CONSTRAINT uk_customers_tenant_id UNIQUE (tenant_id, id),
    -- Un prospect ne produit qu'un client (RG-CRM-01).
    CONSTRAINT uk_customers_lead UNIQUE (lead_id)
);
CREATE INDEX ix_customers_tenant ON customers (tenant_id, name);

CREATE TABLE leads (
    id            UUID          NOT NULL,
    tenant_id     UUID          NOT NULL,
    name          VARCHAR(150)  NOT NULL,
    company       VARCHAR(150),
    email         VARCHAR(254),
    phone         VARCHAR(30),
    source        VARCHAR(50),
    status        VARCHAR(20)   NOT NULL,
    customer_id   UUID,
    created_at    TIMESTAMPTZ   NOT NULL,
    updated_at    TIMESTAMPTZ   NOT NULL,
    CONSTRAINT pk_leads PRIMARY KEY (id),
    CONSTRAINT ck_leads_status CHECK (status IN ('NEW', 'QUALIFIED', 'CONVERTED', 'LOST')),
    -- RG-CRM-01 : un prospect converti pointe vers son client, et lui seul.
    CONSTRAINT ck_leads_converted CHECK ((status = 'CONVERTED') = (customer_id IS NOT NULL)),
    CONSTRAINT ck_leads_contact CHECK (email IS NOT NULL OR phone IS NOT NULL),
    CONSTRAINT fk_leads_customer FOREIGN KEY (tenant_id, customer_id) REFERENCES customers (tenant_id, id)
);
CREATE INDEX ix_leads_tenant ON leads (tenant_id, status, created_at DESC);

-- Transactional Outbox (ADR-0020).
CREATE TABLE outbox_events (
    id              UUID          NOT NULL,
    event_type      VARCHAR(100)  NOT NULL,
    topic           VARCHAR(200)  NOT NULL,
    message_key     VARCHAR(200)  NOT NULL,
    payload         TEXT          NOT NULL,
    created_at      TIMESTAMPTZ   NOT NULL,
    published_at    TIMESTAMPTZ,
    attempts        INTEGER       NOT NULL DEFAULT 0,
    last_error      VARCHAR(1000),
    CONSTRAINT pk_outbox_events PRIMARY KEY (id)
);
CREATE INDEX ix_outbox_events_pending ON outbox_events (created_at) WHERE published_at IS NULL;
