-- =============================================================================
-- V2 — Table outbox_events (Transactional Outbox, ADR-0020)
--
-- Les evenements sont ecrits ici dans la MEME transaction que l'ecriture
-- metier, puis publies sur Kafka par le relais. Ils ne sont jamais publies
-- directement par le cas d'utilisation.
-- =============================================================================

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

    CONSTRAINT pk_outbox_events PRIMARY KEY (id),
    CONSTRAINT ck_outbox_events_attempts CHECK (attempts >= 0)
);

-- Index partiel : le relais ne lit que les evenements non publies, dans l'ordre.
CREATE INDEX ix_outbox_events_pending
    ON outbox_events (created_at)
    WHERE published_at IS NULL;
