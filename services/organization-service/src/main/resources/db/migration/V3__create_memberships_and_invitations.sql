-- =============================================================================
-- V3 — Adhesions et invitations (RG-ORG-01, RG-ORG-03, RG-ORG-04, ADR-0021)
--
-- Tables filles d'Organization : elles portent organization_id (ADR-0001).
-- user_id est le `sub` Keycloak : aucune copie du modele utilisateur.
-- Les roles metier sont une liste fermee stockee en CSV (ex. "ORG_ADMIN,MEMBER").
-- =============================================================================

CREATE TABLE memberships (
    id               UUID          NOT NULL,
    organization_id  UUID          NOT NULL,
    user_id          VARCHAR(64)   NOT NULL,
    email            VARCHAR(254)  NOT NULL,
    roles            VARCHAR(200)  NOT NULL,
    status           VARCHAR(20)   NOT NULL,
    created_at       TIMESTAMPTZ   NOT NULL,
    updated_at       TIMESTAMPTZ   NOT NULL,

    CONSTRAINT pk_memberships PRIMARY KEY (id),
    CONSTRAINT fk_memberships_organization FOREIGN KEY (organization_id) REFERENCES organizations (id),
    CONSTRAINT ck_memberships_status CHECK (status IN ('ACTIVE', 'REVOKED')),
    CONSTRAINT ck_memberships_roles CHECK (roles ~ '^(ORG_ADMIN|FARM_MANAGER|SALES_MANAGER|MEMBER)(,(ORG_ADMIN|FARM_MANAGER|SALES_MANAGER|MEMBER))*$')
);

-- RG-ORG-01 : au plus UNE adhesion active par utilisateur et par organisation.
CREATE UNIQUE INDEX uk_memberships_active_user
    ON memberships (organization_id, user_id)
    WHERE status = 'ACTIVE';

CREATE INDEX ix_memberships_user ON memberships (user_id);

CREATE TABLE invitations (
    id               UUID          NOT NULL,
    organization_id  UUID          NOT NULL,
    email            VARCHAR(254)  NOT NULL,
    roles            VARCHAR(200)  NOT NULL,
    -- Empreinte SHA-256 du jeton : le jeton brut n'est jamais stocke.
    token_hash       CHAR(64)      NOT NULL,
    status           VARCHAR(20)   NOT NULL,
    invited_by       VARCHAR(64)   NOT NULL,
    created_at       TIMESTAMPTZ   NOT NULL,
    expires_at       TIMESTAMPTZ   NOT NULL,
    accepted_at      TIMESTAMPTZ,

    CONSTRAINT pk_invitations PRIMARY KEY (id),
    CONSTRAINT fk_invitations_organization FOREIGN KEY (organization_id) REFERENCES organizations (id),
    CONSTRAINT uk_invitations_token_hash UNIQUE (token_hash),
    CONSTRAINT ck_invitations_status CHECK (status IN ('PENDING', 'ACCEPTED', 'REVOKED')),
    CONSTRAINT ck_invitations_expiry CHECK (expires_at > created_at),
    -- RG-ORG-03 : une invitation acceptee porte sa date d'acceptation, et elle seule.
    CONSTRAINT ck_invitations_accepted CHECK ((status = 'ACCEPTED') = (accepted_at IS NOT NULL))
);

CREATE INDEX ix_invitations_organization ON invitations (organization_id);
