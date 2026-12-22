package sadnex.is.transaction;

public interface TwoPhaseParticipant {
    String getName();

    void prepare();

    void commit();

    void rollback();
}
