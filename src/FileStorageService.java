import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class FileStorageService {
    private File dataDir;
    private File atmConfigFile;
    private File accountsFile;
    private File transactionsFile;

    public FileStorageService() {
        this("atm_data");
    }

    public FileStorageService(String directoryName) {
        this.dataDir = new File(directoryName);
        this.atmConfigFile = new File(dataDir, "atm_config.txt");
        this.accountsFile = new File(dataDir, "accounts.txt");
        this.transactionsFile = new File(dataDir, "transactions.txt");
    }

    public void ensureStorageExists() {
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
    }

    public void saveAll(ATM atm, String adminPin) {
        if (atm == null) {
            return;
        }
        ensureStorageExists();
        saveAtmConfig(atm, adminPin);
        saveAccounts(atm);
        saveTransactions(atm);
    }

    public String loadAll(ATM atm, String defaultAdminPin) {
        if (atm == null) {
            return defaultAdminPin;
        }
        ensureStorageExists();
        String loadedAdminPin = loadAtmConfig(atm, defaultAdminPin);
        loadAccounts(atm);
        loadTransactions(atm);
        return loadedAdminPin;
    }

    private void saveAtmConfig(ATM atm, String adminPin) {
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(atmConfigFile, false));
            String safeAdminPin = (adminPin != null && Account.isValidPin(adminPin)) ? adminPin : "9999";
            String line = clean(atm.getAtmId()) + ";"
                    + atm.getAvailableCash() + ";"
                    + atm.getWithdrawalLimit() + ";"
                    + atm.getTransactionSequence() + ";"
                    + safeAdminPin;
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Error saving ATM config: " + e.getMessage());
        } finally {
            closeWriter(writer);
        }
    }

    private String loadAtmConfig(ATM atm, String defaultAdminPin) {
        if (!atmConfigFile.exists()) {
            return defaultAdminPin;
        }
        BufferedReader reader = null;
        String adminPin = defaultAdminPin;
        try {
            reader = new BufferedReader(new FileReader(atmConfigFile));
            String line = reader.readLine();
            if (line != null && !line.trim().isEmpty()) {
                String[] parts = line.split(";");
                if (parts.length >= 4) {
                    atm.setAtmId(parts[0].trim());
                    atm.setAvailableCash(Double.parseDouble(parts[1].trim()));
                    atm.setWithdrawalLimit(Double.parseDouble(parts[2].trim()));
                    atm.setTransactionSequence(Integer.parseInt(parts[3].trim()));
                }
                if (parts.length >= 5 && Account.isValidPin(parts[4].trim())) {
                    adminPin = parts[4].trim();
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading ATM config: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Invalid number in ATM config: " + e.getMessage());
        } finally {
            closeReader(reader);
        }
        return adminPin;
    }

    private void saveAccounts(ATM atm) {
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(accountsFile, false));
            ArrayList<Account> accounts = atm.getAccounts();
            for (int i = 0; i < accounts.size(); i++) {
                Account acc = accounts.get(i);
                String line = clean(acc.getAccountNumber()) + ";"
                        + clean(acc.getHolderName()) + ";"
                        + clean(acc.getPin()) + ";"
                        + acc.getBalance() + ";"
                        + acc.isActive() + ";"
                        + acc.getFailedLoginAttempts();
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving accounts: " + e.getMessage());
        } finally {
            closeWriter(writer);
        }
    }

    private void loadAccounts(ATM atm) {
        atm.getAccounts().clear();
        if (!accountsFile.exists()) {
            return;
        }
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(accountsFile));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(";");
                if (parts.length >= 6) {
                    String accNum = parts[0].trim();
                    String name = parts[1].trim();
                    String pin = parts[2].trim();
                    double balance = Double.parseDouble(parts[3].trim());
                    boolean active = Boolean.parseBoolean(parts[4].trim());
                    int failedAttempts = Integer.parseInt(parts[5].trim());
                    atm.addAccount(new Account(accNum, name, pin, balance, active, failedAttempts));
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading accounts: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Invalid number in accounts file: " + e.getMessage());
        } finally {
            closeReader(reader);
        }
    }

    private void saveTransactions(ATM atm) {
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(transactionsFile, false));
            ArrayList<Transaction> transactions = atm.getTransactions();
            for (int i = 0; i < transactions.size(); i++) {
                Transaction tx = transactions.get(i);
                String reason = (tx.getFailureReason() == null || tx.getFailureReason().isEmpty())
                        ? "NONE" : clean(tx.getFailureReason());
                String line = clean(tx.getTransactionId()) + ";"
                        + clean(tx.getAccountNumber()) + ";"
                        + clean(tx.getType()) + ";"
                        + tx.getAmount() + ";"
                        + clean(tx.getTimestamp()) + ";"
                        + tx.getBalanceAfter() + ";"
                        + clean(tx.getStatus()) + ";"
                        + reason;
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving transactions: " + e.getMessage());
        } finally {
            closeWriter(writer);
        }
    }

    private void loadTransactions(ATM atm) {
        atm.getTransactions().clear();
        if (!transactionsFile.exists()) {
            return;
        }
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(transactionsFile));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(";");
                if (parts.length >= 8) {
                    String txId = parts[0].trim();
                    String accNum = parts[1].trim();
                    String type = parts[2].trim();
                    double amount = Double.parseDouble(parts[3].trim());
                    String timestamp = parts[4].trim();
                    double balanceAfter = Double.parseDouble(parts[5].trim());
                    String status = parts[6].trim();
                    String reason = parts[7].trim();
                    if ("NONE".equals(reason)) {
                        reason = "";
                    }

                    Transaction tx;
                    if (Transaction.TYPE_WITHDRAWAL.equals(type)) {
                        tx = new WithdrawalTransaction(txId, accNum, amount, timestamp, balanceAfter, status, reason);
                    } else if (Transaction.TYPE_DEPOSIT.equals(type)) {
                        tx = new DepositTransaction(txId, accNum, amount, timestamp, balanceAfter, status, reason);
                    } else {
                        tx = new BalanceInquiryTransaction(txId, accNum, timestamp, balanceAfter, status, reason);
                    }
                    atm.addTransaction(tx);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading transactions: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Invalid number in transactions file: " + e.getMessage());
        } finally {
            closeReader(reader);
        }
    }

    private String clean(String value) {
        if (value == null) {
            return "";
        }
        return value.replace(";", ",").replace("\n", " ").trim();
    }

    private void closeWriter(BufferedWriter writer) {
        if (writer != null) {
            try {
                writer.close();
            } catch (IOException e) {
                System.out.println("Error closing writer: " + e.getMessage());
            }
        }
    }

    private void closeReader(BufferedReader reader) {
        if (reader != null) {
            try {
                reader.close();
            } catch (IOException e) {
                System.out.println("Error closing reader: " + e.getMessage());
            }
        }
    }
}
