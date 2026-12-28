CREATE TABLE usage_history (
 job_id VARCHAR(64) PRIMARY KEY,
 user_id VARCHAR(255) NOT NULL,
 user_name VARCHAR(255),
 gpu BOOLEAN NOT NULL,
 seconds BIGINT NOT NULL CHECK (seconds >= 0),
 finished_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX usage_history_time_idx ON usage_history(finished_at);
CREATE INDEX usage_history_user_time_idx ON usage_history(user_id, finished_at);
