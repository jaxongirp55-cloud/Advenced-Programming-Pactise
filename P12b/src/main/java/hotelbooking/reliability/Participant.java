package hotelbooking.reliability;

public interface Participant {
    String name();
    boolean prepare(String globalTransactionId);
    void commitPrepared(String globalTransactionId);
    void rollbackPrepared(String globalTransactionId);
}
