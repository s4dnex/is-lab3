package sadnex.is.repository;

import jakarta.persistence.Cache;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.postgresql.util.PSQLException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import sadnex.is.entity.LabWork;
import sadnex.is.exception.ConflictException;

import java.util.List;
import java.util.Optional;

@Repository
public class LabWorkOperationsRepository {
    private static final String RAISED_BY_FUNCTION = "P0001";

    @PersistenceContext
    private EntityManager entityManager;

    public double sumMinimalPoint() {
        Number sum = (Number) entityManager
                .createNativeQuery("select labwork_minimal_point_sum()")
                .getSingleResult();
        return sum.doubleValue();
    }

    public Optional<Integer> findIdWithMaxDescription() {
        List<?> ids = entityManager
                .createNativeQuery("select id from labwork_with_max_description()")
                .getResultList();
        return ids.stream().findFirst().map(id -> ((Number) id).intValue());
    }

    public long countByAuthor(long authorId) {
        Number count = (Number) entityManager
                .createNativeQuery("select labwork_count_by_author(cast(?1 as bigint))")
                .setParameter(1, authorId)
                .getSingleResult();
        return count.longValue();
    }

    public void decreaseDifficulty(int labWorkId, int steps) {
        call(entityManager
                .createNativeQuery(
                        "select id from labwork_decrease_difficulty(cast(?1 as integer), cast(?2 as integer))")
                .setParameter(1, labWorkId)
                .setParameter(2, steps));
        evictAfterCompletion(labWorkId);
    }

    public void addToDiscipline(int labWorkId, long disciplineId) {
        call(entityManager
                .createNativeQuery(
                        "select id from labwork_add_to_discipline(cast(?1 as integer), cast(?2 as bigint))")
                .setParameter(1, labWorkId)
                .setParameter(2, disciplineId));
        evictAfterCompletion(labWorkId);
    }

    public LabWork reload(LabWork labWork) {
        entityManager.refresh(labWork);
        return labWork;
    }
    
    private void evictAfterCompletion(int labWorkId) {
        Cache cache = entityManager.getEntityManagerFactory().getCache();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                cache.evict(LabWork.class, labWorkId);
            }
        });
    }

    private static void call(Query function) {
        try {
            function.getSingleResult();
        } catch (RuntimeException e) {
            throw getMessageRaisedByFunction(e).<RuntimeException>map(ConflictException::new).orElse(e);
        }
    }

    private static Optional<String> getMessageRaisedByFunction(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof PSQLException sqlException
                    && RAISED_BY_FUNCTION.equals(sqlException.getSQLState())
                    && sqlException.getServerErrorMessage() != null) {
                return Optional.ofNullable(sqlException.getServerErrorMessage().getMessage());
            }
        }
        return Optional.empty();
    }
}
