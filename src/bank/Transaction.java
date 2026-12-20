package bank;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class Transaction {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    private final long id;
    private final TransactionType type;
    private final int fromId;
    private final int toId;
    private final long amount;
    private final boolean success;
    private final String message;
    private final String threadName;
    private final LocalDateTime time;

    public Transaction(long id, TransactionType type, int fromId, int toId, long amount,
                       boolean success, String message) {
        this.id = id;
        this.type = type;
        this.fromId = fromId;
        this.toId = toId;
        this.amount = amount;
        this.success = success;
        this.message = message;
        this.threadName = Thread.currentThread().getName();
        this.time = LocalDateTime.now();
    }

    public long getId() {
        return id;
    }

    public TransactionType getType() {
        return type;
    }

    public int getFromId() {
        return fromId;
    }

    public int getToId() {
        return toId;
    }

    public long getAmount() {
        return amount;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getThreadName() {
        return threadName;
    }

    public LocalDateTime getTime() {
        return time;
    }

    @Override
    public String toString() {
        String accounts;
        switch (type) {
            case DEPOSIT:
                accounts = "на счёт " + toId;
                break;
            case WITHDRAW:
                accounts = "со счёта " + fromId;
                break;
            default:
                accounts = fromId + " -> " + toId;
                break;
        }
        return "#" + id + " [" + time.format(FORMAT) + "] " + threadName + ": "
                + type.getTitle() + " " + accounts + ", сумма " + amount + " - "
                + (success ? "выполнено" : "отказ (" + message + ")");
    }
}
