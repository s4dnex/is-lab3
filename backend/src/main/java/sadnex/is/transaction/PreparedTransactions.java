package sadnex.is.transaction;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.CacheStoreMode;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import sadnex.is.exception.SqlStates;

import java.util.List;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class PreparedTransactions {
    private static final String STORE_MODE = "jakarta.persistence.cache.storeMode";
    private static final String UNDEFINED_OBJECT = "42704";
    private static final Pattern ID = Pattern.compile("[\\w.:-]{1,200}");

    @PersistenceContext
    private EntityManager entityManager;
    private final PlatformTransactionManager transactionManager;
    private final JdbcTemplate jdbc;

    @PostConstruct
    void checkEnabled() {
        Integer max = jdbc.queryForObject("SELECT current_setting('max_prepared_transactions')::int", Integer.class);
        if (max == null || max == 0) {
            throw new IllegalStateException("PostgreSQL has prepared transactions off");
        }
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public List<String> getPreparedTransactions(String idPrefix) {
        return jdbc.queryForList("SELECT gid FROM pg_prepared_xacts WHERE database = current_database()"
                + " AND starts_with(gid, ?) ORDER BY prepared", String.class, idPrefix);
    }

    public TransactionStatus begin(TransactionDefinition definition) {
        TransactionStatus transaction = transactionManager.getTransaction(definition);
        entityManager.setProperty(STORE_MODE, CacheStoreMode.BYPASS);
        return transaction;
    }

    public void prepare(TransactionStatus transaction, String id) {
        try {
            entityManager.flush();
            if (!TransactionSynchronizationManager.isActualTransactionActive()) {
                throw new IllegalStateException("No transaction to prepare");
            }
            execute("PREPARE TRANSACTION", id);
        } catch (RuntimeException e) {
            try {
                transactionManager.rollback(transaction);
            } catch (RuntimeException rollbackFailure) {
                e.addSuppressed(rollbackFailure);
            }
            throw e;
        }
        transactionManager.commit(transaction);
    }

    public void rollback(TransactionStatus transaction) {
        if (!transaction.isCompleted()) {
            transactionManager.rollback(transaction);
        }
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public boolean commit(String id) {
        return finish("COMMIT PREPARED", id);
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public boolean rollback(String id) {
        return finish("ROLLBACK PREPARED", id);
    }

    private boolean finish(String command, String id) {
        try {
            execute(command, id);
            return true;
        } catch (RuntimeException e) {
            if (SqlStates.is(e, UNDEFINED_OBJECT)) {
                return false;
            }
            throw e;
        }
    }

    @SuppressWarnings("SqlSourceToSinkFlow")
    private void execute(String command, String id) {
        if (!ID.matcher(id).matches()) {
            throw new IllegalArgumentException("Invalid prepared transaction id: " + id);
        }
        jdbc.execute(command + " '" + id + "'");
    }
}
