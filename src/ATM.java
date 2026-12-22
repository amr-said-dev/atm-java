import java.util.ArrayList;

public class ATM {
    private String atmId;
    private double availableCash;
    private double withdrawalLimit;
    private int transactionSequence;
    private ArrayList<Account> accounts;
    private ArrayList<Transaction> transactions;

    public ATM(String atmId, double initialCash, double withdrawalLimit) {
        this(atmId, initialCash, withdrawalLimit, 1000);
    }

    public ATM(String atmId, double initialCash, double withdrawalLimit, int transactionSequence) {
        this.atmId = (atmId == null || atmId.trim().isEmpty()) ? "ATM-01" : atmId.trim();
        this.availableCash = (initialCash < 0) ? 0.0 : initialCash;
        this.withdrawalLimit = (withdrawalLimit <= 0) ? 5000.0 : withdrawalLimit;
        this.transactionSequence = (transactionSequence < 1000) ? 1000 : transactionSequence;
        this.accounts = new ArrayList<Account>();
        this.transactions = new ArrayList<Transaction>();
    }

    public String getAtmId() {
        return atmId;
    }

    public void setAtmId(String atmId) {
        if (atmId != null && !atmId.trim().isEmpty()) {
            this.atmId = atmId.trim();
        }
    }

    public double getAvailableCash() {
        return availableCash;
    }

    public boolean setAvailableCash(double cash) {
        if (cash < 0) {
            return false;
        }
        this.availableCash = cash;
        return true;
    }

    public double getWithdrawalLimit() {
        return withdrawalLimit;
    }

    public boolean setWithdrawalLimit(double withdrawalLimit) {
        if (withdrawalLimit <= 0) {
            return false;
        }
        this.withdrawalLimit = withdrawalLimit;
        return true;
    }

    public int getTransactionSequence() {
        return transactionSequence;
    }

    public void setTransactionSequence(int transactionSequence) {
        if (transactionSequence >= 1000) {
            this.transactionSequence = transactionSequence;
        }
    }

    public String generateTransactionId() {
        transactionSequence++;
        return "TXN-" + transactionSequence;
    }

    public ArrayList<Account> getAccounts() {
        return accounts;
    }

    public ArrayList<Transaction> getTransactions() {
        return transactions;
    }

    public boolean hasEnoughCash(double amount) {
        return amount > 0 && amount <= this.availableCash;
    }

    public boolean deductCash(double amount) {
        if (!hasEnoughCash(amount)) {
            return false;
        }
        this.availableCash -= amount;
        return true;
    }

    public boolean addCash(double amount) {
        if (amount <= 0) {
            return false;
        }
        this.availableCash += amount;
        return true;
    }

    public void addAccount(Account account) {
        if (account != null) {
            this.accounts.add(account);
        }
    }

    public void addTransaction(Transaction transaction) {
        if (transaction != null) {
            this.transactions.add(transaction);
        }
    }

    public ArrayList<Transaction> getTransactionsNewestFirst() {
        ArrayList<Transaction> reversed = new ArrayList<Transaction>();
        for (int i = transactions.size() - 1; i >= 0; i--) {
            reversed.add(transactions.get(i));
        }
        return reversed;
    }
}
