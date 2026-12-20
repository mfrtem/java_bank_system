package bank;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class Bank {
    private final Map<Integer, Account> accounts = new ConcurrentHashMap<>();
    private final AtomicInteger nextId = new AtomicInteger(1);

    public Bank() {
    }

    public Account createAccount(long initialBalance) {
        Account account = new Account(nextId.getAndIncrement(), initialBalance);
        accounts.put(account.getId(), account);
        return account;
    }

    public Account getAccount(int id) {
        Account account = accounts.get(id);
        if (account == null) {
            throw new IllegalArgumentException("Счёт " + id + " не найден");
        }
        return account;
    }

    public void deposit(int id, long amount) {
        getAccount(id).deposit(amount);
    }

    public void withdraw(int id, long amount) throws InsufficientFundsException {
        getAccount(id).withdraw(amount);
    }

    public List<Account> getAccounts() {
        List<Account> list = new ArrayList<>(accounts.values());
        list.sort(Comparator.comparingInt(Account::getId));
        return list;
    }

    public int getAccountCount() {
        return accounts.size();
    }

    public BigInteger getTotalBalance() {
        return accounts.values().stream()
                .map(account -> BigInteger.valueOf(account.getBalance()))
                .reduce(BigInteger.ZERO, BigInteger::add);
    }
}
