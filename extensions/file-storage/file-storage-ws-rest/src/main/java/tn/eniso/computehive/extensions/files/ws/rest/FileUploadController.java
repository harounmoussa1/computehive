package tn.eniso.computehive.extensions.files.ws.rest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.util.unit.DataSize;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.eniso.computehive.core.infra.exception.ValidationException;
import tn.eniso.computehive.extensions.files.api.FileKey;
import tn.eniso.computehive.extensions.files.api.FileStorageException;
import tn.eniso.computehive.extensions.files.api.FileStore;
import tn.eniso.computehive.extensions.files.api.StoredFile;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;

/**
 * Dépôt d'un modèle final par un agent : {@code PUT /api/files/{sha256}}, avant d'envoyer {@code Finished}.
 * Protégé par le jeton des agents ({@link FileAuthenticationFilter}). La taille est limitée et l'empreinte est
 * recalculée par le serveur ; la clé d'un fichier est toujours celle de son contenu réel.
 */
@RestController
public class FileUploadController {

    private final FileStore store;
    private final long maxBytes;

    public FileUploadController(FileStore store,
                                @Value("${computehive.files.max-result-size:2GB}") DataSize maxSize) {
        this.store = store;
        this.maxBytes = maxSize.toBytes();
    }

    public record FileReceipt(String key, String sha256, long sizeBytes) {
    }

    @PutMapping(value = FileDownloadController.PATH, consumes = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public ResponseEntity<FileReceipt> upload(@PathVariable String key, InputStream content) {
        FileKey expected = FileKey.parse(key);
        StoredFile stored = store.store(new BoundedInputStream(content, maxBytes));
        if (!stored.key().equals(expected)) {
            throw new ValidationException("file is corrupted: announced sha256 " + expected + ", received "
                    + stored.sha256());
        }
        return ResponseEntity.created(URI.create("/api/files/" + stored.sha256()))
                .body(new FileReceipt(stored.sha256(), stored.sha256(), stored.sizeBytes()));
    }

    @ExceptionHandler(FileStorageException.class)
    public ProblemDetail storageUnavailable(FileStorageException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
    }

    /** Refuse le dépôt dès que la limite est dépassée, pour ne pas remplir le disque. */
    private static final class BoundedInputStream extends FilterInputStream {

        private final long limit;
        private long count;

        BoundedInputStream(InputStream in, long limit) {
            super(in);
            this.limit = limit;
        }

        @Override
        public int read() throws IOException {
            int b = super.read();
            if (b >= 0) {
                add(1);
            }
            return b;
        }

        @Override
        public int read(byte[] buffer, int offset, int length) throws IOException {
            int read = super.read(buffer, offset, length);
            if (read > 0) {
                add(read);
            }
            return read;
        }

        private void add(int bytes) {
            count += bytes;
            if (count > limit) {
                throw new ValidationException("file exceeds the maximum size of " + limit + " bytes");
            }
        }
    }
}
