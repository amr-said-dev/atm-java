public class WithdrawalTransaction extends Transaction {

    public WithdrawalTransaction(String transactionId, String accountNumber, double amount,
                                 double balanceAfter, String status, String failureReason) {
        super(transactionId, accountNumber, Transaction.TYPE_WITHDRAWAL, amount,
                balanceAfter, status, failureReason);
    }

    public WithdrawalTransaction(String transactionId, String accountNumber, double amount,
                                 String timestamp, double balanceAfter,
                                 String status, String failureReason) {
        super(transactionId, accountNumber, Transaction.TYPE_WITHDRAWAL, amount,
                timestamp, balanceAfter, status, failureReason);
    }

    @Override
    public String getOperationSummary() {
        return "Cash Withdrawal";
    }
}
