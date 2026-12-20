package bank;

import java.io.FileWriter;
import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

public class TransactionLog {
    private final Queue<Transaction> transactions = new ConcurrentLinkedQueue<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public Transaction add(TransactionType type, int fromId, int toId, long amount,
                           boolean success, String message) {
        Transaction transaction = new Transaction(nextId.getAndIncrement(), type, fromId, toId,
                amount, success, message);
        transactions.add(transaction);
        return transaction;
    }

    public List<Transaction> getAll() {
        return transactions.stream()
                .sorted(Comparator.comparingLong(Transaction::getId))
                .collect(Collectors.toList());
    }

    public List<Transaction> getLast(int count) {
        List<Transaction> all = getAll();
        return all.subList(Math.max(0, all.size() - count), all.size());
    }

    public List<Transaction> getAfter(int skip) {
        List<Transaction> all = getAll();
        return all.subList(Math.min(skip, all.size()), all.size());
    }

    public int size() {
        return transactions.size();
    }

    public void saveToFile(String fileName) throws IOException {
        try (FileWriter writer = new FileWriter(fileName)) {
            for (Transaction transaction : getAll()) {
                writer.write(transaction + System.lineSeparator());
            }
        }
    }
}
