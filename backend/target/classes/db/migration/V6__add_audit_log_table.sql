CREATE SEQUENCE IF NOT EXISTS audit_log_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE audit_log (
    id              BIGINT                      NOT NULL,
    operator        VARCHAR(100)                NOT NULL,
    entity_type     VARCHAR(50)                 NOT NULL,
    entity_id       BIGINT                      NOT NULL,
    operation_type  VARCHAR(20)                 NOT NULL,
    description     VARCHAR(500),
    client_ip       VARCHAR(45),
    created_at      TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    signature       VARCHAR(128)                NOT NULL,
    CONSTRAINT pk_audit_log PRIMARY KEY (id, created_at)
) PARTITION BY RANGE (created_at);

CREATE TABLE audit_log_hot PARTITION OF audit_log
    FOR VALUES FROM ('2025-01-01') TO ('2026-07-01');

CREATE TABLE audit_log_cold PARTITION OF audit_log
    FOR VALUES FROM ('2024-01-01') TO ('2025-01-01');

CREATE TABLE audit_log_default PARTITION OF audit_log DEFAULT;

CREATE INDEX idx_audit_log_operator ON audit_log (operator);
CREATE INDEX idx_audit_log_entity_type ON audit_log (entity_type);
CREATE INDEX idx_audit_log_operation_type ON audit_log (operation_type);
CREATE INDEX idx_audit_log_created_at ON audit_log (created_at);
CREATE INDEX idx_audit_log_operator_created_at ON audit_log (operator, created_at);
CREATE INDEX idx_audit_log_entity_type_created_at ON audit_log (entity_type, created_at);
