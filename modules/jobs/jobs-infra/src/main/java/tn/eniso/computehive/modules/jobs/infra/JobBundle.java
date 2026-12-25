package tn.eniso.computehive.modules.jobs.infra;

import tn.eniso.computehive.core.infra.util.Checks;

import java.util.List;

/**
 * Code et données d'un job CUSTOM. Les fichiers sont des copies des métadonnées de la bibliothèque,
 * prises à la soumission : scheduling n'a pas besoin du module files.
 */
public record JobBundle(String entrypoint, String config, List<BundleFile> files) {

    public JobBundle {
        Checks.requireNonBlank(entrypoint, "bundle.entrypoint");
        config = config == null ? "" : config;
        files = List.copyOf(files);
    }

    public record BundleFile(String key, String sha256, long sizeBytes, String kind, String name) {
    }
}
