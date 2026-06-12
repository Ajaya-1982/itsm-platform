-- =============================================================================
-- V1 — Metadata Service System Tables
-- =============================================================================
-- These tables store the dynamic schema catalog.  Every user-defined table
-- has a row in sys_table; every column has a row in sys_column.
-- =============================================================================

-- ── sys_table: Dynamic table catalog ─────────────────────────────
CREATE TABLE IF NOT EXISTS sys_table (
    sys_id          VARCHAR(32)     PRIMARY KEY,
    tenant_id       VARCHAR(32)     NOT NULL,
    name            VARCHAR(255)    NOT NULL,
    label           VARCHAR(255),
    super_class     VARCHAR(255),
    is_abstract     BOOLEAN         NOT NULL DEFAULT FALSE,
    is_extendable   BOOLEAN         NOT NULL DEFAULT TRUE,
    display_field   VARCHAR(255),
    audit_table     VARCHAR(255),
    sys_created_on  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    sys_created_by  VARCHAR(128),
    sys_updated_on  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    sys_updated_by  VARCHAR(128),
    sys_version     BIGINT          NOT NULL DEFAULT 0,

    CONSTRAINT uq_sys_table_tenant_name UNIQUE (tenant_id, name)
);

CREATE INDEX idx_sys_table_tenant ON sys_table(tenant_id);
CREATE INDEX idx_sys_table_superclass ON sys_table(tenant_id, super_class);

-- ── sys_column: Dynamic column catalog ───────────────────────────
CREATE TABLE IF NOT EXISTS sys_column (
    sys_id          VARCHAR(32)     PRIMARY KEY,
    tenant_id       VARCHAR(32)     NOT NULL,
    table_id        VARCHAR(32)     NOT NULL REFERENCES sys_table(sys_id) ON DELETE CASCADE,
    name            VARCHAR(255)    NOT NULL,
    label           VARCHAR(255),
    col_type        VARCHAR(50)     NOT NULL,
    max_length      INTEGER,
    is_required     BOOLEAN         NOT NULL DEFAULT FALSE,
    is_unique       BOOLEAN         NOT NULL DEFAULT FALSE,
    default_value   TEXT,
    is_indexed      BOOLEAN         NOT NULL DEFAULT FALSE,
    choice_values   JSONB,
    reference_table VARCHAR(255),
    nested_type_def VARCHAR(255),
    col_order       INTEGER         NOT NULL DEFAULT 0,
    is_encrypted    BOOLEAN         NOT NULL DEFAULT FALSE,
    sys_created_on  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    sys_created_by  VARCHAR(128),
    sys_updated_on  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    sys_updated_by  VARCHAR(128),
    sys_version     BIGINT          NOT NULL DEFAULT 0,

    CONSTRAINT uq_sys_column_table_name UNIQUE (table_id, name)
);

CREATE INDEX idx_sys_column_tenant ON sys_column(tenant_id);
CREATE INDEX idx_sys_column_table ON sys_column(table_id);

-- ── sys_relationship: Table relationships ────────────────────────
CREATE TABLE IF NOT EXISTS sys_relationship (
    sys_id             VARCHAR(32)     PRIMARY KEY,
    tenant_id          VARCHAR(32)     NOT NULL,
    name               VARCHAR(255)    NOT NULL,
    parent_table       VARCHAR(255)    NOT NULL,
    child_table        VARCHAR(255)    NOT NULL,
    relationship_type  VARCHAR(50)     NOT NULL DEFAULT 'ONE_TO_MANY',
    sys_created_on     TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    sys_created_by     VARCHAR(128),
    sys_updated_on     TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    sys_updated_by     VARCHAR(128),
    sys_version        BIGINT          NOT NULL DEFAULT 0,

    CONSTRAINT uq_sys_relationship_name UNIQUE (tenant_id, name)
);

CREATE INDEX idx_sys_relationship_tenant ON sys_relationship(tenant_id);
CREATE INDEX idx_sys_relationship_parent ON sys_relationship(tenant_id, parent_table);
CREATE INDEX idx_sys_relationship_child ON sys_relationship(tenant_id, child_table);

-- ── sys_index: Custom index definitions ──────────────────────────
CREATE TABLE IF NOT EXISTS sys_index (
    sys_id          VARCHAR(32)     PRIMARY KEY,
    tenant_id       VARCHAR(32)     NOT NULL,
    table_name      VARCHAR(255)    NOT NULL,
    columns         JSONB           NOT NULL,
    index_type      VARCHAR(50)     NOT NULL DEFAULT 'BTREE',
    is_unique       BOOLEAN         NOT NULL DEFAULT FALSE,
    sys_created_on  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    sys_created_by  VARCHAR(128),
    sys_updated_on  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    sys_updated_by  VARCHAR(128),
    sys_version     BIGINT          NOT NULL DEFAULT 0
);

CREATE INDEX idx_sys_index_tenant ON sys_index(tenant_id);
CREATE INDEX idx_sys_index_table ON sys_index(tenant_id, table_name);

-- ── sys_translation: i18n translations ───────────────────────────
CREATE TABLE IF NOT EXISTS sys_translation (
    sys_id          VARCHAR(32)     PRIMARY KEY,
    translation_key VARCHAR(500)    NOT NULL,
    locale          VARCHAR(10)     NOT NULL,
    text            TEXT            NOT NULL,
    sys_created_on  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    sys_updated_on  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_sys_translation_key_locale UNIQUE (translation_key, locale)
);

CREATE INDEX idx_sys_translation_key ON sys_translation(translation_key);
CREATE INDEX idx_sys_translation_locale ON sys_translation(locale);

-- ── tenant table: Registered tenants ─────────────────────────────

CREATE TABLE IF NOT EXISTS tenant (
    sys_id          VARCHAR(32)     PRIMARY KEY,
    tenant_id       VARCHAR(32)     NOT NULL UNIQUE,
    display_name    VARCHAR(255)    NOT NULL,
    contact_email   VARCHAR(255),
    status          VARCHAR(20)     NOT NULL DEFAULT 'PROVISIONING',
    config          JSONB,
    created_at      TIMESTAMPTZ     DEFAULT NOW(),
    deprovisioned_at TIMESTAMPTZ,
    sys_created_on  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    sys_created_by  VARCHAR(128),
    sys_updated_on  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    sys_updated_by  VARCHAR(128),
    sys_version     BIGINT          NOT NULL DEFAULT 0
);

CREATE INDEX idx_tenant_status ON tenant(status);
