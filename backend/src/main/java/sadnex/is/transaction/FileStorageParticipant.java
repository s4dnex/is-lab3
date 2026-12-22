package sadnex.is.transaction;

import lombok.Getter;
import sadnex.is.storage.ImportFileStorage;

public final class FileStorageParticipant implements TwoPhaseParticipant {
    private final ImportFileStorage storage;

    @Getter
    private final long operationId;
    private final byte[] content;
    private final String contentType;

    public FileStorageParticipant(ImportFileStorage storage, long operationId, byte[] content, String contentType) {
        this.storage = storage;
        this.operationId = operationId;
        this.content = content;
        this.contentType = contentType;
    }

    @Override
    public String getName() {
        return "file storage, import " + operationId;
    }

    @Override
    public void prepare() {
        storage.prepare(operationId, content, contentType);
    }

    @Override
    public void commit() {
        storage.commit(operationId);
    }

    @Override
    public void rollback() {
        storage.rollback(operationId);
    }
}
