import java.util.ArrayList;

public class ATMSystemService {
    private static final String DEFAULT_ADMIN_USER = "admin";
    private static final String DEFAULT_ADMIN_PIN = "9999";

    private ATM atm;
    private FileStorageService storageService;
    private ReceiptService receiptService;

    private String adminUsername;
    private String adminPin;
    private boolean adminLoggedIn;
    private Account loggedInCustomer;

    public ATMSystemService(ATM atm, FileStorageService storageService, ReceiptService receiptService) {
        this.atm = atm;
        this.storageService = storageService;
        this.receiptService = receiptService;
        this.adminUsername = DEFAULT_ADMIN_USER;
        this.adminPin = DEFAULT_ADMIN_PIN;
        this.adminLoggedIn = false;
        this.loggedInCustomer = null;

        loadOrSeedInitialData();
        if (this.storageService != null) {
            this.storageService.saveAll(this.atm, this.adminPin);
        }
    }

    private void loadOrSeedInitialData() {
        if (this.storageService != null) {
            this.adminPin = this.storageService.loadAll(this.atm, DEFAULT_ADMIN_PIN);
        }
        if (atm.getAccounts().isEmpty()) {
            atm.addAccount(new Account("1001", "Ahmed Hassan", "1234", 5000.0, true, 0));
            atm.addAccount(new Account("1002", "Mona Mahmoud", "5678", 8500.0, true, 0));
            atm.addAccount(new Account("1003", "Omar Khaled", "4321", 1200.0, false, 3));
        }
    }

    public ATM getAtm() {
        return atm;
    }

    public Account getLoggedInCustomer() {
        return loggedInCustomer;
    }

    public boolean isAdminLoggedIn() {
        return adminLoggedIn;
    }

    public void logout() {
        this.loggedInCustomer = null;
        this.adminLoggedIn = false;
    }

    private void persist() {
        if (storageService != null) {
            storageService.saveAll(atm, adminPin);
        }
    }

    // Authentication & User Authorization 

    public OperationResult authenticateAdmin(String username, String pin) {
        logout();
        if (username != null && username.trim().equals(adminUsername)
                && pin != null && pin.trim().equals(adminPin)) {
            adminLoggedIn = true;
            return new OperationResult(true, "Admin authenticated successfully.", null);
        }
        return new OperationResult(false, "Invalid admin username or PIN.", null);
    }

    public OperationResult changeAdminPin(String oldPin, String newPin) {
        if (!adminLoggedIn) {
            return new OperationResult(false, "Access Denied: Admin privileges required.", null);
        }
        if (oldPin == null || !adminPin.equals(oldPin.trim())) {
            return new OperationResult(false, "Incorrect current admin PIN.", null);
        }
        if (!Account.isValidPin(newPin)) {
            return new OperationResult(false, "New admin PIN must be exactly 4 digits.", null);
        }
        this.adminPin = newPin.trim();
        persist();
        return new OperationResult(true, "Admin PIN changed successfully.", null);
    }

    public Account findAccountByNumber(String accountNumber) {
        if (accountNumber == null) {
            return null;
        }
        String target = accountNumber.trim();
        ArrayList<Account> accounts = atm.getAccounts();
        for (int i = 0; i < accounts.size(); i++) {
            Account acc = accounts.get(i);
            if (acc.getAccountNumber().equalsIgnoreCase(target)) {
                return acc;
            }
        }
        return null;
    }

    public OperationResult authenticateCustomer(String accountNumber, String pin) {
        logout();
        Account acc = findAccountByNumber(accountNumber);
        if (acc == null) {
            return new OperationResult(false, "Account not found.", null);
        }

        if (!acc.isActive()) {
            return new OperationResult(false,
                    "Account is deactivated. Please contact the admin.", null);
        }

        if (pin == null || !acc.getPin().equals(pin.trim())) {
            acc.recordFailedAttempt();
            persist();
            if (!acc.isActive()) {
                return new OperationResult(false,
                        "Incorrect PIN. Account deactivated after 3 failed attempts.", null);
            }
            int remaining = Account.MAX_FAILED_ATTEMPTS - acc.getFailedLoginAttempts();
            return new OperationResult(false,
                    "Incorrect PIN. Remaining attempts: " + remaining, null);
        }

        acc.resetFailedAttempts();
        loggedInCustomer = acc;
        persist();
        return new OperationResult(true, "Welcome, " + acc.getHolderName() + "!", null);
    }

