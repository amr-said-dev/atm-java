public class BalanceInquiryTransaction extends Transaction {

    public BalanceInquiryTransaction(String transactionId, String accountNumber,
                                     double balanceAfter, String status, String failureReason) {
        super(transactionId, accountNumber, Transaction.TYPE_BALANCE_INQUIRY, 0.0,
                balanceAfter, status, failureReason);
    }

    public BalanceInquiryTransaction(String transactionId, String accountNumber,
                                     String timestamp, double balanceAfter,
                                     String status, String failureReason) {
        super(transactionId, accountNumber, Transaction.TYPE_BALANCE_INQUIRY, 0.0,
                timestamp, balanceAfter, status, failureReason);
    }

    @Override
    public String getOperationSummary() {
        return "Balance Inquiry";
    }
}
