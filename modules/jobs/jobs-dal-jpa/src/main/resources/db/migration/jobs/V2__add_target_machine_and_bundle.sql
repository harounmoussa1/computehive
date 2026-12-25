-- Machine choisie par l'utilisateur et fichiers d'un job CUSTOM.
ALTER TABLE job ADD COLUMN target_machine_id VARCHAR(36);
ALTER TABLE job ADD COLUMN bundle_json TEXT;
