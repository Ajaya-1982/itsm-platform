-- ============================================================================
-- Flyway Migration V1: System Tables
-- Core metadata tables for the ITSM platform's dynamic schema engine.
-- These tables support table/column discovery, relationships, indexing,
-- translations, audit trails, outbox pattern, and scheduled job execution.
-- ============================================================================

-- --------------------------------------------------------------------------
-- 1. sys_table — Registry of all logical tables in the platform
-- --------------------------------------------------------------------------
CREATE TABLE sys_table (
    sys_id              VARCHAR(32)     PRIMARY KEY,
    name                VARCHAR(255)    NOT NULL,
    label               VARCHAR(255),
    super_class         VARCHAR(255),           -- parent table for inheritance (Task -> Incident)
    is_abstract         BOOLEAN         DEFAULT FALSE,
    is_extendable       BOOLEAN         DEFAULT TRUE,
    display_field       VARCHAR(255),           -- field used for display/autocomplete
    created_at          TIMESTAMPTZ     DEFAULT NOW(),
    updated_at          TIMESTAMPTZ     DEFAULT NOW(),

    CONSTRAINT uq_sys_table_name UNIQUE (name)
);

CREATE INDEX idx_sys_table_super_class ON sys_table (super_class);
CREATE INDEX idx_sys_table_is_extendable ON sys_table (is_extendable);

-- --------------------------------------------------------------------------
-- 2. sys_column — Column definitions for each registered table
-- --------------------------------------------------------------------------
CREATE TABLE sys_column (
    sys_id              VARCHAR(32)     PRIMARY KEY,
    table_id            VARCHAR(32)     NOT NULL,
    name                VARCHAR(255)    NOT NULL,
    label               VARCHAR(255),
    col_type            VARCHAR(50)     NOT NULL,       -- string, integer, decimal, boolean, datetime,
                                                        -- date, reference, json, list<string>, geoLocation, etc.
    max_length          INTEGER,                        -- for string types
    is_required         BOOLEAN         DEFAULT FALSE,
    is_unique           BOOLEAN         DEFAULT FALSE,
    default_value       TEXT,                           -- serialized default
    is_indexed          BOOLEAN         DEFAULT FALSE,
    choice_values       JSONB,                          -- e.g. ["P1","P2","P3","P4"] for priority
    reference_table     VARCHAR(255),                   -- target table for 'reference' col_type
    nested_type_def     VARCHAR(255),                   -- e.g. "WorkNote" for list<WorkNote>
    col_order           INTEGER         DEFAULT 0,
    is_encrypted        BOOLEAN         DEFAULT FALSE,
    created_at          TIMESTAMPTZ     DEFAULT NOW(),

    CONSTRAINT fk_sys_column_table
        FOREIGN KEY (table_id) REFERENCES sys_table (sys_id)
        ON DELETE CASCADE,

    CONSTRAINT uq_sys_column_table_name UNIQUE (table_id, name)
);

CREATE INDEX idx_sys_column_table_id     ON sys_column (table_id);
CREATE INDEX idx_sys_column_col_type     ON sys_column (col_type);
CREATE INDEX idx_sys_column_is_indexed   ON sys_column (is_indexed) WHERE is_indexed = TRUE;
CREATE INDEX idx_sys_column_reference    ON sys_column (reference_table) WHERE reference_table IS NOT NULL;
CREATE INDEX idx_sys_column_col_order    ON sys_column (table_id, col_order);

-- --------------------------------------------------------------------------
-- 3. sys_relationship — Parent/child relationships between tables
-- --------------------------------------------------------------------------
CREATE TABLE sys_relationship (
    sys_id              VARCHAR(32)     PRIMARY KEY,
    name                VARCHAR(255)    NOT NULL,
    parent_table        VARCHAR(255)    NOT NULL,
    child_table         VARCHAR(255)    NOT NULL,
    relationship_type   VARCHAR(50)     NOT NULL,       -- one_to_many, many_to_many, extends, references
    created_at          TIMESTAMPTZ     DEFAULT NOW(),

    CONSTRAINT uq_sys_relationship UNIQUE (name),

    CONSTRAINT fk_sys_rel_parent
        FOREIGN KEY (parent_table) REFERENCES sys_table (name)
        ON DELETE CASCADE,

    CONSTRAINT fk_sys_rel_child
        FOREIGN KEY (child_table) REFERENCES sys_table (name)
        ON DELETE CASCADE
);

CREATE INDEX idx_sys_relationship_parent ON sys_relationship (parent_table);
CREATE INDEX idx_sys_relationship_child  ON sys_relationship (child_table);
CREATE INDEX idx_sys_relationship_type   ON sys_relationship (relationship_type);

