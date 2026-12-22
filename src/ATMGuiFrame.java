import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

public class ATMGuiFrame extends JFrame {
    private static final String CARD_LOGIN = "LOGIN";
    private static final String CARD_CUSTOMER = "CUSTOMER";
    private static final String CARD_ADMIN = "ADMIN";

    private ATMSystemService system;
    private CardLayout cardLayout;
    private JPanel rootPanel;

    // Login components
    private JComboBox<String> roleCombo;
    private JLabel userOrAccLabel;
    private JTextField loginIdField;
    private JPasswordField loginPinField;

    // Customer components
    private JLabel customerWelcomeLabel;
    private JLabel customerAccInfoLabel;
    private JLabel customerBalanceLabel;
    private JLabel customerLimitLabel;
    private JTextField withdrawAmountField;
    private JTextField depositAmountField;
    private JPasswordField oldPinField;
    private JPasswordField newPinField;
    private JTextArea receiptTextArea;
    private DefaultTableModel customerTxModel;

    // Admin components
    private JLabel adminAtmSummaryLabel;
    private JTextField searchField;
    private DefaultTableModel adminAccountsModel;
    private JTable adminAccountsTable;
    private JTextField adminAccNumField;
    private JTextField adminHolderField;
    private JTextField adminPinField;
    private JTextField adminBalanceField;
    private JCheckBox adminUpdateBalanceCheck;
    private DefaultTableModel adminTxModel;
    private JTextField refillCashField;
    private JTextField newLimitField;
    private JPasswordField adminOldPinField;
    private JPasswordField adminNewPinField;

    public ATMGuiFrame(ATMSystemService system) {
        this.system = system;
        setTitle("ATM Management System - " + system.getAtm().getAtmId());
        setSize(980, 660);
        setMinimumSize(new Dimension(880, 580));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        rootPanel = new JPanel(cardLayout);

        rootPanel.add(buildLoginPanel(), CARD_LOGIN);
        rootPanel.add(buildCustomerPanel(), CARD_CUSTOMER);
        rootPanel.add(buildAdminPanel(), CARD_ADMIN);

        add(rootPanel);
        cardLayout.show(rootPanel, CARD_LOGIN);
    }

    // 1. LOGIN SCREEN (Customer & Admin Authorization)
  
