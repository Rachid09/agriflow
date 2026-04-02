-- =============================================================================
-- V1 — Table organizations
--
-- Organization est la RACINE DU TENANT : organizations.id represente le
-- tenantId utilise dans l'ensemble du systeme AgriFlow.
--
-- C'est pourquoi cette table ne contient volontairement AUCUNE colonne
-- tenant_id : sa cle primaire joue deja ce role. Il ne s'agit pas d'un oubli.
-- Les tables filles de ce service (memberships, invitations,
-- organization_settings) porteront une colonne organization_id.
-- Les autres microservices referenceront cet identifiant comme tenant_id,
-- sans cle etrangere SQL entre bases (voir ADR-0001 et ADR-0007).
-- =============================================================================

CREATE TABLE organizations (
    -- UUID genere cote serveur, jamais fourni par le client.
    id                UUID         NOT NULL,

    -- Code metier unique, normalise en majuscules, immuable apres creation.
    code              VARCHAR(32)  NOT NULL,

    name              VARCHAR(200) NOT NULL,

    -- Etat operationnel de l'organisation. TRIAL n'y figure pas :
    -- il relevera du futur domaine Subscription, distinct de cet etat.
    status            VARCHAR(20)  NOT NULL,

    -- Horodatages generes cote serveur. TIMESTAMPTZ stocke un instant absolu,
    -- coherent avec hibernate.jdbc.time_zone=UTC.
    created_at        TIMESTAMPTZ  NOT NULL,
    updated_at        TIMESTAMPTZ  NOT NULL,

    CONSTRAINT pk_organizations PRIMARY KEY (id),

    -- Unicite globale du code. Cette contrainte est la garantie ultime en cas
    -- d'ecritures concurrentes : la verification applicative seule ne suffit
    -- pas, deux requetes simultanees pouvant la franchir ensemble.
    -- Elle cree egalement l'index utilise par GET /organizations/by-code/{code}.
    CONSTRAINT uk_organizations_code UNIQUE (code),

    -- Les contraintes ci-dessous dupliquent volontairement les regles du
    -- domaine : la base est la derniere ligne de defense contre une ecriture
    -- qui contournerait le code applicatif.
    CONSTRAINT ck_organizations_status
        CHECK (status IN ('ACTIVE', 'SUSPENDED')),

    CONSTRAINT ck_organizations_code_format
        CHECK (code ~ '^[A-Z0-9]+(-[A-Z0-9]+)*$'),

    CONSTRAINT ck_organizations_code_length
        CHECK (char_length(code) BETWEEN 2 AND 32),

    CONSTRAINT ck_organizations_name_not_blank
        CHECK (char_length(trim(name)) > 0),

    CONSTRAINT ck_organizations_dates_consistent
        CHECK (updated_at >= created_at)
);

COMMENT ON TABLE organizations IS
    'Organisations clientes (tenants). id represente le tenantId du systeme.';
COMMENT ON COLUMN organizations.id IS
    'Identifiant du tenant, reference par les autres microservices.';
COMMENT ON COLUMN organizations.code IS
    'Code metier unique, en majuscules, immuable apres creation.';
