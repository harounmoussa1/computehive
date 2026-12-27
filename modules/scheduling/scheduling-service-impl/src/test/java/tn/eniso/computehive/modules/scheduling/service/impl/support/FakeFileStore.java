package tn.eniso.computehive.modules.scheduling.service.impl.support;

import tn.eniso.computehive.extensions.files.api.FileKey;
import tn.eniso.computehive.extensions.files.api.FileStorageException;
import tn.eniso.computehive.extensions.files.api.FileStore;
import tn.eniso.computehive.extensions.files.api.StoredFile;

import java.io.InputStream;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class FakeFileStore implements FileStore {

    private final Map<FileKey, Long> sizes = new HashMap<>();
    private boolean down;

    public void add(String sha256, long size) {
        sizes.put(new FileKey(sha256), size);
    }

    public void down(boolean down) {
        this.down = down;
    }

    @Override
    public StoredFile store(InputStream content) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Optional<StoredFile> find(FileKey key) {
        if (down) {
            throw new FileStorageException("storage down", null);
        }
        return Optional.ofNullable(sizes.get(key)).map(size -> new StoredFile(key, size, Instant.EPOCH));
    }

    @Override
    public InputStream open(FileKey key, long offset) {
        throw new UnsupportedOperationException();
    }
}