-- --------------------------------------------------------------------------
-- 4. sys_index — Custom index definitions (beyond primary keys)
-- --------------------------------------------------------------------------
CREATE TABLE sys_index (
    sys_id              VARCHAR(32)     PRIMARY KEY,
    table_name          VARCHAR(255)    NOT NULL,
    columns             JSONB           NOT NULL,       -- array of column names comprising the index
    index_type          VARCHAR(50),                    -- btree, hash, gin, gist, brin
    is_unique           BOOLEAN         DEFAULT FALSE,
    created_at          TIMESTAMPTZ     DEFAULT NOW(),

    CONSTRAINT fk_sys_index_table
        FOREIGN KEY (table_name) REFERENCES sys_table (name)
        ON DELETE CASCADE
);

CREATE INDEX idx_sys_index_table_name ON sys_index (table_name);
CREATE INDEX idx_sys_index_unique     ON sys_index (is_unique) WHERE is_unique = TRUE;

-- --------------------------------------------------------------------------
-- 5. sys_translation — Internationalization / i18n strings
-- --------------------------------------------------------------------------
CREATE TABLE sys_translation (
    sys_id              VARCHAR(32)     PRIMARY KEY,
    translation_key     VARCHAR(500)    NOT NULL,
    locale              VARCHAR(10)     NOT NULL,       -- en, en-US, fr, de, ja, etc.
    text                TEXT            NOT NULL,
    created_at          TIMESTAMPTZ     DEFAULT NOW(),
    updated_at          TIMESTAMPTZ     DEFAULT NOW(),

    CONSTRAINT uq_sys_translation_key_locale UNIQUE (translation_key, locale)
);

CREATE INDEX idx_sys_translation_key    ON sys_translation (translation_key);
CREATE INDEX idx_sys_translation_locale ON sys_translation (locale);
CREATE INDEX idx_sys_translation_search ON sys_translation USING gin (to_tsvector('english', text));

-- --------------------------------------------------------------------------
-- 6. sys_audit — Immutable audit log of all data changes
-- --------------------------------------------------------------------------
CREATE TABLE sys_audit (
    sys_id              VARCHAR(32)     PRIMARY KEY,
    table_name          VARCHAR(255)    NOT NULL,
    record_id           VARCHAR(32)     NOT NULL,
    operation           VARCHAR(20)     NOT NULL,       -- INSERT, UPDATE, DELETE
    field_changes       JSONB,                          -- { "field": {"old": "...", "new": "..."}, ... }
    changed_by          VARCHAR(255),                   -- username or system identifier
    changed_on          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    session_id          VARCHAR(64),
    ip_address          VARCHAR(45),                    -- supports IPv6
    metadata            JSONB,                          -- extra context (user agent, tenant, etc.)

    CONSTRAINT ck_sys_audit_operation CHECK (operation IN ('INSERT', 'UPDATE', 'DELETE'))
);

CREATE INDEX idx_sys_audit_table        ON sys_audit (table_name);
CREATE INDEX idx_sys_audit_record       ON sys_audit (table_name, record_id);
CREATE INDEX idx_sys_audit_changed_on   ON sys_audit (changed_on DESC);
CREATE INDEX idx_sys_audit_changed_by   ON sys_audit (changed_by);
CREATE INDEX idx_sys_audit_operation    ON sys_audit (operation);
CREATE INDEX idx_sys_audit_session      ON sys_audit (session_id);
CREATE INDEX idx_sys_audit_changes      ON sys_audit USING gin (field_changes);

-- --------------------------------------------------------------------------
-- 7. sys_outbox — Transactional outbox for reliable event publishing
-- --------------------------------------------------------------------------
CREATE TABLE sys_outbox (
    sys_id              VARCHAR(32)     PRIMARY KEY,
    aggregate_id        VARCHAR(64)     NOT NULL,       -- ID of the aggregate that produced this event
    event_type          VARCHAR(255)    NOT NULL,       -- e.g. "IncidentCreated", "ChangeApproved"
    payload             JSONB           NOT NULL,       -- full event payload
    created_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    published_at        TIMESTAMPTZ,
    status              VARCHAR(20)     NOT NULL DEFAULT 'PENDING',

    CONSTRAINT ck_sys_outbox_status CHECK (status IN ('PENDING', 'PUBLISHED', 'FAILED', 'SKIPPED'))
);

CREATE INDEX idx_sys_outbox_status      ON sys_outbox (status, created_at) WHERE status = 'PENDING';
CREATE INDEX idx_sys_outbox_aggregate   ON sys_outbox (aggregate_id, event_type);
CREATE INDEX idx_sys_outbox_event_type  ON sys_outbox (event_type);
CREATE INDEX idx_sys_outbox_created     ON sys_outbox (created_at);

