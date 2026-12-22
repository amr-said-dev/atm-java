public class ReceiptService {

    public String buildReceipt(ATM atm, Transaction transaction, String holderName) {
        if (transaction == null) {
            return "Error: No transaction data available to generate receipt.";
        }

        String atmId = (atm != null) ? atm.getAtmId() : "ATM-01";
        String owner = (holderName != null && !holderName.trim().isEmpty()) ? holderName.trim() : "N/A";

        String receipt = "==========================================\n"
                + "               ATM RECEIPT                \n"
                + "==========================================\n"
                + "ATM ID            : " + atmId + "\n"
                + "Transaction ID    : " + transaction.getTransactionId() + "\n"
                + "Date & Time       : " + transaction.getTimestamp() + "\n"
                + "Account Holder    : " + owner + "\n"
                + "Account Number    : " + transaction.getAccountNumber() + "\n"
                + "Operation         : " + transaction.getOperationSummary()
                + " (" + transaction.getType() + ")\n"
                + "Amount            : " + String.format("%.2f", transaction.getAmount()) + "\n"
                + "Status            : " + transaction.getStatus() + "\n";

        if (Transaction.STATUS_FAILED.equals(transaction.getStatus())
                && transaction.getFailureReason() != null
                && !transaction.getFailureReason().isEmpty()) {
            receipt += "Reason            : " + transaction.getFailureReason() + "\n";
        }

        receipt += "Remaining Balance : " + String.format("%.2f", transaction.getBalanceAfter()) + "\n"
                + "==========================================\n";
        return receipt;
    }

    public void printReceipt(ATM atm, Transaction transaction, String holderName) {
        System.out.println(buildReceipt(atm, transaction, holderName));
    }
}
