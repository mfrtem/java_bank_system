package bank;

public class Account {
    private final int id;
    private long balance;

    public Account(int id, long initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Начальный баланс не может быть отрицательным");
        }
        this.id = id;
        this.balance = initialBalance;
    }

    public int getId() {
        return id;
    }

    public synchronized long getBalance() {
        return balance;
    }

    public synchronized void deposit(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма пополнения должна быть больше нуля");
        }
        if (amount > Long.MAX_VALUE - balance) {
            throw new IllegalArgumentException("Пополнение превысит максимальный баланс счёта");
        }
        balance += amount;
    }

    public synchronized boolean hasEnough(long amount) {
        return balance >= amount;
    }

    public synchronized void withdraw(long amount) throws InsufficientFundsException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма снятия должна быть больше нуля");
        }
        if (!hasEnough(amount)) {
            throw new InsufficientFundsException("На счёте " + id + " недостаточно средств: баланс "
                    + balance + ", нужно " + amount);
        }
        balance -= amount;
    }

    @Override
    public synchronized String toString() {
        return "Счёт " + id + ": " + balance;
    }
}
