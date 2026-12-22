package sadnex.is.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import sadnex.is.dto.response.ImportOperationResponse;
import sadnex.is.dto.response.PageResponse;
import sadnex.is.entity.ImportOperation;
import sadnex.is.entity.ImportStatus;
import sadnex.is.event.ChangeAction;
import sadnex.is.event.ChangeEvent;
import sadnex.is.event.EntityType;
import sadnex.is.exception.NotFoundException;
import sadnex.is.mapper.ImportOperationMapper;
import sadnex.is.repository.ImportOperationRepository;
import sadnex.is.repository.UserRepository;
import sadnex.is.security.CurrentUser;
import sadnex.is.security.UserPrincipal;

import java.time.Instant;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ImportHistoryService {
    private static final int MAX_FILE_NAME_LENGTH = 255;

    private final ImportOperationRepository operations;
    private final UserRepository users;
    private final CurrentUser currentUser;
    private final ImportOperationMapper mapper;
    private final ApplicationEventPublisher events;

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public PageResponse<ImportOperationResponse> findAll(Pageable pageable) {
        UserPrincipal principal = currentUser.getPrincipal();
        return PageResponse.of(principal.isAdmin()
                ? operations.findAll(pageable)
                : operations.findAllByUserId(principal.getId(), pageable), mapper::toResponse);
    }

    @Transactional(readOnly = true)
    public ImportOperationResponse findById(Long id) {
        UserPrincipal principal = currentUser.getPrincipal();
        return (principal.isAdmin() ? operations.findById(id) : operations.findByIdAndUserId(id, principal.getId()))
                .map(mapper::toResponse)
                .orElseThrow(() -> new NotFoundException("Import operation with id " + id + " not found"));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public long start(long userId, String fileName) {
        ImportOperation operation = new ImportOperation();
        operation.setUser(users.getReferenceById(userId));
        operation.setStatus(ImportStatus.IN_PROGRESS);
        operation.setFileName(fileName == null ? null
                : fileName.substring(0, Math.min(fileName.length(), MAX_FILE_NAME_LENGTH)));
        operation.setStartedAt(Instant.now());
        operations.saveAndFlush(operation);
        events.publishEvent(new ChangeEvent(EntityType.IMPORT, ChangeAction.CREATED, operation.getId(), null));
        return operation.getId();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public ImportOperationResponse succeed(long id, int addedCount, String fileKey) {
        ImportOperation operation = operations.findLockedById(id)
                .orElseThrow(() -> new IllegalStateException("Import operation " + id + " disappeared"));
        if (operation.getStatus() != ImportStatus.IN_PROGRESS) {
            throw new IllegalStateException("Import operation " + id + " has already finished: "
                    + operation.getStatus());
        }
        operation.setStatus(ImportStatus.SUCCEEDED);
        operation.setFinishedAt(Instant.now());
        operation.setAddedCount(addedCount);
        operation.setFileKey(fileKey);
        operations.flush();
        events.publishEvent(new ChangeEvent(EntityType.IMPORT, ChangeAction.UPDATED, id, null));
        return mapper.toResponse(operation);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void fail(long id, String error) {
        if (operations.failInProgress(id, ImportStatus.IN_PROGRESS, ImportStatus.FAILED, Instant.now(), error) > 0) {
            events.publishEvent(new ChangeEvent(EntityType.IMPORT, ChangeAction.UPDATED, id, null));
        }
    }

    @Transactional
    public void failInterrupted(Instant startedBefore) {
        int interrupted = operations.failInProgressStartedBefore(ImportStatus.IN_PROGRESS, ImportStatus.FAILED,
                startedBefore, Instant.now(), "Interrupted: the import could not finish");
        if (interrupted > 0) {
            log.warn("Marked {} interrupted import operation(s) as failed", interrupted);
            events.publishEvent(new ChangeEvent(EntityType.IMPORT, ChangeAction.UPDATED, 0, null));
        }
    }

    @Transactional(readOnly = true)
    public Optional<ImportStatus> findStatus(long id) {
        return operations.findById(id).map(ImportOperation::getStatus);
    }

    @Transactional(readOnly = true)
    public ImportOperation findAccessible(Long id) {
        UserPrincipal principal = currentUser.getPrincipal();
        return (principal.isAdmin() ? operations.findById(id) : operations.findByIdAndUserId(id, principal.getId()))
                .orElseThrow(() -> new NotFoundException("Import operation with id " + id + " not found"));
    }
}