-- --------------------------------------------------------------------------
-- 8. sys_scheduled_job — Scheduled job definitions
-- --------------------------------------------------------------------------
CREATE TABLE sys_scheduled_job (
    sys_id              VARCHAR(32)     PRIMARY KEY,
    name                VARCHAR(255)    NOT NULL,
    schedule            VARCHAR(100)    NOT NULL,       -- cron expression or simple interval
    execution_mode      VARCHAR(20)     NOT NULL DEFAULT 'SCHEDULED',
                                                         -- SCHEDULED, MANUAL, EVENT_DRIVEN
    script              TEXT            NOT NULL,       -- DSL or script to execute
    timeout_ms          INTEGER         DEFAULT 300000, -- 5 minutes default
    retry_max           INTEGER         DEFAULT 3,
    condition_expr      TEXT,                           -- expression that must be true to run
    is_active           BOOLEAN         DEFAULT TRUE,
    created_at          TIMESTAMPTZ     DEFAULT NOW(),
    updated_at          TIMESTAMPTZ     DEFAULT NOW(),

    CONSTRAINT uq_sys_scheduled_job_name UNIQUE (name),

    CONSTRAINT ck_sys_job_exec_mode CHECK (execution_mode IN ('SCHEDULED', 'MANUAL', 'EVENT_DRIVEN'))
);

CREATE INDEX idx_sys_scheduled_job_active ON sys_scheduled_job (is_active) WHERE is_active = TRUE;

-- --------------------------------------------------------------------------
-- 9. sys_job_execution — Execution history for scheduled jobs
-- --------------------------------------------------------------------------
CREATE TABLE sys_job_execution (
    sys_id              VARCHAR(32)     PRIMARY KEY,
    job_name            VARCHAR(255)    NOT NULL,
    trigger_type        VARCHAR(20)     NOT NULL DEFAULT 'SCHEDULED',
                                                         -- SCHEDULED, MANUAL, RETRY
    status              VARCHAR(20)     NOT NULL DEFAULT 'PENDING',
    started_at          TIMESTAMPTZ,
    completed_at        TIMESTAMPTZ,
    duration_ms         INTEGER,
    error_message       TEXT,
    retry_count         INTEGER         DEFAULT 0,
    output_summary      JSONB,                          -- row counts, key results

    CONSTRAINT fk_job_execution_job
        FOREIGN KEY (job_name) REFERENCES sys_scheduled_job (name)
        ON DELETE CASCADE,

    CONSTRAINT ck_job_exec_status CHECK (status IN ('PENDING', 'RUNNING', 'SUCCESS', 'FAILED', 'TIMEOUT', 'CANCELLED')),

    CONSTRAINT ck_job_exec_trigger CHECK (trigger_type IN ('SCHEDULED', 'MANUAL', 'RETRY'))
);

CREATE INDEX idx_sys_job_execution_name      ON sys_job_execution (job_name);
CREATE INDEX idx_sys_job_execution_status    ON sys_job_execution (status);
CREATE INDEX idx_sys_job_execution_started   ON sys_job_execution (started_at DESC);
CREATE INDEX idx_sys_job_execution_completed ON sys_job_execution (completed_at DESC) WHERE completed_at IS NOT NULL;
CREATE INDEX idx_sys_job_execution_job_status ON sys_job_execution (job_name, status);

-- ============================================================================
-- Seed Data: Bootstrap the sys_table and sys_column entries for the system
-- tables themselves, enabling self-referential discovery.
-- ============================================================================

-- Register system tables
INSERT INTO sys_table (sys_id, name, label, is_abstract, is_extendable, display_field) VALUES
    (gen_random_uuid()::VARCHAR(32), 'sys_table',          'System Table',        FALSE, FALSE, 'name'),
    (gen_random_uuid()::VARCHAR(32), 'sys_column',         'System Column',       FALSE, FALSE, 'name'),
    (gen_random_uuid()::VARCHAR(32), 'sys_relationship',   'System Relationship', FALSE, FALSE, 'name'),
    (gen_random_uuid()::VARCHAR(32), 'sys_index',          'System Index',        FALSE, FALSE, 'table_name'),
    (gen_random_uuid()::VARCHAR(32), 'sys_translation',    'Translation',         FALSE, FALSE, 'translation_key'),
    (gen_random_uuid()::VARCHAR(32), 'sys_audit',          'Audit Log',           FALSE, FALSE, 'table_name'),
    (gen_random_uuid()::VARCHAR(32), 'sys_outbox',         'Outbox',              FALSE, FALSE, 'event_type'),
    (gen_random_uuid()::VARCHAR(32), 'sys_scheduled_job',  'Scheduled Job',       FALSE, FALSE, 'name'),
    (gen_random_uuid()::VARCHAR(32), 'sys_job_execution',  'Job Execution',       FALSE, FALSE, 'job_name');
