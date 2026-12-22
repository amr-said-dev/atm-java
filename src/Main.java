import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        ATM atm = new ATM("ATM-01", 50000.0, 5000.0);
        FileStorageService storage = new FileStorageService("atm_data");
        ReceiptService receiptService = new ReceiptService();
        final ATMSystemService system = new ATMSystemService(atm, storage, receiptService);

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                ATMGuiFrame frame = new ATMGuiFrame(system);
                frame.setVisible(true);
            }
        });
    }
}
