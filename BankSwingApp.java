import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class BankSwingApp extends JFrame {
    private final Bank bank = new Bank();
    private Account currentAccount;

    // Login components
    private final JTextField accountNumberField = new JTextField(10);
    private final JPasswordField pinField = new JPasswordField(10);
    private final JButton loginButton = new JButton("Login");
    private final JButton logoutButton = new JButton("Logout");

    // Dashboard info components
    private final JLabel statusLabel = new JLabel("Please log in to manage your account.");
    private final JLabel balanceLabel = new JLabel("Balance: -");
    private final JButton refreshButton = new JButton("Refresh");

    // Operations components
    private final JTextField amountField = new JTextField(10);
    private final JTextField targetAccountField = new JTextField(10);
    private final JButton depositButton = new JButton("Deposit");
    private final JButton withdrawButton = new JButton("Withdraw");
    private final JButton transferButton = new JButton("Transfer");

    // Management components
    private final JButton changePinButton = new JButton("Change PIN");
    private final JButton addInterestButton = new JButton("Add Interest (Savings)");
    private final JButton closeAccountButton = new JButton("Close Account");

    // Create Account tab components
    private final JComboBox<String> accountTypeCombo = new JComboBox<>(new String[]{
            "1 - Savings Account (min 100, earns 2% interest)",
            "2 - Current Account (overdraft allowed down to -500)"
    });
    private final JTextField ownerNameField = new JTextField(16);
    private final JPasswordField newPinField = new JPasswordField(10);
    private final JTextField openingAmountField = new JTextField(10);
    private final JButton createAccountButton = new JButton("Create Account");

    // History tab components
    private final DefaultTableModel historyTableModel = new DefaultTableModel(
            new Object[]{"Date & Time", "Type", "Amount", "Balance After"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable historyTable = new JTable(historyTableModel);
    private final JButton loadHistoryButton = new JButton("Refresh History");

    public BankSwingApp() {
        setTitle("Bank System - Swing Application");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(720, 500);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Banking Dashboard", buildDashboardTab());
        tabs.addTab("Create New Account", buildCreateAccountPanel());
        tabs.addTab("Transaction History", buildHistoryPanel());

        add(tabs, BorderLayout.CENTER);

        setDashboardEnabled(false);
        wireEvents();
    }

    private JPanel buildDashboardTab() {
        JPanel tab = new JPanel(new BorderLayout(8, 8));
        tab.add(buildLoginPanel(), BorderLayout.NORTH);
        tab.add(buildActionsPanel(), BorderLayout.CENTER);
        return tab;
    }

    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Login"));

        panel.add(new JLabel("Account #:"));
        panel.add(accountNumberField);
        panel.add(new JLabel("PIN:"));
        panel.add(pinField);
        panel.add(loginButton);
        panel.add(logoutButton);
        return panel;
    }

    private JPanel buildActionsPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 1, 8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Account Operations"));

        // Row 1: Status & Balance
        JPanel infoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 2));
        infoRow.add(statusLabel);
        infoRow.add(balanceLabel);
        infoRow.add(refreshButton);

        // Row 2: Transactions
        JPanel transRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        transRow.add(new JLabel("Amount:"));
        transRow.add(amountField);
        transRow.add(depositButton);
        transRow.add(withdrawButton);
        transRow.add(new JLabel("To Acc #:"));
        transRow.add(targetAccountField);
        transRow.add(transferButton);

        // Row 3: Account Management
        JPanel manageRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        manageRow.add(changePinButton);
        manageRow.add(addInterestButton);
        manageRow.add(closeAccountButton);

        panel.add(infoRow);
        panel.add(transRow);
        panel.add(manageRow);
        return panel;
    }

    private JPanel buildCreateAccountPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Open a New Bank Account"));

        form.add(new JLabel("Account Type:"));
        form.add(accountTypeCombo);

        form.add(new JLabel("Full Name:"));
        form.add(ownerNameField);

        form.add(new JLabel("4-Digit PIN:"));
        form.add(newPinField);

        form.add(new JLabel("Opening Balance:"));
        form.add(openingAmountField);

        form.add(new JLabel(""));
        form.add(createAccountButton);

        wrapper.add(form, BorderLayout.NORTH);
        return wrapper;
    }

    private JPanel buildHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        topBar.add(loadHistoryButton);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(historyTable), BorderLayout.CENTER);
        return panel;
    }

    private void wireEvents() {
        loginButton.addActionListener(e -> handleLogin());
        logoutButton.addActionListener(e -> handleLogout());
        refreshButton.addActionListener(e -> refreshBalance());
        depositButton.addActionListener(e -> handleDeposit());
        withdrawButton.addActionListener(e -> handleWithdraw());
        transferButton.addActionListener(e -> handleTransfer());
        changePinButton.addActionListener(e -> handleChangePin());
        addInterestButton.addActionListener(e -> handleAddInterest());
        closeAccountButton.addActionListener(e -> handleCloseAccount());
        createAccountButton.addActionListener(e -> handleCreateAccount());
        loadHistoryButton.addActionListener(e -> refreshHistory());
    }

    private void handleLogin() {
        String accNum = accountNumberField.getText().trim();
        String pin = new String(pinField.getPassword()).trim();
        try {
            currentAccount = bank.login(accNum, pin);
            pinField.setText("");
            setDashboardEnabled(true);
            refreshBalance();
            refreshHistory();
        } catch (exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleLogout() {
        currentAccount = null;
        accountNumberField.setText("");
        pinField.setText("");
        amountField.setText("");
        targetAccountField.setText("");
        statusLabel.setText("Logged out. Please log in.");
        balanceLabel.setText("Balance: -");
        historyTableModel.setRowCount(0);
        setDashboardEnabled(false);
    }

    private void refreshBalance() {
        if (currentAccount == null) return;
        statusLabel.setText("Owner: " + currentAccount.getOwnerName()
                + " (" + currentAccount.getAccountType() + " #" + currentAccount.getAccountNumber() + ")");
        balanceLabel.setText("Balance: " + String.format("%.2f", currentAccount.getBalance()));
    }

    private void handleDeposit() {
        if (currentAccount == null) return;
        try {
            double amount = parseAmount(amountField.getText());
            bank.deposit(currentAccount, amount);
            amountField.setText("");
            refreshBalance();
            refreshHistory();
            JOptionPane.showMessageDialog(this, "Deposit completed.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleWithdraw() {
        if (currentAccount == null) return;
        try {
            double amount = parseAmount(amountField.getText());
            bank.withdraw(currentAccount, amount);
            amountField.setText("");
            refreshBalance();
            refreshHistory();
            JOptionPane.showMessageDialog(this, "Withdrawal completed.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleTransfer() {
        if (currentAccount == null) return;
        String toAccount = targetAccountField.getText().trim();
        if (toAccount.isEmpty()) {
            showError("Please enter a receiver account number.");
            return;
        }
        try {
            double amount = parseAmount(amountField.getText());
            bank.transfer(currentAccount, toAccount, amount);
            amountField.setText("");
            targetAccountField.setText("");
            refreshBalance();
            refreshHistory();
            JOptionPane.showMessageDialog(this, "Transfer completed.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleChangePin() {
        if (currentAccount == null) return;
        String oldPin = JOptionPane.showInputDialog(this, "Enter current 4-digit PIN:");
        if (oldPin == null) return;
        String newPin = JOptionPane.showInputDialog(this, "Enter new 4-digit PIN:");
        if (newPin == null) return;

        try {
            bank.changePin(currentAccount, oldPin.trim(), newPin.trim());
            JOptionPane.showMessageDialog(this, "PIN successfully changed.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleAddInterest() {
        if (currentAccount == null) return;
        try {
            double interest = bank.addInterest(currentAccount);
            refreshBalance();
            refreshHistory();
            JOptionPane.showMessageDialog(this, "Interest added: " + String.format("%.2f", interest), "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleCloseAccount() {
        if (currentAccount == null) return;
        String pin = JOptionPane.showInputDialog(this, "Enter your PIN to confirm closing this account:");
        if (pin == null) return;

        try {
            double remaining = currentAccount.getBalance();
            bank.closeAccount(currentAccount, pin.trim());
            JOptionPane.showMessageDialog(this, "Account closed. Final balance paid out: " + String.format("%.2f", remaining), "Account Closed", JOptionPane.INFORMATION_MESSAGE);
            handleLogout();
        } catch (exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleCreateAccount() {
        String selected = (String) accountTypeCombo.getSelectedItem();
        String type = (selected != null && selected.startsWith("2")) ? "2" : "1";
        String name = ownerNameField.getText().trim();
        String pin = new String(newPinField.getPassword()).trim();

        try {
            double opening = parseAmount(openingAmountField.getText());
            Account created = bank.createAccount(type, name, pin, opening);

            ownerNameField.setText("");
            newPinField.setText("");
            openingAmountField.setText("");

            JOptionPane.showMessageDialog(
                    this,
                    "Account created successfully!\nAccount Number: " + created.getAccountNumber()
                            + "\nOwner: " + created.getOwnerName(),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (exception ex) {
            showError(ex.getMessage());
        }
    }

    private void refreshHistory() {
        historyTableModel.setRowCount(0);
        if (currentAccount == null) return;
        ArrayList<Transaction> history = bank.getHistory(currentAccount.getAccountNumber());
        for (Transaction t : history) {
            historyTableModel.addRow(new Object[]{
                    t.getDateTime(),
                    t.getType(),
                    String.format("%.2f", t.getAmount()),
                    String.format("%.2f", t.getBalanceAfter())
            });
        }
    }

    private double parseAmount(String raw) throws exception {
        try {
            return Double.parseDouble(raw.trim());
        } catch (NumberFormatException ex) {
            throw new exception("Please enter a valid number.");
        }
    }

    private void setDashboardEnabled(boolean loggedIn) {
        accountNumberField.setEnabled(!loggedIn);
        pinField.setEnabled(!loggedIn);
        loginButton.setEnabled(!loggedIn);

        logoutButton.setEnabled(loggedIn);
        amountField.setEnabled(loggedIn);
        targetAccountField.setEnabled(loggedIn);
        refreshButton.setEnabled(loggedIn);
        depositButton.setEnabled(loggedIn);
        withdrawButton.setEnabled(loggedIn);
        transferButton.setEnabled(loggedIn);
        changePinButton.setEnabled(loggedIn);
        addInterestButton.setEnabled(loggedIn);
        closeAccountButton.setEnabled(loggedIn);
        loadHistoryButton.setEnabled(loggedIn);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BankSwingApp().setVisible(true));
    }
}
