package tn.eniso.computehive.modules.scheduling.service.impl;

import org.springframework.stereotype.Component;
import tn.eniso.computehive.core.infra.exception.RemoteModuleUnavailableException;
import tn.eniso.computehive.core.infra.exception.ValidationException;
import tn.eniso.computehive.extensions.files.api.FileKey;
import tn.eniso.computehive.extensions.files.api.FileStorageException;
import tn.eniso.computehive.extensions.files.api.FileStore;
import tn.eniso.computehive.extensions.files.api.StoredFile;
import tn.eniso.computehive.modules.jobs.infra.JobResult;
import tn.eniso.computehive.modules.scheduling.infra.agent.FinishedReport;

/**
 * Vérifie le fichier de résultat annoncé par {@code Finished} avant de l'enregistrer sur le job : la clé est
 * l'empreinte annoncée, le fichier a été déposé, et sa taille est la bonne. Le stockage est adressé par le
 * contenu : l'empreinte est calculée par le serveur au dépôt.
 */
@Component
public class ResultVerifier {

    private final FileStore store;

    public ResultVerifier(FileStore store) {
        this.store = store;
    }

    /**
     * @return le résultat vérifié, ou {@code null} si l'agent n'en annonce aucun
     * @throws ValidationException              si le résultat annoncé n'est pas celui qui a été déposé
     * @throws RemoteModuleUnavailableException si le stockage est indisponible : le message n'est pas acquitté,
     *                                          l'agent le renverra
     */
    public JobResult verify(FinishedReport report) {
        if (!report.hasResult()) {
            return null;
        }
        if (report.resultKey() == null || report.resultSha256() == null) {
            throw new ValidationException("result key and sha256 are both required");
        }
        FileKey key = FileKey.parse(report.resultKey());
        if (!key.sha256().equalsIgnoreCase(report.resultSha256())) {
            throw new ValidationException("result key does not match the announced sha256");
        }
        StoredFile stored;
        try {
            stored = store.find(key).orElseThrow(() ->
                    new ValidationException("result " + key + " was announced but never uploaded"));
        } catch (FileStorageException e) {
            throw new RemoteModuleUnavailableException("file-storage", e.getMessage(), e);
        }
        if (stored.sizeBytes() != report.resultSizeBytes()) {
            throw new ValidationException("result " + key + " has " + stored.sizeBytes() + " bytes, "
                    + report.resultSizeBytes() + " announced");
        }
        return new JobResult(key.sha256(), key.sha256(), stored.sizeBytes(), safeFileName(report.resultFileName()));
    }

    private static String safeFileName(String name) {
        if (name == null || name.isBlank()) return null;
        String base = name.replace('\\', '/');
        base = base.substring(base.lastIndexOf('/') + 1);
        if (base.isBlank() || base.equals(".") || base.equals("..") || base.length() > 255
                || base.chars().anyMatch(c -> c < 32 || c == 127)) {
            throw new ValidationException("invalid result file name");
        }
        return base;
    }
}
