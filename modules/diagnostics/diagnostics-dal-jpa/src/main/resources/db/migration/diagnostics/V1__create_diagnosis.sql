CREATE TABLE diagnostics.diagnosis (
                                       id              VARCHAR(36)  PRIMARY KEY,
                                       job_id          VARCHAR(255) NOT NULL,
                                       attempt_id      BIGINT       NOT NULL,
                                       error           TEXT,
                                       log_tail        TEXT,
                                       failed_at       TIMESTAMPTZ  NOT NULL,
                                       status          VARCHAR(20)  NOT NULL,
                                       attempts        INTEGER      NOT NULL,
                                       next_attempt_at TIMESTAMPTZ  NOT NULL,
                                       locked_until    TIMESTAMPTZ,
                                       category        VARCHAR(30),
                                       cause           TEXT,
                                       suggestion      TEXT,
                                       model           VARCHAR(100),
                                       created_at      TIMESTAMPTZ  NOT NULL,
                                       updated_at      TIMESTAMPTZ  NOT NULL,
                                       version         BIGINT       NOT NULL,
                                       CONSTRAINT uq_diagnosis_attempt UNIQUE (job_id, attempt_id)
);

CREATE INDEX ix_diagnosis_due ON diagnostics.diagnosis (status, next_attempt_at);
