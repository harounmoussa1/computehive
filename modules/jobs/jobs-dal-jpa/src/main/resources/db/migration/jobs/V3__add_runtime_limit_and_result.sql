-- Durée maximale d'exécution (0 = pas de limite) et modèle final d'un job réussi.
ALTER TABLE job ADD COLUMN max_runtime_seconds BIGINT NOT NULL DEFAULT 0;
ALTER TABLE job ADD COLUMN result_key VARCHAR(64);
ALTER TABLE job ADD COLUMN result_sha256 VARCHAR(64);
ALTER TABLE job ADD COLUMN result_size_bytes BIGINT;
