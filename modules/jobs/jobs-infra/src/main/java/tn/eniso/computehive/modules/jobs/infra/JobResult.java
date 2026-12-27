package tn.eniso.computehive.modules.jobs.infra;

import tn.eniso.computehive.core.infra.util.Checks;

/**
 * Modèle final d'un job réussi, déposé par l'agent et vérifié par le serveur.
 *
 * @param key    clé du fichier dans {@code file-storage} (son SHA-256)
 */
public record JobResult(String key, String sha256, long sizeBytes, String fileName) {

    public JobResult(String key, String sha256, long sizeBytes) {
        this(key, sha256, sizeBytes, null);
    }

    public JobResult {
        Checks.requireNonBlank(key, "result.key");
        Checks.require(sha256 != null && sha256.matches("[0-9a-f]{64}"), "result.sha256 must be 64 hex characters");
        Checks.require(sizeBytes >= 0, "result.sizeBytes must not be negative");
    }
}
