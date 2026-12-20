package bank;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Statistics {
    private final List<Transaction> transactions;

    public Statistics(List<Transaction> transactions) {
        this.transactions = transactions;
    }

    public long count(TransactionType type) {
        return transactions.stream()
                .filter(t -> t.getType() == type)
                .count();
    }

    public long countSuccessful(TransactionType type) {
        return transactions.stream()
                .filter(t -> t.getType() == type && t.isSuccess())
                .count();
    }

    public long countFailed(TransactionType type) {
        return count(type) - countSuccessful(type);
    }

    public BigInteger totalAmount(TransactionType type) {
        return transactions.stream()
                .filter(t -> t.getType() == type && t.isSuccess())
                .map(t -> BigInteger.valueOf(t.getAmount()))
                .reduce(BigInteger.ZERO, BigInteger::add);
    }

    public long maxAmount(TransactionType type) {
        return transactions.stream()
                .filter(t -> t.getType() == type && t.isSuccess())
                .mapToLong(Transaction::getAmount)
                .max()
                .orElse(0);
    }

    public Map<String, Long> countByThread() {
        return transactions.stream()
                .collect(Collectors.groupingBy(Transaction::getThreadName, TreeMap::new, Collectors.counting()));
    }

    public String report() {
        StringBuilder sb = new StringBuilder();
        sb.append("Всего операций: ").append(transactions.size()).append('\n');
        for (TransactionType type : TransactionType.values()) {
            if (count(type) == 0) {
                continue;
            }
            sb.append(type.getTitle()).append(": ").append(count(type))
                    .append(" (выполнено ").append(countSuccessful(type))
                    .append(", отказов ").append(countFailed(type))
                    .append("), сумма ").append(totalAmount(type))
                    .append(", максимум ").append(maxAmount(type)).append('\n');
        }
        sb.append("Операций по потокам:\n");
        for (Map.Entry<String, Long> entry : countByThread().entrySet()) {
            sb.append("  ").append(entry.getKey()).append(": ").append(entry.getValue()).append('\n');
        }
        return sb.toString().trim();
    }
}