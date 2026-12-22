package sadnex.is.transaction;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.transaction.TransactionSystemException;
import sadnex.is.exception.SqlStates;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

@Slf4j
@Component
public class TwoPhaseCommitCoordinator {
    public <T> T execute(List<TwoPhaseParticipant> participants, Supplier<T> recordCommit) {
        List<TwoPhaseParticipant> started = new ArrayList<>();
        try {
            for (TwoPhaseParticipant participant : participants) {
                started.add(participant);
                participant.prepare();
                log.debug("Prepared: {}", participant.getName());
            }
        } catch (RuntimeException e) {
            log.debug("Phase 1 failed, rolling back {} participant(s)", started.size());
            rollback(started, e);
            throw e;
        }

        T decision;
        try {
            decision = recordCommit.get();
            log.debug("The decision to commit is recorded");
        } catch (RuntimeException e) {
            if (isInDoubt(e)) {
                log.warn("Whether the decision to commit is recorded is unknown; the recovery will decide it: {}",
                        e.toString());
            } else {
                rollback(participants, e);
            }
            throw e;
        }

        for (TwoPhaseParticipant participant : participants) {
            try {
                participant.commit();
                log.debug("Committed: {}", participant.getName());
            } catch (RuntimeException e) {
                log.warn("The transaction is committed, but {} has not committed yet; the recovery will finish it: {}",
                        participant.getName(), e.toString());
            }
        }
        return decision;
    }

    private static boolean isInDoubt(RuntimeException failure) {
        if (failure instanceof CannotCreateTransactionException) {
            return false;
        }
        return SqlStates.of(failure).map(state -> state.startsWith("08"))
                .orElse(failure instanceof TransactionSystemException);
    }

    private static void rollback(List<TwoPhaseParticipant> participants, RuntimeException cause) {
        for (TwoPhaseParticipant participant : participants.reversed()) {
            try {
                participant.rollback();
                log.debug("Rolled back: {}", participant.getName());
            } catch (RuntimeException e) {
                log.warn("Could not roll back {}: {}", participant.getName(), e.toString());
                cause.addSuppressed(e);
            }
        }
    }
}
