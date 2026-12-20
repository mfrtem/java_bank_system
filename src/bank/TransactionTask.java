package bank;

import java.util.List;
import java.util.Random;

public class TransactionTask implements Runnable {
    private final TransferService service;
    private final List<Integer> accountIds;
    private final int count;
    private final long maxAmount;
    private final Random random = new Random();

    public TransactionTask(TransferService service, List<Integer> accountIds, int count, long maxAmount) {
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
            int from = accountIds.get(random.nextInt(accountIds.size()));
            int to = accountIds.get(random.nextInt(accountIds.size()));
            while (to == from) {
                to = accountIds.get(random.nextInt(accountIds.size()));
            }
            long amount = 1 + (long) (random.nextDouble() * maxAmount);
            service.transfer(from, to, amount);
        }
    }
}