    //  2. ATM Operations Module (Customer) 

    public OperationResult withdraw(double amount) {
        if (loggedInCustomer == null) {
            return new OperationResult(false, "Unauthorized: Customer login required.", null);
        }
        Account acc = loggedInCustomer;
        String txId = atm.generateTransactionId();

        if (!acc.isActive()) {
            String reason = "Account is deactivated.";
            Transaction failed = new WithdrawalTransaction(txId, acc.getAccountNumber(),
                    (amount < 0 ? 0.0 : amount), acc.getBalance(), Transaction.STATUS_FAILED, reason);
            atm.addTransaction(failed);
            persist();
            return new OperationResult(false, reason, receiptService.buildReceipt(atm, failed, acc.getHolderName()));
        }

        if (amount <= 0) {
            String reason = "Withdrawal amount must be greater than zero.";
            Transaction failed = new WithdrawalTransaction(txId, acc.getAccountNumber(),
                    0.0, acc.getBalance(), Transaction.STATUS_FAILED, reason);
            atm.addTransaction(failed);
            persist();
            return new OperationResult(false, reason, receiptService.buildReceipt(atm, failed, acc.getHolderName()));
        }

        if (amount > atm.getWithdrawalLimit()) {
            String reason = "Amount exceeds ATM withdrawal limit ("
                    + String.format("%.2f", atm.getWithdrawalLimit()) + ").";
            Transaction failed = new WithdrawalTransaction(txId, acc.getAccountNumber(),
                    amount, acc.getBalance(), Transaction.STATUS_FAILED, reason);
            atm.addTransaction(failed);
            persist();
            return new OperationResult(false, reason, receiptService.buildReceipt(atm, failed, acc.getHolderName()));
        }

        if (amount > acc.getBalance()) {
            String reason = "Insufficient account balance.";
            Transaction failed = new WithdrawalTransaction(txId, acc.getAccountNumber(),
                    amount, acc.getBalance(), Transaction.STATUS_FAILED, reason);
            atm.addTransaction(failed);
            persist();
            return new OperationResult(false, reason, receiptService.buildReceipt(atm, failed, acc.getHolderName()));
        }

        if (!atm.hasEnoughCash(amount)) {
            String reason = "ATM does not have enough available cash.";
            Transaction failed = new WithdrawalTransaction(txId, acc.getAccountNumber(),
                    amount, acc.getBalance(), Transaction.STATUS_FAILED, reason);
            atm.addTransaction(failed);
            persist();
            return new OperationResult(false, reason, receiptService.buildReceipt(atm, failed, acc.getHolderName()));
        }

        acc.updateBalance(acc.getBalance() - amount);
        atm.deductCash(amount);

        Transaction success = new WithdrawalTransaction(txId, acc.getAccountNumber(),
                amount, acc.getBalance(), Transaction.STATUS_SUCCESS, "");
        atm.addTransaction(success);
        persist();

        String receipt = receiptService.buildReceipt(atm, success, acc.getHolderName());
        return new OperationResult(true,
                "Withdrawal successful. Dispensed: " + String.format("%.2f", amount), receipt);
    }

