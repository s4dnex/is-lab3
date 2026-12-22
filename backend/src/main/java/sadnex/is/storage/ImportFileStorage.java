package sadnex.is.storage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import sadnex.is.config.StorageProperties;
import sadnex.is.exception.FileStorageException;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.S3Object;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

@Slf4j
@Component
public class ImportFileStorage {
    private static final String PENDING = "pending/";
    private static final String COMMITTED = "imports/";

    private final S3Client s3;
    private final String bucket;

    public ImportFileStorage(S3Client s3, StorageProperties properties) {
        this.s3 = s3;
        this.bucket = properties.bucket();
    }

    public static String toCommittedKeyFormat(long operationId) {
        return COMMITTED + operationId;
    }

    private static String toPendingKeyFormat(long operationId) {
        return PENDING + operationId;
    }

    public List<Long> getPendingOperationIds() {
        return call(() -> s3.listObjectsV2Paginator(request -> request.bucket(bucket).prefix(PENDING))
                .contents().stream()
                .map(S3Object::key)
                .map(key -> key.substring(PENDING.length()))
                .filter(id -> id.matches("\\d{1,18}"))
                .map(Long::valueOf)
                .toList());
    }

    public void prepare(long operationId, byte[] content, String contentType) {
        call(() -> s3.putObject(request -> request
                .bucket(bucket)
                .key(toPendingKeyFormat(operationId))
                .contentType(contentType == null ? "application/octet-stream" : contentType),
                RequestBody.fromBytes(content)));
    }

    public void commit(long operationId) {
        String pending = toPendingKeyFormat(operationId);
        String committed = toCommittedKeyFormat(operationId);
        try {
            call(() -> s3.copyObject(request -> request
                    .sourceBucket(bucket).sourceKey(pending)
                    .destinationBucket(bucket).destinationKey(committed)));
        } catch (FileStorageException e) {
            if (e.getCause() instanceof NoSuchKeyException && exists(committed)) {
                return;
            }
            throw e;
        }
        call(() -> s3.deleteObject(request -> request.bucket(bucket).key(pending)));
    }

    public void rollback(long operationId) {
        call(() -> s3.deleteObject(request -> request.bucket(bucket).key(toPendingKeyFormat(operationId))));
    }

    public Optional<StoredFile> read(long operationId) {
        return read(toCommittedKeyFormat(operationId)).or(() -> read(toPendingKeyFormat(operationId)));
    }

    private Optional<StoredFile> read(String key) {
        try {
            ResponseBytes<GetObjectResponse> object = call(() -> s3.getObjectAsBytes(request -> request
                    .bucket(bucket).key(key)));
            return Optional.of(new StoredFile(object.asByteArray(), object.response().contentType()));
        } catch (FileStorageException e) {
            if (e.getCause() instanceof NoSuchKeyException) {
                return Optional.empty();
            }
            throw e;
        }
    }

    private boolean exists(String key) {
        try {
            call(() -> s3.headObject(request -> request.bucket(bucket).key(key)));
            return true;
        } catch (FileStorageException e) {
            return false;
        }
    }

    private static <T> T call(Supplier<T> request) {
        try {
            return request.get();
        } catch (SdkException e) {
            throw new FileStorageException("The file storage is unavailable", e);
        }
    }
}
