package bank;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class TransactionTask implements Runnable {
    private final TransferService service;
    private final List<Integer> accountIds;
    private final int count;
    private final long maxAmount;

    public TransactionTask(TransferService service, List<Integer> accountIds, int count, long maxAmount) {
        if (service == null) {
            throw new IllegalArgumentException("Сервис переводов не задан");
        }
        if (accountIds == null || accountIds.size() < 2) {
            throw new IllegalArgumentException("Для переводов нужно хотя бы два счёта");
        }
        if (count <= 0) {
            throw new IllegalArgumentException("Количество переводов должно быть больше нуля");
        }
        if (maxAmount <= 0) {
            throw new IllegalArgumentException("Максимальная сумма перевода должна быть больше нуля");
        }
        this.service = service;
        this.accountIds = accountIds;
        this.count = count;
        this.maxAmount = maxAmount;
    }

    @Override
    public void run() {
        for (int i = 0; i < count; i++) {
            if (Thread.interrupted()) {
                return;
            }
            int from = accountIds.get(ThreadLocalRandom.current().nextInt(accountIds.size()));
            int to = accountIds.get(ThreadLocalRandom.current().nextInt(accountIds.size()));
            while (to == from) {
                to = accountIds.get(ThreadLocalRandom.current().nextInt(accountIds.size()));
            }
            long amount = ThreadLocalRandom.current().nextLong(maxAmount) + 1;
            service.transfer(from, to, amount);
        }
    }
}
