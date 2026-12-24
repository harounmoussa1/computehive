
-- Dernières lignes stdout/stderr de la tentative échouée.
-- Les logs sont limités à 32 Ko UTF-8 dans le domaine.

ALTER TABLE scheduling.assignment
    ADD COLUMN log_tail TEXT;
