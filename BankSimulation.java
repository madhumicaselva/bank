import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class BankSimulation {

    // Key simulation constants
    public static final int INITIAL_BALANCE = 1000;
    public static final int NUM_THREADS = 4;
    public static final int DELAY_MS = 200;

    public static void main(String[] args) {
        BankAccount account = new BankAccount(INITIAL_BALANCE);
        ExecutorService executor = Executors.newFixedThreadPool(NUM_THREADS);

        System.out.println("Starting Bank Simulation | Initial Balance: Rs" + account.getBalance());
        System.out.println("------------------------------------------------------------");

        // DEMO: Adjust transaction amounts below during a live demo
        executor.submit(new TransactionTask(account, "Madhu", "WITHDRAW", 500));
        executor.submit(new TransactionTask(account, "Lakshya", "WITHDRAW", 400));
        executor.submit(new TransactionTask(account, "Adithi", "WITHDRAW", 500));
        executor.submit(new TransactionTask(account, "Harshil", "DEPOSIT", 200));

        executor.shutdown();
        try {
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }

        System.out.println("------------------------------------------------------------");
        System.out.println("Final Balance: " + account.getBalance());
        System.out.println("Total Successful Transactions: " + account.getTransactionCount());
    }
}

class BankAccount {

    private int balance;
    private int transactionCount = 0;

    public BankAccount(int initialBalance) {
        this.balance = initialBalance;
    }

    // DEMO: Remove 'synchronized' below to demonstrate a race condition
    public synchronized void withdraw(String user, int amount) {
        if (balance >= amount) {
            int currentBalance = balance;
            try {
                Thread.sleep(BankSimulation.DELAY_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("[INTERRUPTED] " + user + " withdrawal was interrupted.");
                return;
            }
            balance = currentBalance - amount;
            transactionCount++;
            System.out.println("[SUCCESS] [" + Thread.currentThread().getName() + "] Withdrew " + amount
                    + " | New Balance: " + balance
                    + " | Tx #" + transactionCount);
        } else {
            System.out.println("[FAILED]  [" + Thread.currentThread().getName() + "] Tried to withdraw " + amount
                    + " | Insufficient funds (Balance: " + balance + ")");
        }
    }

    // DEMO: Remove 'synchronized' below to demonstrate a race condition
    public synchronized void deposit(String user, int amount) {
        int currentBalance = balance;
        try {
            Thread.sleep(BankSimulation.DELAY_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[INTERRUPTED] " + user + " deposit was interrupted.");
            return;
        }
        balance = currentBalance + amount;
        transactionCount++;
        System.out.println("[SUCCESS] [" + Thread.currentThread().getName() + "] Deposited " + amount
                + " | New Balance: " + balance
                + " | Tx #" + transactionCount);
    }

    public int getBalance() {
        return balance;
    }

    public int getTransactionCount() {
        return transactionCount;
    }
}

class TransactionTask implements Runnable {

    private final BankAccount account;
    private final String user;
    private final String type;
    private final int amount;

    public TransactionTask(BankAccount account, String user, String type, int amount) {
        this.account = account;
        this.user = user;
        this.type = type;
        this.amount = amount;
    }

    @Override
    public void run() {
        Thread.currentThread().setName(user);
        if ("DEPOSIT".equalsIgnoreCase(type)) {
            account.deposit(user, amount);
        } else {
            account.withdraw(user, amount);
        }
    }
}
