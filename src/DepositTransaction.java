public class DepositTransaction extends Transaction {

    public DepositTransaction(String transactionId, String accountNumber, double amount,
                              double balanceAfter, String status, String failureReason) {
        super(transactionId, accountNumber, Transaction.TYPE_DEPOSIT, amount,
                balanceAfter, status, failureReason);
    }

    public DepositTransaction(String transactionId, String accountNumber, double amount,
                              String timestamp, double balanceAfter,
                              String status, String failureReason) {
        super(transactionId, accountNumber, Transaction.TYPE_DEPOSIT, amount,
                timestamp, balanceAfter, status, failureReason);
    }

    @Override
    public String getOperationSummary() {
        return "Cash Deposit";
    }
}
