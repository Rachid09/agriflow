-- =============================================================================
-- V1 — Schema Farm Management
--
-- Toutes les tables metier portent tenant_id = organizations.id, sans cle
-- etrangere vers organization_db (ADR-0001, ADR-0007).
-- =============================================================================

-- ---------------------------------------------------------------------------
-- Projections locales alimentees par les evenements d'organization-service
-- (ADR-0021, ADR-0022). Lecture seule cote API.
-- ---------------------------------------------------------------------------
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
CREATE TABLE plots (
    id                UUID           NOT NULL,
    tenant_id         UUID           NOT NULL,
    name              VARCHAR(120)   NOT NULL,
    area_hectares     NUMERIC(12,4)  NOT NULL,
    location          VARCHAR(200),
    created_at        TIMESTAMPTZ    NOT NULL,
    CONSTRAINT pk_plots PRIMARY KEY (id),
    -- RG-FARM-01
    CONSTRAINT ck_plots_area_positive CHECK (area_hectares > 0),
    CONSTRAINT uk_plots_tenant_name UNIQUE (tenant_id, name),
    -- Cible des cles etrangeres composites : garantit RG-FARM-03 en base.
    CONSTRAINT uk_plots_tenant_id UNIQUE (tenant_id, id)
);

CREATE TABLE crop_cycles (
    id                 UUID          NOT NULL,
    tenant_id          UUID          NOT NULL,
    plot_id            UUID          NOT NULL,
    crop               VARCHAR(80)   NOT NULL,
    start_date         DATE          NOT NULL,
    expected_end_date  DATE,
    end_date           DATE,
    status             VARCHAR(20)   NOT NULL,
    created_at         TIMESTAMPTZ   NOT NULL,
    CONSTRAINT pk_crop_cycles PRIMARY KEY (id),
    CONSTRAINT fk_crop_cycles_plot FOREIGN KEY (tenant_id, plot_id) REFERENCES plots (tenant_id, id),
    CONSTRAINT uk_crop_cycles_tenant_id UNIQUE (tenant_id, id),
    CONSTRAINT ck_crop_cycles_status CHECK (status IN ('ACTIVE', 'CLOSED')),
    CONSTRAINT ck_crop_cycles_expected CHECK (expected_end_date IS NULL OR expected_end_date >= start_date),
    CONSTRAINT ck_crop_cycles_end CHECK (end_date IS NULL OR end_date >= start_date),
    CONSTRAINT ck_crop_cycles_closed CHECK ((status = 'CLOSED') = (end_date IS NOT NULL))
);
CREATE INDEX ix_crop_cycles_plot ON crop_cycles (tenant_id, plot_id);

CREATE TABLE harvests (
    id                UUID           NOT NULL,
    tenant_id         UUID           NOT NULL,
    crop_cycle_id     UUID           NOT NULL,
    plot_id           UUID           NOT NULL,
    crop              VARCHAR(80)    NOT NULL,
    harvest_date      DATE           NOT NULL,
    quantity_kg       NUMERIC(14,3)  NOT NULL,
    reserved_kg       NUMERIC(14,3)  NOT NULL DEFAULT 0,
    -- Verrou optimiste, utilise par la reservation (RG-FARM-04).
    version           BIGINT         NOT NULL DEFAULT 0,
    created_at        TIMESTAMPTZ    NOT NULL,
    CONSTRAINT pk_harvests PRIMARY KEY (id),
    -- RG-FARM-03 : meme tenant que le cycle (et donc que la parcelle).
    CONSTRAINT fk_harvests_cycle FOREIGN KEY (tenant_id, crop_cycle_id) REFERENCES crop_cycles (tenant_id, id),
    CONSTRAINT fk_harvests_plot FOREIGN KEY (tenant_id, plot_id) REFERENCES plots (tenant_id, id),
    CONSTRAINT ck_harvests_quantity CHECK (quantity_kg > 0),
    -- RG-FARM-04 : jamais plus reserve que recolte.
    CONSTRAINT ck_harvests_reserved CHECK (reserved_kg >= 0 AND reserved_kg <= quantity_kg)
);
CREATE INDEX ix_harvests_tenant ON harvests (tenant_id, harvest_date DESC);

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
