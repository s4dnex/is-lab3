package sadnex.is.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import sadnex.is.entity.ImportStatus;
import sadnex.is.exception.FileStorageException;
import sadnex.is.storage.ImportFileStorage;
import sadnex.is.transaction.PreparedTransactions;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class ImportRecovery {
    private final ImportHistoryService history;
    private final PreparedTransactions preparedTransactions;
    private final ImportFileStorage storage;

    @Value("${app.imports.stale-after:10m}")
    private Duration staleAfter;

    @EventListener(ApplicationReadyEvent.class)
    public void recoverOnStart() {
        recover(Instant.now());
    }

    @Scheduled(initialDelayString = "${app.imports.recovery-interval:5m}",
            fixedDelayString = "${app.imports.recovery-interval:5m}")
    public void recoverPeriodically() {
        recover(Instant.now().minus(staleAfter));
    }

    private void recover(Instant inProgressBefore) {
        List<String> prepared;
        try {
            history.failInterrupted(inProgressBefore);
            prepared = preparedTransactions.getPreparedTransactions(ImportService.TRANSACTION_ID_PREFIX);
        } catch (RuntimeException e) {
            log.warn("Import recovery: the database is unavailable: {}", e.toString());
            return;
        }
        for (String transactionId : prepared) {
            long operationId = Long.parseLong(transactionId.substring(ImportService.TRANSACTION_ID_PREFIX.length()));
            finish(operationId, "prepared transaction",
                    () -> preparedTransactions.commit(transactionId), () -> preparedTransactions.rollback(transactionId));
        }

        List<Long> pending;
        try {
            pending = storage.getPendingOperationIds();
        } catch (FileStorageException e) {
            log.warn("Import recovery: the file storage is unavailable: {}", e.getCause().toString());
            return;
        }
        for (long operationId : pending) {
            finish(operationId, "file", () -> storage.commit(operationId), () -> storage.rollback(operationId));
        }
    }

    private void finish(long operationId, String participant, Runnable commit, Runnable rollback) {
        try {
            Optional<ImportStatus> status = history.findStatus(operationId);
            if (status.isPresent() && status.get() == ImportStatus.IN_PROGRESS) {
                return;
            }
            if (status.isPresent() && status.get() == ImportStatus.SUCCEEDED) {
                commit.run();
                log.info("Import recovery: committed the {} of import operation {}", participant, operationId);
            } else {
                rollback.run();
                log.info("Import recovery: rolled back the {} of import operation {}", participant, operationId);
            }
        } catch (RuntimeException e) {
            log.warn("Import recovery: could not finish the {} of import operation {}: {}",
                    participant, operationId, e.toString());
        }
    }
}
