import java.text.SimpleDateFormat;
import java.util.Date;

public abstract class Transaction {
    public static final String TYPE_WITHDRAWAL = "WITHDRAWAL";
    public static final String TYPE_DEPOSIT = "DEPOSIT";
    public static final String TYPE_BALANCE_INQUIRY = "BALANCE_INQUIRY";

    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_FAILED = "FAILED";

    private String transactionId;
    private String accountNumber;
    private String type;
    private double amount;
    private String timestamp;
    private double balanceAfter;
    private String status;
    private String failureReason;

    public Transaction(String transactionId, String accountNumber, String type,
                       double amount, double balanceAfter, String status,
                       String failureReason) {
        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.timestamp = getCurrentFormattedDate();
        this.balanceAfter = balanceAfter;
        this.status = status;
        this.failureReason = (failureReason == null) ? "" : failureReason;
    }

    public Transaction(String transactionId, String accountNumber, String type,
                       double amount, String timestamp, double balanceAfter,
                       String status, String failureReason) {
        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.timestamp = (timestamp == null || timestamp.trim().isEmpty())
                ? getCurrentFormattedDate() : timestamp.trim();
        this.balanceAfter = balanceAfter;
        this.status = status;
        this.failureReason = (failureReason == null) ? "" : failureReason;
    }

    public static String getCurrentFormattedDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(new Date());
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public double getBalanceAfter() {
        return balanceAfter;
    }

    public String getStatus() {
        return status;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public abstract String getOperationSummary();

    @Override
    public String toString() {
        String text = "[" + transactionId + "] " + timestamp
                + " | Acc: " + accountNumber
                + " | " + getOperationSummary()
                + " | Amount: " + String.format("%.2f", amount)
                + " | Balance After: " + String.format("%.2f", balanceAfter)
                + " | Status: " + status;
        if (STATUS_FAILED.equals(status) && failureReason != null && !failureReason.isEmpty()) {
            text += " | Reason: " + failureReason;
        }
        return text;
    }
}
