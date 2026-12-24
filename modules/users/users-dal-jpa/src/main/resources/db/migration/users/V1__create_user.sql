
CREATE TABLE app_user
(
    id                  VARCHAR(36) PRIMARY KEY,
    email               VARCHAR(254) NOT NULL,
    name                VARCHAR(100) NOT NULL,
    password_hash       VARCHAR(100) NOT NULL,
    role                VARCHAR(16) NOT NULL,
    status              VARCHAR(16) NOT NULL,
    diagnostics_allowed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    decided_at          TIMESTAMP WITH TIME ZONE,
    decided_by          VARCHAR(36),
    version             BIGINT NOT NULL DEFAULT 0,

    CONSTRAINT app_user_email_uk UNIQUE (email),

    CONSTRAINT app_user_role_ck
        CHECK (role IN ('MEMBER', 'ADMIN')),

    CONSTRAINT app_user_status_ck
        CHECK (status IN ('PENDING', 'ACTIVE', 'REJECTED', 'BLOCKED'))
);

CREATE INDEX app_user_status_idx ON app_user(status);

CREATE TABLE audit_log
(
    id        VARCHAR(36) PRIMARY KEY,
    actor_id  VARCHAR(36) NOT NULL,
    action    VARCHAR(32) NOT NULL,
    target_id VARCHAR(36) NOT NULL,
    at        TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX audit_log_target_idx ON audit_log(target_id);
CREATE INDEX audit_log_actor_idx ON audit_log(actor_id);