    public OperationResult deposit(double amount) {
        if (loggedInCustomer == null) {
            return new OperationResult(false, "Unauthorized: Customer login required.", null);
        }
        Account acc = loggedInCustomer;
        String txId = atm.generateTransactionId();

        if (!acc.isActive()) {
            String reason = "Account is deactivated.";
            Transaction failed = new DepositTransaction(txId, acc.getAccountNumber(),
                    (amount < 0 ? 0.0 : amount), acc.getBalance(), Transaction.STATUS_FAILED, reason);
            atm.addTransaction(failed);
            persist();
            return new OperationResult(false, reason, receiptService.buildReceipt(atm, failed, acc.getHolderName()));
        }

        if (amount <= 0) {
            String reason = "Deposit amount must be greater than zero.";
            Transaction failed = new DepositTransaction(txId, acc.getAccountNumber(),
                    0.0, acc.getBalance(), Transaction.STATUS_FAILED, reason);
            atm.addTransaction(failed);
            persist();
            return new OperationResult(false, reason, receiptService.buildReceipt(atm, failed, acc.getHolderName()));
        }

        acc.updateBalance(acc.getBalance() + amount);
        atm.addCash(amount);

        Transaction success = new DepositTransaction(txId, acc.getAccountNumber(),
                amount, acc.getBalance(), Transaction.STATUS_SUCCESS, "");
        atm.addTransaction(success);
        persist();

        String receipt = receiptService.buildReceipt(atm, success, acc.getHolderName());
        return new OperationResult(true,
                "Deposit successful. Added: " + String.format("%.2f", amount), receipt);
    }

    public OperationResult inquireBalance() {
        if (loggedInCustomer == null) {
            return new OperationResult(false, "Unauthorized: Customer login required.", null);
        }
        Account acc = loggedInCustomer;
        String txId = atm.generateTransactionId();

        Transaction inquiryTx = new BalanceInquiryTransaction(txId, acc.getAccountNumber(),
                acc.getBalance(), Transaction.STATUS_SUCCESS, "");
        atm.addTransaction(inquiryTx);
        persist();

        String msg = "Current Balance: " + String.format("%.2f", acc.getBalance());
        String receipt = receiptService.buildReceipt(atm, inquiryTx, acc.getHolderName());
        return new OperationResult(true, msg, receipt);
    }

    public OperationResult changeCustomerPin(String oldPin, String newPin) {
        if (loggedInCustomer == null) {
            return new OperationResult(false, "Unauthorized: Customer login required.", null);
        }
        Account acc = loggedInCustomer;
        if (oldPin == null || !acc.getPin().equals(oldPin.trim())) {
            return new OperationResult(false, "Incorrect current PIN.", null);
        }
        if (!Account.isValidPin(newPin)) {
            return new OperationResult(false, "New PIN must be exactly 4 digits.", null);
        }
        acc.setPin(newPin.trim());
        persist();
        return new OperationResult(true, "PIN changed successfully.", null);
    }

    // 3. Transaction Module (History) 

    public ArrayList<Transaction> getLoggedInCustomerTransactions() {
        ArrayList<Transaction> result = new ArrayList<Transaction>();
        if (loggedInCustomer == null) {
            return result;
        }
        ArrayList<Transaction> all = atm.getTransactionsNewestFirst();
        for (int i = 0; i < all.size(); i++) {
            Transaction tx = all.get(i);
            if (tx.getAccountNumber().equalsIgnoreCase(loggedInCustomer.getAccountNumber())) {
                result.add(tx);
            }
        }
        return result;
    }

    //  1. Administrative Module (Admin Only) 

    public OperationResult addCustomerAccount(String accountNumber, String holderName,
                                              String pin, double initialBalance) {
        if (!adminLoggedIn) {
            return new OperationResult(false, "Access Denied: Admin privileges required.", null);
        }
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            return new OperationResult(false, "Account number is required.", null);
        }
        if (findAccountByNumber(accountNumber) != null) {
            return new OperationResult(false, "Account number already exists.", null);
        }
        if (holderName == null || holderName.trim().isEmpty()) {
            return new OperationResult(false, "Account holder name is required.", null);
        }
        if (!Account.isValidPin(pin)) {
            return new OperationResult(false, "PIN must be exactly 4 digits.", null);
        }
        if (initialBalance < 0) {
            return new OperationResult(false, "Initial balance cannot be negative.", null);
        }

