public class OperationResult {
    private boolean success;
    private String message;
    private String receipt;

    public OperationResult(boolean success, String message, String receipt) {
        this.success = success;
        this.message = message;
        this.receipt = receipt;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getReceipt() {
        return receipt;
    }
}
