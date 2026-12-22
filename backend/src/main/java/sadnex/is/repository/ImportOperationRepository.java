package sadnex.is.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sadnex.is.entity.ImportOperation;
import sadnex.is.entity.ImportStatus;

import java.time.Instant;
import java.util.Optional;

public interface ImportOperationRepository extends JpaRepository<ImportOperation, Long> {
    Page<ImportOperation> findAllByUserId(Long userId, Pageable pageable);

    Optional<ImportOperation> findByIdAndUserId(Long id, Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from ImportOperation o where o.id = :id")
    Optional<ImportOperation> findLockedById(@Param("id") long id);

    @Modifying
    @Query("update ImportOperation o set o.status = :failed, o.finishedAt = :now, o.error = :error"
            + " where o.id = :id and o.status = :inProgress")
    int failInProgress(@Param("id") long id,
                       @Param("inProgress") ImportStatus inProgress,
                       @Param("failed") ImportStatus failed,
                       @Param("now") Instant now,
                       @Param("error") String error);

    @Modifying
    @Query("update ImportOperation o set o.status = :failed, o.finishedAt = :now, o.error = :error"
            + " where o.status = :inProgress and o.startedAt < :startedBefore")
    int failInProgressStartedBefore(@Param("inProgress") ImportStatus inProgress,
                                    @Param("failed") ImportStatus failed,
                                    @Param("startedBefore") Instant startedBefore,
                                    @Param("now") Instant now,
                                    @Param("error") String error);
}
