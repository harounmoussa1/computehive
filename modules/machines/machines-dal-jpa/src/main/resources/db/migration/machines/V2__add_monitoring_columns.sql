-- Système, GPU utilisé et dernières mesures annoncées par les agents.
ALTER TABLE machine ADD COLUMN os VARCHAR(32);
ALTER TABLE machine ADD COLUMN gpu_index INTEGER;
ALTER TABLE machine ADD COLUMN gpu_driver_version VARCHAR(64);
ALTER TABLE machine ADD COLUMN cuda_version VARCHAR(32);
ALTER TABLE machine ADD COLUMN cpu_percent DOUBLE PRECISION;
ALTER TABLE machine ADD COLUMN ram_free_mb BIGINT;
ALTER TABLE machine ADD COLUMN gpu_temperature_c INTEGER;
