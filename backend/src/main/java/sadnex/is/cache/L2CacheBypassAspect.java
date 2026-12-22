package sadnex.is.cache;

import jakarta.persistence.CacheRetrieveMode;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import sadnex.is.config.PersistenceConfig;

import java.sql.Connection;
import java.util.Set;

@Aspect
@Component
@Order(PersistenceConfig.TRANSACTION_ORDER + 1)
public class L2CacheBypassAspect {
    private static final String RETRIEVE_MODE = "jakarta.persistence.cache.retrieveMode";
    private static final Set<Integer> ISOLATION_LEVELS = Set.of(
            Connection.TRANSACTION_REPEATABLE_READ, Connection.TRANSACTION_SERIALIZABLE);

    @PersistenceContext
    private EntityManager entityManager;

    @Around("within(sadnex.is..*) && (@annotation(org.springframework.transaction.annotation.Transactional)"
            + " || @within(org.springframework.transaction.annotation.Transactional))")
    public Object bypassCache(ProceedingJoinPoint call) throws Throwable {
        if (!isIsolatedChangingTransaction()) {
            return call.proceed();
        }
        Object previousMode = entityManager.getProperties().getOrDefault(RETRIEVE_MODE, CacheRetrieveMode.USE);
        entityManager.setProperty(RETRIEVE_MODE, CacheRetrieveMode.BYPASS);
        try {
            return call.proceed();
        } finally {
            entityManager.setProperty(RETRIEVE_MODE, previousMode);
        }
    }

    private static boolean isIsolatedChangingTransaction() {
        Integer isolationLevel = TransactionSynchronizationManager.getCurrentTransactionIsolationLevel();
        return TransactionSynchronizationManager.isActualTransactionActive()
                && !TransactionSynchronizationManager.isCurrentTransactionReadOnly()
                && isolationLevel != null && ISOLATION_LEVELS.contains(isolationLevel);
    }
}
