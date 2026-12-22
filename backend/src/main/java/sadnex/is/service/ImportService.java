package sadnex.is.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.DefaultTransactionDefinition;
import org.springframework.web.multipart.MultipartFile;
import sadnex.is.dto.request.ImportFileRequest;
import sadnex.is.dto.response.DownloadedFile;
import sadnex.is.dto.response.ImportOperationResponse;
import sadnex.is.entity.ImportOperation;
import sadnex.is.exception.FileStorageException;
import sadnex.is.exception.ImportFileException;
import sadnex.is.exception.NotFoundException;
import sadnex.is.exception.SqlStates;
import sadnex.is.mapper.DownloadedFileMapper;
import sadnex.is.security.CurrentUser;
import sadnex.is.security.UserPrincipal;
import sadnex.is.storage.ImportFileStorage;
import sadnex.is.storage.StoredFile;
import sadnex.is.transaction.DatabaseParticipant;
import sadnex.is.transaction.FileStorageParticipant;
import sadnex.is.transaction.PreparedTransactions;
import sadnex.is.transaction.TwoPhaseCommitCoordinator;
import sadnex.is.util.ImportFileReader;
import sadnex.is.util.QrImportDecoder;

import java.io.IOException;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ImportService {
    static final String TRANSACTION_ID_PREFIX = "is-lab3-import-";

    private final QrImportDecoder decoder;
    private final ImportFileReader reader;
    private final LabWorkImporter importer;
    private final ImportHistoryService history;
    private final ImportFileStorage storage;
    private final TwoPhaseCommitCoordinator coordinator;
    private final PreparedTransactions preparedTransactions;
    private final CurrentUser currentUser;
    private final ApplicationEventPublisher events;
    private final DownloadedFileMapper downloadedFileMapper;
    static String toTransactionIdFormat(long operationId) {
        return TRANSACTION_ID_PREFIX + operationId;
    }

    public ImportOperationResponse importFile(MultipartFile upload) {
        UserPrincipal principal = currentUser.getPrincipal();
        long operationId = history.start(principal.getId(), upload.getOriginalFilename());
        try {
            byte[] content = upload.getBytes();
            ImportFileRequest file = reader.read(decoder.decode(content));

            DefaultTransactionDefinition definition = new DefaultTransactionDefinition();
            definition.setIsolationLevel(TransactionDefinition.ISOLATION_SERIALIZABLE);
            definition.setName("import " + operationId);

            var fileParticipant = new FileStorageParticipant(storage, operationId, content, upload.getContentType());
            var databaseParticipant = new DatabaseParticipant<>(preparedTransactions, toTransactionIdFormat(operationId),
                    definition, () -> importer.importAll(file, principal.getId()));
            ImportOperationResponse result = coordinator.execute(List.of(fileParticipant, databaseParticipant),
                    () -> history.succeed(operationId, databaseParticipant.getResult().labWorkCount(),
                            ImportFileStorage.toCommittedKeyFormat(operationId)));
            databaseParticipant.getResult().events().forEach(events::publishEvent);
            return result;
        } catch (ImportFileException e) {
            String error = e.getMessage();
            if (!e.getErrors().isEmpty()) {
                var first = e.getErrors().getFirst();
                error += ". First: " + first.field() + ": " + first.message();
            }
            fail(operationId, error);
            throw e.withOperationId(operationId);
        } catch (IOException e) {
            fail(operationId, "The uploaded file could not be read");
            throw new ImportFileException("The uploaded file could not be read").withOperationId(operationId);
        } catch (FileStorageException e) {
            fail(operationId, "The file storage is unavailable");
            log.warn("Import operation {} failed: {}", operationId, e.getCause().toString());
            throw e;
        } catch (CannotCreateTransactionException | DataAccessResourceFailureException e) {
            fail(operationId, "The database is unavailable");
            log.warn("Import operation {} failed: {}", operationId, e.toString());
            throw e;
        } catch (RuntimeException e) {
            fail(operationId, SqlStates.isConcurrencyFailure(e)
                    ? "The data was changed by another user at the same time; try again"
                    : "Internal server error");
            if (!SqlStates.isConcurrencyFailure(e)) {
                log.error("Import operation {} failed", operationId, e);
            }
            throw e;
        }
    }

    public DownloadedFile download(Long operationId) {
        ImportOperation operation = history.findAccessible(operationId);
        if (operation.getFileKey() == null) {
            throw new NotFoundException("Import operation " + operationId + " has no stored file");
        }
        StoredFile file = storage.read(operationId)
                .orElseThrow(() -> new NotFoundException("The file of import operation " + operationId
                        + " is missing in the storage"));
        return downloadedFileMapper.toResponse(operation, file);
    }

    private void fail(long operationId, String error) {
        try {
            history.fail(operationId, error);
        } catch (RuntimeException e) {
            log.warn("Could not record the failure of import operation {}: {}", operationId, e.toString());
        }
    }
}
