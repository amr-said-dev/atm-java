public class Account {
    public static final int MAX_FAILED_ATTEMPTS = 3;

    private String accountNumber;
    private String holderName;
    private String pin;
    private double balance;
    private boolean active;
    private int failedLoginAttempts;

    public Account(String accountNumber, String holderName, String pin, double initialBalance) {
        this(accountNumber, holderName, pin, initialBalance, true, 0);
    }

    public Account(String accountNumber, String holderName, String pin, double initialBalance,
                   boolean active, int failedLoginAttempts) {
        this.accountNumber = accountNumber.trim();
        this.holderName = holderName.trim();
        this.pin = pin.trim();
        this.balance = (initialBalance < 0) ? 0.0 : initialBalance;
        this.active = active;
        this.failedLoginAttempts = (failedLoginAttempts < 0) ? 0 : failedLoginAttempts;
    }

    public static boolean isValidPin(String pin) {
        if (pin == null || pin.length() != 4) {
            return false;
        }
        for (int i = 0; i < pin.length(); i++) {
            if (!Character.isDigit(pin.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        if (accountNumber != null && !accountNumber.trim().isEmpty()) {
            this.accountNumber = accountNumber.trim();
        }
    }

    public String getHolderName() {
        return holderName;
    }

    public void setHolderName(String holderName) {
        if (holderName != null && !holderName.trim().isEmpty()) {
            this.holderName = holderName.trim();
        }
    }

    public String getPin() {
        return pin;
    }

    public boolean setPin(String newPin) {
        if (!isValidPin(newPin)) {
            return false;
        }
        this.pin = newPin;
        return true;
    }

    public double getBalance() {
        return balance;
    }

    public boolean updateBalance(double newBalance) {
        if (newBalance < 0) {
            return false;
        }
        this.balance = newBalance;
        return true;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
        if (active) {
            this.failedLoginAttempts = 0;
        }
    }

    public int getFailedLoginAttempts() {
        return failedLoginAttempts;
    }

    public void recordFailedAttempt() {
        this.failedLoginAttempts++;
        if (this.failedLoginAttempts >= MAX_FAILED_ATTEMPTS) {
            this.active = false;
        }
    }

    public void resetFailedAttempts() {
        this.failedLoginAttempts = 0;
    }

    @Override
    public String toString() {
        return "Acc: " + accountNumber
                + " | Holder: " + holderName
                + " | Balance: " + String.format("%.2f", balance)
                + " | Status: " + (active ? "Active" : "Deactivated")
                + " | Failed Attempts: " + failedLoginAttempts;
    }
}
