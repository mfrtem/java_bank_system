package bank;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class TransferService {
    private final Bank bank;
    private final TransactionLog log;

    public TransferService(Bank bank, TransactionLog log) {
        this.bank = bank;
        this.log = log;
    }

    public Transaction deposit(int accountId, long amount) {
        bank.getAccount(accountId).deposit(amount);
        return log.add(TransactionType.DEPOSIT, 0, accountId, amount, true, null);
    }

    public Transaction withdraw(int accountId, long amount) {
        try {
            bank.getAccount(accountId).withdraw(amount);
            return log.add(TransactionType.WITHDRAW, accountId, 0, amount, true, null);
        } catch (InsufficientFundsException e) {
            return log.add(TransactionType.WITHDRAW, accountId, 0, amount, false, e.getMessage());
        }
    }

    public Transaction transfer(int fromId, int toId, long amount) {
        if (fromId == toId) {
            throw new IllegalArgumentException("Нельзя перевести деньги на тот же счёт");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма перевода должна быть больше нуля");
        }
        Account from = bank.getAccount(fromId);
        Account to = bank.getAccount(toId);
        Account first = from.getId() < to.getId() ? from : to;
        Account second = first == from ? to : from;

        boolean success;
        String message = null;
        synchronized (first) {
            synchronized (second) {
                if (amount > Long.MAX_VALUE - to.getBalance()) {
                    success = false;
                    message = "Баланс счёта " + toId + " превысит максимальное значение";
                } else {
                    try {
                        from.withdraw(amount);
                        to.deposit(amount);
                        success = true;
                    } catch (InsufficientFundsException e) {
                        success = false;
                        message = e.getMessage();
                    }
                }
            }
        }
        return log.add(TransactionType.TRANSFER, fromId, toId, amount, success, message);
    }

    public long runRandomTransfers(int threads, int transfersPerThread, long maxAmount)
            throws InterruptedException {
        if (threads <= 0) {
            throw new IllegalArgumentException("Количество потоков должно быть больше нуля");
        }
        if (transfersPerThread <= 0) {
            throw new IllegalArgumentException("Количество переводов в потоке должно быть больше нуля");
        }
        if (maxAmount <= 0) {
            throw new IllegalArgumentException("Максимальная сумма перевода должна быть больше нуля");
        }

        List<Integer> ids = new ArrayList<>();
        for (Account account : bank.getAccounts()) {
            ids.add(account.getId());
        }
        if (ids.size() < 2) {
            throw new IllegalStateException("Для переводов нужно хотя бы два счёта");
        }

        long start = System.currentTimeMillis();
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        for (int i = 0; i < threads; i++) {
            pool.execute(new TransactionTask(this, ids, transfersPerThread, maxAmount));
        }
        pool.shutdown();
        try {
            if (!pool.awaitTermination(1, TimeUnit.HOURS)) {
                pool.shutdownNow();
                throw new IllegalStateException("Истекло время ожидания завершения переводов");
            }
        } catch (InterruptedException e) {
            pool.shutdownNow();
            throw e;
        }
        return System.currentTimeMillis() - start;
    }
}