    private JPanel buildLoginPanel() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(new Color(236, 242, 248));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 198, 218), 1),
                BorderFactory.createEmptyBorder(28, 36, 28, 36)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("ATM Management System", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(new Color(24, 62, 108));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        card.add(title, gbc);

        JLabel subtitle = new JLabel("Select Role and Enter Credentials (" + system.getAtm().getAtmId() + ")", SwingConstants.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(new Color(95, 110, 125));
        gbc.gridy = 1;
        card.add(subtitle, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 2;
        gbc.gridx = 0;
        card.add(new JLabel("Login As:"), gbc);

        roleCombo = new JComboBox<String>(new String[]{"Customer", "Admin"});
        gbc.gridx = 1;
        card.add(roleCombo, gbc);

        userOrAccLabel = new JLabel("Account Number:");
        gbc.gridy = 3;
        gbc.gridx = 0;
        card.add(userOrAccLabel, gbc);

        loginIdField = new JTextField(18);
        gbc.gridx = 1;
        card.add(loginIdField, gbc);

        gbc.gridy = 4;
        gbc.gridx = 0;
        card.add(new JLabel("PIN:"), gbc);

        loginPinField = new JPasswordField(18);
        gbc.gridx = 1;
        card.add(loginPinField, gbc);

        JButton loginButton = new JButton("Login");
        loginButton.setBackground(new Color(24, 98, 175));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 8, 8, 8);
        card.add(loginButton, gbc);

        JLabel hintLabel = new JLabel("<html><center>Demo Customer: Acc <b>1001</b> / PIN <b>1234</b><br>Demo Admin: User <b>admin</b> / Default PIN <b>9999</b></center></html>", SwingConstants.CENTER);
        hintLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        hintLabel.setForeground(new Color(100, 115, 130));
        gbc.gridy = 6;
        gbc.insets = new Insets(10, 8, 2, 8);
        card.add(hintLabel, gbc);

        roleCombo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selected = (String) roleCombo.getSelectedItem();
                if ("Admin".equals(selected)) {
                    userOrAccLabel.setText("Admin Username:");
                } else {
                    userOrAccLabel.setText("Account Number:");
                }
                loginIdField.setText("");
                loginPinField.setText("");
            }
        });

        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });

        outer.add(card);
        return outer;
    }

    private void handleLogin() {
        String role = (String) roleCombo.getSelectedItem();
        String id = loginIdField.getText();
        String pin = new String(loginPinField.getPassword());

        if ("Admin".equals(role)) {
            OperationResult res = system.authenticateAdmin(id, pin);
            if (res.isSuccess()) {
                loginIdField.setText("");
                loginPinField.setText("");
                refreshAdminDashboard();
                cardLayout.show(rootPanel, CARD_ADMIN);
            } else {
                JOptionPane.showMessageDialog(this, res.getMessage(), "Admin Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            OperationResult res = system.authenticateCustomer(id, pin);
            if (res.isSuccess()) {
                loginIdField.setText("");
                loginPinField.setText("");
                refreshCustomerDashboard();
                receiptTextArea.setText("Welcome! Select an operation to generate a receipt.");
                cardLayout.show(rootPanel, CARD_CUSTOMER);
            } else {
                JOptionPane.showMessageDialog(this, res.getMessage(), "Customer Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // 2. CUSTOMER DASHBOARD (ATM Operations + Transaction History + Receipt)
    
    private JPanel buildCustomerPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.setBackground(new Color(244, 247, 250));

        // Top Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(24, 62, 108));
        topBar.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JPanel infoStack = new JPanel(new GridLayout(2, 1, 2, 2));
        infoStack.setOpaque(false);
        customerWelcomeLabel = new JLabel("Welcome, Customer");
        customerWelcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        customerWelcomeLabel.setForeground(Color.WHITE);

        customerAccInfoLabel = new JLabel("Account: -");
        customerAccInfoLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        customerAccInfoLabel.setForeground(new Color(210, 226, 245));

        infoStack.add(customerWelcomeLabel);
        infoStack.add(customerAccInfoLabel);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(new Color(192, 57, 43));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        logoutBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                system.logout();
                cardLayout.show(rootPanel, CARD_LOGIN);
            }
        });

        topBar.add(infoStack, BorderLayout.CENTER);
        topBar.add(logoutBtn, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);

        // Center Split: Left Operations + History Tabs, Right Receipt Display
        JTabbedPane tabs = new JTabbedPane();

        // Tab 1: ATM Operations
        JPanel opsPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        opsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Balance Summary Card
        JPanel balCard = new JPanel(new GridLayout(2, 2, 8, 6));
        balCard.setBorder(BorderFactory.createTitledBorder("Account & ATM Status"));
        customerBalanceLabel = new JLabel("Current Balance: 0.00");
        customerBalanceLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        customerBalanceLabel.setForeground(new Color(22, 120, 68));

        customerLimitLabel = new JLabel("ATM Withdrawal Limit: 0.00");
        customerLimitLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JButton inquiryBtn = new JButton("Balance Inquiry & Print Receipt");
        inquiryBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                OperationResult res = system.inquireBalance();
                refreshCustomerDashboard();
                if (res.getReceipt() != null) {
                    receiptTextArea.setText(res.getReceipt());
                }
                JOptionPane.showMessageDialog(ATMGuiFrame.this, res.getMessage(),
                        "Balance Inquiry", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        balCard.add(customerBalanceLabel);
        balCard.add(inquiryBtn);
        balCard.add(customerLimitLabel);
        balCard.add(new JLabel(""));
        opsPanel.add(balCard);

        // Withdrawal Card
        JPanel withdrawCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 14));
        withdrawCard.setBorder(BorderFactory.createTitledBorder("Cash Withdrawal"));
        withdrawCard.add(new JLabel("Amount:"));
        withdrawAmountField = new JTextField(12);
        withdrawCard.add(withdrawAmountField);
        JButton withdrawBtn = new JButton("Withdraw Cash");
        withdrawBtn.setBackground(new Color(24, 98, 175));
        withdrawBtn.setForeground(Color.WHITE);
        withdrawBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleCustomerWithdraw();
            }
        });
        withdrawCard.add(withdrawBtn);
        opsPanel.add(withdrawCard);

        // Deposit Card
        JPanel depositCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 14));
        depositCard.setBorder(BorderFactory.createTitledBorder("Cash Deposit"));
        depositCard.add(new JLabel("Amount:"));
        depositAmountField = new JTextField(12);
        depositCard.add(depositAmountField);
        JButton depositBtn = new JButton("Deposit Cash");
        depositBtn.setBackground(new Color(30, 132, 73));
        depositBtn.setForeground(Color.WHITE);
        depositBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleCustomerDeposit();
            }
        });
        depositCard.add(depositBtn);
        opsPanel.add(depositCard);

        // Change PIN Card
        JPanel pinCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 14));
        pinCard.setBorder(BorderFactory.createTitledBorder("PIN Management"));
        pinCard.add(new JLabel("Current PIN:"));
        oldPinField = new JPasswordField(6);
        pinCard.add(oldPinField);
        pinCard.add(new JLabel("New 4-Digit PIN:"));
        newPinField = new JPasswordField(6);
        pinCard.add(newPinField);
        JButton changePinBtn = new JButton("Change PIN");
        changePinBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleCustomerChangePin();
            }
        });
        pinCard.add(changePinBtn);
        opsPanel.add(pinCard);

        tabs.addTab("ATM Services", opsPanel);

        // Tab 2: Transaction History
        JPanel historyPanel = new JPanel(new BorderLayout(8, 8));
        historyPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        String[] txCols = {"TXN ID", "Date & Time", "Type", "Amount", "Balance After", "Status", "Notes"};
        customerTxModel = new DefaultTableModel(txCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable customerTxTable = new JTable(customerTxModel);
        historyPanel.add(new JScrollPane(customerTxTable), BorderLayout.CENTER);

        JButton refreshHistoryBtn = new JButton("Refresh History");
        refreshHistoryBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshCustomerDashboard();
            }
        });
        historyPanel.add(refreshHistoryBtn, BorderLayout.SOUTH);

        tabs.addTab("Transaction History", historyPanel);

        // Right Panel: Receipt Viewer
        JPanel receiptPanel = new JPanel(new BorderLayout(6, 6));
        receiptPanel.setBorder(BorderFactory.createTitledBorder("Transaction Receipt"));
        receiptPanel.setPreferredSize(new Dimension(350, 0));

        receiptTextArea = new JTextArea();
        receiptTextArea.setEditable(false);
        receiptTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        receiptPanel.add(new JScrollPane(receiptTextArea), BorderLayout.CENTER);

        panel.add(tabs, BorderLayout.CENTER);
        panel.add(receiptPanel, BorderLayout.EAST);

        return panel;
    }

    private void refreshCustomerDashboard() {
        Account acc = system.getLoggedInCustomer();
        if (acc == null) {
            return;
        }
        customerWelcomeLabel.setText("Welcome, " + acc.getHolderName());
        customerAccInfoLabel.setText("Account Number: " + acc.getAccountNumber()
                + " | ATM: " + system.getAtm().getAtmId());
        customerBalanceLabel.setText("Current Balance: " + String.format("%.2f", acc.getBalance()));
        customerLimitLabel.setText("Single Withdrawal Limit: "
                + String.format("%.2f", system.getAtm().getWithdrawalLimit()));

        customerTxModel.setRowCount(0);
        ArrayList<Transaction> list = system.getLoggedInCustomerTransactions();
        for (int i = 0; i < list.size(); i++) {
            Transaction tx = list.get(i);
            customerTxModel.addRow(new Object[]{
                tx.getTransactionId(),
                tx.getTimestamp(),
                tx.getType(),
                String.format("%.2f", tx.getAmount()),
                String.format("%.2f", tx.getBalanceAfter()),
                tx.getStatus(),
                tx.getFailureReason()
            });
        }
    }

    private void handleCustomerWithdraw() {
        double amount = parsePositiveOrInvalid(withdrawAmountField.getText());
        if (amount <= 0) {
            JOptionPane.showMessageDialog(this, "Please enter a valid positive numeric amount.",
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        OperationResult res = system.withdraw(amount);
        withdrawAmountField.setText("");
        refreshCustomerDashboard();
        if (res.getReceipt() != null) {
            receiptTextArea.setText(res.getReceipt());
        }
        JOptionPane.showMessageDialog(this, res.getMessage(),
                res.isSuccess() ? "Withdrawal Success" : "Withdrawal Failed",
                res.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }

    private void handleCustomerDeposit() {
        double amount = parsePositiveOrInvalid(depositAmountField.getText());
        if (amount <= 0) {
            JOptionPane.showMessageDialog(this, "Please enter a valid positive numeric amount.",
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        OperationResult res = system.deposit(amount);
        depositAmountField.setText("");
        refreshCustomerDashboard();
        if (res.getReceipt() != null) {
            receiptTextArea.setText(res.getReceipt());
        }
        JOptionPane.showMessageDialog(this, res.getMessage(),
                res.isSuccess() ? "Deposit Success" : "Deposit Failed",
                res.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }

    private void handleCustomerChangePin() {
        String oldPin = new String(oldPinField.getPassword());
        String newPin = new String(newPinField.getPassword());
        OperationResult res = system.changeCustomerPin(oldPin, newPin);
        oldPinField.setText("");
        newPinField.setText("");
        JOptionPane.showMessageDialog(this, res.getMessage(),
                res.isSuccess() ? "PIN Updated" : "PIN Change Failed",
                res.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }

    // 3. ADMIN DASHBOARD (Account CRUD, Status/PIN, Transactions, ATM Cash)
    
    private JPanel buildAdminPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.setBackground(new Color(244, 247, 250));

        // Top Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(34, 49, 63));
        topBar.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 2, 2));
        titleStack.setOpaque(false);
        JLabel adminTitle = new JLabel("Administrative Control Panel");
        adminTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        adminTitle.setForeground(Color.WHITE);

        adminAtmSummaryLabel = new JLabel("ATM Status");
        adminAtmSummaryLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        adminAtmSummaryLabel.setForeground(new Color(200, 220, 240));

        titleStack.add(adminTitle);
        titleStack.add(adminAtmSummaryLabel);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(new Color(192, 57, 43));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        logoutBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                system.logout();
                cardLayout.show(rootPanel, CARD_LOGIN);
            }
        });

        topBar.add(titleStack, BorderLayout.CENTER);
        topBar.add(logoutBtn, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);

        JTabbedPane adminTabs = new JTabbedPane();

        // Tab 1: Customer Account Management & Status/PIN
        JPanel accountsTab = new JPanel(new BorderLayout(8, 8));
        accountsTab.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Search bar
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchBar.add(new JLabel("Search (Account # or Name):"));
        searchField = new JTextField(18);
        searchBar.add(searchField);
        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                populateAdminAccountsTable(system.searchAccountsForAdmin(searchField.getText()));
            }
        });
        JButton showAllBtn = new JButton("List All");
        showAllBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchField.setText("");
                populateAdminAccountsTable(system.getAllAccountsForAdmin());
            }
        });
        searchBar.add(searchBtn);
        searchBar.add(showAllBtn);
        accountsTab.add(searchBar, BorderLayout.NORTH);

        // Accounts Table
        String[] accCols = {"Account #", "Holder Name", "PIN", "Balance", "Status", "Failed Attempts"};
        adminAccountsModel = new DefaultTableModel(accCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        adminAccountsTable = new JTable(adminAccountsModel);
        adminAccountsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        adminAccountsTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    fillFormFromSelectedAccount();
                }
            }
        });
        accountsTab.add(new JScrollPane(adminAccountsTable), BorderLayout.CENTER);

        // Bottom Form for Add, Update, Delete, Activate/Deactivate, Reset PIN
        JPanel formContainer = new JPanel(new BorderLayout(6, 6));
        formContainer.setBorder(BorderFactory.createTitledBorder("Account Operations"));

        JPanel fieldsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        fieldsRow.add(new JLabel("Account #:"));
        adminAccNumField = new JTextField(8);
        fieldsRow.add(adminAccNumField);

        fieldsRow.add(new JLabel("Holder Name:"));
        adminHolderField = new JTextField(14);
        fieldsRow.add(adminHolderField);

        fieldsRow.add(new JLabel("4-Digit PIN:"));
        adminPinField = new JTextField(5);
        fieldsRow.add(adminPinField);

        fieldsRow.add(new JLabel("Balance:"));
        adminBalanceField = new JTextField(8);
        fieldsRow.add(adminBalanceField);

        adminUpdateBalanceCheck = new JCheckBox("Apply Balance on Update");
        fieldsRow.add(adminUpdateBalanceCheck);

        JPanel buttonsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton addBtn = new JButton("Add Account");
        addBtn.setBackground(new Color(30, 132, 73));
        addBtn.setForeground(Color.WHITE);
        addBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleAdminAddAccount();
            }
        });

        JButton updateBtn = new JButton("Update Account");
        updateBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleAdminUpdateAccount();
            }
        });

        JButton deleteBtn = new JButton("Delete Account");
        deleteBtn.setBackground(new Color(192, 57, 43));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleAdminDeleteAccount();
            }
        });

        JButton activateBtn = new JButton("Activate");
        activateBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleAdminToggleStatus(true);
            }
        });

        JButton deactivateBtn = new JButton("Deactivate");
        deactivateBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleAdminToggleStatus(false);
            }
        });

        JButton resetPinBtn = new JButton("Reset PIN");
        resetPinBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleAdminResetPin();
            }
        });

        JButton clearFormBtn = new JButton("Clear Fields");
        clearFormBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearAdminAccountFields();
            }
        });

        buttonsRow.add(addBtn);
        buttonsRow.add(updateBtn);
        buttonsRow.add(deleteBtn);
        buttonsRow.add(activateBtn);
        buttonsRow.add(deactivateBtn);
        buttonsRow.add(resetPinBtn);
        buttonsRow.add(clearFormBtn);

        formContainer.add(fieldsRow, BorderLayout.NORTH);
        formContainer.add(buttonsRow, BorderLayout.SOUTH);
        accountsTab.add(formContainer, BorderLayout.SOUTH);

        adminTabs.addTab("Manage Customer Accounts", accountsTab);

        // Tab 2: Transaction Monitoring
        JPanel txMonitorTab = new JPanel(new BorderLayout(8, 8));
        txMonitorTab.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        String[] allTxCols = {"TXN ID", "Account #", "Date & Time", "Type", "Amount", "Balance After", "Status", "Reason"};
        adminTxModel = new DefaultTableModel(allTxCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable adminTxTable = new JTable(adminTxModel);
        txMonitorTab.add(new JScrollPane(adminTxTable), BorderLayout.CENTER);

        JButton refreshTxBtn = new JButton("Refresh All Transactions");
        refreshTxBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshAdminDashboard();
            }
        });
        txMonitorTab.add(refreshTxBtn, BorderLayout.SOUTH);

        adminTabs.addTab("Transaction Monitoring", txMonitorTab);

        // Tab 3: ATM Cash, Limits & Admin Security
        JPanel atmMonitorTab = new JPanel(new GridLayout(3, 1, 10, 10));
        atmMonitorTab.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel refillCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 14));
        refillCard.setBorder(BorderFactory.createTitledBorder("Refill ATM Available Cash"));
        refillCard.add(new JLabel("Amount to Add:"));
        refillCashField = new JTextField(12);
        refillCard.add(refillCashField);
        JButton refillBtn = new JButton("Add Cash to ATM");
        refillBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                double amt = parsePositiveOrInvalid(refillCashField.getText());
                if (amt <= 0) {
                    JOptionPane.showMessageDialog(ATMGuiFrame.this, "Enter a valid positive amount.",
                            "Invalid Input", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                OperationResult res = system.refillAtmCash(amt);
                refillCashField.setText("");
                refreshAdminDashboard();
                JOptionPane.showMessageDialog(ATMGuiFrame.this, res.getMessage());
            }
        });
        refillCard.add(refillBtn);
        atmMonitorTab.add(refillCard);

        JPanel limitCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 14));
        limitCard.setBorder(BorderFactory.createTitledBorder("Configure Single-Withdrawal Limit"));
        limitCard.add(new JLabel("New Limit:"));
        newLimitField = new JTextField(12);
        limitCard.add(newLimitField);
        JButton updateLimitBtn = new JButton("Update Limit");
        updateLimitBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                double lim = parsePositiveOrInvalid(newLimitField.getText());
                if (lim <= 0) {
                    JOptionPane.showMessageDialog(ATMGuiFrame.this, "Enter a valid positive limit.",
                            "Invalid Input", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                OperationResult res = system.updateWithdrawalLimit(lim);
                newLimitField.setText("");
                refreshAdminDashboard();
                JOptionPane.showMessageDialog(ATMGuiFrame.this, res.getMessage());
            }
        });
        limitCard.add(updateLimitBtn);
        atmMonitorTab.add(limitCard);

        JPanel adminPinCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 14));
        adminPinCard.setBorder(BorderFactory.createTitledBorder("Change Current Admin PIN"));
        adminPinCard.add(new JLabel("Current Admin PIN:"));
        adminOldPinField = new JPasswordField(6);
        adminPinCard.add(adminOldPinField);
        adminPinCard.add(new JLabel("New 4-Digit PIN:"));
        adminNewPinField = new JPasswordField(6);
        adminPinCard.add(adminNewPinField);
        JButton changeAdminPinBtn = new JButton("Update Admin PIN");
        changeAdminPinBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleChangeAdminPin();
            }
        });
        adminPinCard.add(changeAdminPinBtn);
        atmMonitorTab.add(adminPinCard);

        adminTabs.addTab("ATM Cash & Settings", atmMonitorTab);

        panel.add(adminTabs, BorderLayout.CENTER);
        return panel;
    }

    private void refreshAdminDashboard() {
        ATM atm = system.getAtm();
        adminAtmSummaryLabel.setText("ATM ID: " + atm.getAtmId()
                + " | Available Cash: " + String.format("%.2f", atm.getAvailableCash())
                + " | Withdrawal Limit: " + String.format("%.2f", atm.getWithdrawalLimit()));

        populateAdminAccountsTable(system.getAllAccountsForAdmin());

        adminTxModel.setRowCount(0);
        ArrayList<Transaction> txs = system.getAllTransactionsForAdmin();
        for (int i = 0; i < txs.size(); i++) {
            Transaction tx = txs.get(i);
            adminTxModel.addRow(new Object[]{
                tx.getTransactionId(),
                tx.getAccountNumber(),
                tx.getTimestamp(),
                tx.getType(),
                String.format("%.2f", tx.getAmount()),
                String.format("%.2f", tx.getBalanceAfter()),
                tx.getStatus(),
                tx.getFailureReason()
            });
        }
    }

    private void populateAdminAccountsTable(ArrayList<Account> accounts) {
        adminAccountsModel.setRowCount(0);
        for (int i = 0; i < accounts.size(); i++) {
            Account acc = accounts.get(i);
            adminAccountsModel.addRow(new Object[]{
                acc.getAccountNumber(),
                acc.getHolderName(),
                acc.getPin(),
                String.format("%.2f", acc.getBalance()),
                acc.isActive() ? "Active" : "Deactivated",
                acc.getFailedLoginAttempts()
            });
        }
    }

    private void fillFormFromSelectedAccount() {
        int row = adminAccountsTable.getSelectedRow();
        if (row >= 0) {
            adminAccNumField.setText(String.valueOf(adminAccountsModel.getValueAt(row, 0)));
            adminHolderField.setText(String.valueOf(adminAccountsModel.getValueAt(row, 1)));
            adminPinField.setText(String.valueOf(adminAccountsModel.getValueAt(row, 2)));
            adminBalanceField.setText(String.valueOf(adminAccountsModel.getValueAt(row, 3)));
        }
    }

    private void clearAdminAccountFields() {
        adminAccNumField.setText("");
        adminHolderField.setText("");
        adminPinField.setText("");
        adminBalanceField.setText("");
        adminUpdateBalanceCheck.setSelected(false);
        adminAccountsTable.clearSelection();
    }

    private void handleAdminAddAccount() {
        String accNum = adminAccNumField.getText();
        String name = adminHolderField.getText();
        String pin = adminPinField.getText();
        double bal;
        try {
            bal = Double.parseDouble(adminBalanceField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Initial balance must be a valid number.",
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        OperationResult res = system.addCustomerAccount(accNum, name, pin, bal);
        if (res.isSuccess()) {
            clearAdminAccountFields();
            refreshAdminDashboard();
        }
        JOptionPane.showMessageDialog(this, res.getMessage(),
                res.isSuccess() ? "Success" : "Error",
                res.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }

    private void handleAdminUpdateAccount() {
        String accNum = adminAccNumField.getText();
        String name = adminHolderField.getText();
        boolean updBal = adminUpdateBalanceCheck.isSelected();
        double bal = 0.0;
        if (updBal) {
            try {
                bal = Double.parseDouble(adminBalanceField.getText().trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Balance must be a valid number.",
                        "Invalid Input", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        OperationResult res = system.updateCustomerAccount(accNum, name, updBal, bal);
        if (res.isSuccess()) {
            refreshAdminDashboard();
        }
        JOptionPane.showMessageDialog(this, res.getMessage(),
                res.isSuccess() ? "Success" : "Error",
                res.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }

    private void handleAdminDeleteAccount() {
        String accNum = adminAccNumField.getText();
        if (accNum == null || accNum.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select or enter an Account Number first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete account " + accNum.trim() + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        OperationResult res = system.deleteCustomerAccount(accNum);
        if (res.isSuccess()) {
            clearAdminAccountFields();
            refreshAdminDashboard();
        }
        JOptionPane.showMessageDialog(this, res.getMessage());
    }

    private void handleAdminToggleStatus(boolean active) {
        String accNum = adminAccNumField.getText();
        OperationResult res = system.setAccountActiveStatus(accNum, active);
        if (res.isSuccess()) {
            refreshAdminDashboard();
        }
        JOptionPane.showMessageDialog(this, res.getMessage());
    }

    private void handleAdminResetPin() {
        String accNum = adminAccNumField.getText();
        String newPin = adminPinField.getText();
        OperationResult res = system.adminResetCustomerPin(accNum, newPin);
        if (res.isSuccess()) {
            refreshAdminDashboard();
        }
        JOptionPane.showMessageDialog(this, res.getMessage());
    }

    private void handleChangeAdminPin() {
        String oldPin = new String(adminOldPinField.getPassword());
        String newPin = new String(adminNewPinField.getPassword());
        OperationResult res = system.changeAdminPin(oldPin, newPin);
        adminOldPinField.setText("");
        adminNewPinField.setText("");
        JOptionPane.showMessageDialog(this, res.getMessage(),
                res.isSuccess() ? "Admin PIN Updated" : "Admin PIN Change Failed",
                res.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }

    private double parsePositiveOrInvalid(String text) {
        if (text == null || text.trim().isEmpty()) {
            return -1;
        }
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
