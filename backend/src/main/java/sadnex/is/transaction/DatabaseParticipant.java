package sadnex.is.transaction;

import lombok.Getter;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;

import java.util.function.Supplier;

public final class DatabaseParticipant<T> implements TwoPhaseParticipant {
    private final PreparedTransactions preparedTransactions;

    @Getter
    private final String id;
    private final TransactionDefinition definition;
    private final Supplier<T> work;
    private TransactionStatus transaction;
    private boolean prepareSent;
    @Getter
    private T result;

    public DatabaseParticipant(PreparedTransactions preparedTransactions, String id,
                               TransactionDefinition definition, Supplier<T> work) {
        this.preparedTransactions = preparedTransactions;
        this.id = id;
        this.definition = definition;
        this.work = work;
    }

    @Override
    public String getName() {
        return "database, prepared transaction " + id;
    }

    @Override
    public void prepare() {
        transaction = preparedTransactions.begin(definition);
        result = work.get();
        prepareSent = true;
        preparedTransactions.prepare(transaction, id);
    }

    @Override
    public void commit() {
        preparedTransactions.commit(id);
    }

    @Override
    public void rollback() {
        if (prepareSent) {
            preparedTransactions.rollback(id);
        } else if (transaction != null) {
            preparedTransactions.rollback(transaction);
        }
    }
}
