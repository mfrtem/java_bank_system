package bank;

import java.io.IOException;
import java.math.BigInteger;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final Bank bank = new Bank();
    private static final TransactionLog log = new TransactionLog();
    private static final TransferService service = new TransferService(bank, log);

    public static void main(String[] args) {
        System.out.println("Банковская система");

        while (true) {
            System.out.println();
            System.out.println("1 - Открыть счета");
            System.out.println("2 - Показать счета");
            System.out.println("3 - Пополнить счёт");
            System.out.println("4 - Снять деньги");
            System.out.println("5 - Перевести между счетами");
            System.out.println("6 - Запустить случайные переводы в нескольких потоках");
            System.out.println("7 - Журнал транзакций");
            System.out.println("8 - Статистика");
            System.out.println("9 - Сохранить журнал в файл");
            System.out.println("0 - Выход");
            System.out.print("Выберите пункт: ");
            String choice = sc.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        openAccounts();
                        break;
                    case "2":
                        showAccounts();
                        break;
                    case "3":
                        System.out.println(service.deposit(readInt("Номер счёта: ", 1, Integer.MAX_VALUE),
                                readLong("Сумма: ", 1)));
                        break;
                    case "4":
                        System.out.println(service.withdraw(readInt("Номер счёта: ", 1, Integer.MAX_VALUE),
                                readLong("Сумма: ", 1)));
                        break;
                    case "5":
                        System.out.println(service.transfer(readInt("Со счёта: ", 1, Integer.MAX_VALUE),
                                readInt("На счёт: ", 1, Integer.MAX_VALUE), readLong("Сумма: ", 1)));
                        break;
                    case "6":
                        runSimulation();
                        break;
                    case "7":
                        showLog();
                        break;
                    case "8":
                        System.out.println(new Statistics(log.getAll()).report());
                        break;
                    case "9":
                        saveLog();
                        break;
                    case "0":
                        System.out.println("До свидания!");
                        return;
                    default:
                        System.out.println("Нет такого пункта");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private static void openAccounts() {
        int count = readInt("Сколько счетов открыть (1-1000): ", 1, 1000);
        long balance = readLong("Начальный баланс каждого счёта: ", 0);
        for (int i = 0; i < count; i++) {
            Account account = bank.createAccount(balance);
            if (count <= 10) {
                System.out.println("Открыт " + account);
            }
        }
        System.out.println("Открыто счетов: " + count + ", всего в банке: " + bank.getAccountCount());
    }

    private static void showAccounts() {
        if (bank.getAccountCount() == 0) {
            System.out.println("Счетов пока нет");
            return;
        }
        for (Account account : bank.getAccounts()) {
            System.out.println(account);
        }
        System.out.println("Всего денег в банке: " + bank.getTotalBalance());
    }

    private static void runSimulation() {
        int threads = readInt("Количество потоков (1-50): ", 1, 50);
        int perThread = readInt("Переводов в каждом потоке (1-20000): ", 1, 20000);
        long maxAmount = readLong("Максимальная сумма перевода: ", 1);

        BigInteger totalBefore = bank.getTotalBalance();
        int logSizeBefore = log.size();
        long millis;
        try {
            millis = service.runRandomTransfers(threads, perThread, maxAmount);
        } catch (InterruptedException e) {
            System.out.println("Переводы прерваны");
            return;
        }
        BigInteger totalAfter = bank.getTotalBalance();

        boolean negative = false;
        for (Account account : bank.getAccounts()) {
            if (account.getBalance() < 0) {
                negative = true;
            }
        }

        System.out.println(new Statistics(log.getAfter(logSizeBefore)).report());
        System.out.println("Время выполнения: " + millis + " мс");
        System.out.println("Сумма в банке до: " + totalBefore + ", после: " + totalAfter);
        System.out.println("Общая сумма сохранилась: " + (totalBefore.equals(totalAfter) ? "да" : "НЕТ"));
        System.out.println("Отрицательные балансы: " + (negative ? "ЕСТЬ" : "нет"));
    }

    private static void showLog() {
        if (log.size() == 0) {
            System.out.println("Журнал пуст");
            return;
        }
        int count = readInt("Сколько последних записей показать: ", 1, Integer.MAX_VALUE);
        for (Transaction transaction : log.getLast(count)) {
            System.out.println(transaction);
        }
        System.out.println("Всего записей в журнале: " + log.size());
    }

    private static void saveLog() {
        System.out.print("Имя файла (Enter - transactions.log): ");
        String fileName = sc.nextLine().trim();
        if (fileName.isEmpty()) {
            fileName = "transactions.log";
        }
        try {
            log.saveToFile(fileName);
            System.out.println("Журнал сохранён в " + fileName + ", записей: " + log.size());
        } catch (IOException e) {
            System.out.println("Не удалось сохранить журнал: " + e.getMessage());
        }
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int n = Integer.parseInt(sc.nextLine().trim());
                if (n >= min && n <= max) {
                    return n;
                }
            } catch (NumberFormatException e) {
            }
            System.out.println("Введите целое число от " + min + " до " + max);
        }
    }

    private static long readLong(String prompt, long min) {
        while (true) {
            System.out.print(prompt);
            try {
                long n = Long.parseLong(sc.nextLine().trim());
                if (n >= min) {
                    return n;
                }
            } catch (NumberFormatException e) {
            }
            System.out.println("Введите целое число не меньше " + min);
        }
    }
}