        Account created = new Account(accountNumber.trim(), holderName.trim(), pin.trim(), initialBalance);
        atm.addAccount(created);
        persist();
        return new OperationResult(true, "Customer account created successfully.", null);
    }

    public OperationResult updateCustomerAccount(String accountNumber, String newHolderName,
                                                 boolean updateBalanceFlag, double newBalance) {
        if (!adminLoggedIn) {
            return new OperationResult(false, "Access Denied: Admin privileges required.", null);
        }
        Account acc = findAccountByNumber(accountNumber);
        if (acc == null) {
            return new OperationResult(false, "Account not found.", null);
        }
        if (newHolderName != null && !newHolderName.trim().isEmpty()) {
            acc.setHolderName(newHolderName.trim());
        }
        if (updateBalanceFlag) {
            if (!acc.updateBalance(newBalance)) {
                return new OperationResult(false, "Balance cannot be negative.", null);
            }
        }
        persist();
        return new OperationResult(true, "Account updated successfully.", null);
    }

    public OperationResult deleteCustomerAccount(String accountNumber) {
        if (!adminLoggedIn) {
            return new OperationResult(false, "Access Denied: Admin privileges required.", null);
        }
        Account acc = findAccountByNumber(accountNumber);
        if (acc == null) {
            return new OperationResult(false, "Account not found.", null);
        }
        atm.getAccounts().remove(acc);
        persist();
        return new OperationResult(true, "Account deleted successfully.", null);
    }

    public ArrayList<Account> getAllAccountsForAdmin() {
        if (!adminLoggedIn) {
            return new ArrayList<Account>();
        }
        return new ArrayList<Account>(atm.getAccounts());
    }

    public ArrayList<Account> searchAccountsForAdmin(String keyword) {
        ArrayList<Account> matches = new ArrayList<Account>();
        if (!adminLoggedIn || keyword == null) {
            return matches;
        }
        String q = keyword.trim().toLowerCase();
        ArrayList<Account> all = atm.getAccounts();
        for (int i = 0; i < all.size(); i++) {
            Account acc = all.get(i);
            if (acc.getAccountNumber().toLowerCase().contains(q)
                    || acc.getHolderName().toLowerCase().contains(q)) {
                matches.add(acc);
            }
        }
        return matches;
    }

    public OperationResult setAccountActiveStatus(String accountNumber, boolean active) {
        if (!adminLoggedIn) {
            return new OperationResult(false, "Access Denied: Admin privileges required.", null);
        }
        Account acc = findAccountByNumber(accountNumber);
        if (acc == null) {
            return new OperationResult(false, "Account not found.", null);
        }
        acc.setActive(active);
        persist();
        return new OperationResult(true,
                active ? "Account activated successfully." : "Account deactivated successfully.", null);
    }

    public OperationResult adminResetCustomerPin(String accountNumber, String newPin) {
        if (!adminLoggedIn) {
            return new OperationResult(false, "Access Denied: Admin privileges required.", null);
        }
        Account acc = findAccountByNumber(accountNumber);
        if (acc == null) {
            return new OperationResult(false, "Account not found.", null);
        }
        if (!Account.isValidPin(newPin)) {
            return new OperationResult(false, "New PIN must be exactly 4 digits.", null);
        }
        acc.setPin(newPin.trim());
        acc.resetFailedAttempts();
        persist();
        return new OperationResult(true, "PIN reset successfully.", null);
    }

    public ArrayList<Transaction> getAllTransactionsForAdmin() {
        if (!adminLoggedIn) {
            return new ArrayList<Transaction>();
        }
        return atm.getTransactionsNewestFirst();
    }

    public OperationResult refillAtmCash(double amount) {
        if (!adminLoggedIn) {
            return new OperationResult(false, "Access Denied: Admin privileges required.", null);
        }
        if (!atm.addCash(amount)) {
            return new OperationResult(false, "Refill amount must be greater than zero.", null);
        }
        persist();
        return new OperationResult(true,
                "ATM cash refilled. New available cash: " + String.format("%.2f", atm.getAvailableCash()), null);
    }

    public OperationResult updateWithdrawalLimit(double newLimit) {
        if (!adminLoggedIn) {
            return new OperationResult(false, "Access Denied: Admin privileges required.", null);
        }
        if (!atm.setWithdrawalLimit(newLimit)) {
            return new OperationResult(false, "Withdrawal limit must be greater than zero.", null);
        }
        persist();
        return new OperationResult(true,
                "Withdrawal limit updated to: " + String.format("%.2f", atm.getWithdrawalLimit()), null);
    }
}
