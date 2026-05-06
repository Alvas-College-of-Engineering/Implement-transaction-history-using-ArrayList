package bank;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

class Transaction {
    private final String type;
    private final double amount;
    private final String details;
    private final double balanceAfterTransaction;
    private final LocalDateTime dateTime;

    public Transaction(String type, double amount, String details, double balanceAfterTransaction) {
        this.type = type;
        this.amount = amount;
        this.details = details;
        this.balanceAfterTransaction = balanceAfterTransaction;
        this.dateTime = LocalDateTime.now();
    }

    public String getFormattedDateTime() {
        return dateTime.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public String getDetails() {
        return details;
    }

    public double getBalanceAfterTransaction() {
        return balanceAfterTransaction;
    }
}

class BankAccount {
    private final int accountNumber;
    private final String accountHolderName;
    private double balance;
    private final ArrayList<Transaction> transactionHistory;

    public BankAccount(int accountNumber, String accountHolderName, double initialBalance) {
        this.accountNumber = accountNumber;
        this.accountHolderName = accountHolderName;
        this.balance = initialBalance;
        this.transactionHistory = new ArrayList<>();
        addTransaction("Account Created", initialBalance, "Initial balance");
    }

    public int getAccountNumber() {
        return accountNumber;
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public double getBalance() {
        return balance;
    }

    public ArrayList<Transaction> getTransactionHistory() {
        return transactionHistory;
    }

    public String deposit(double amount) {
        if (amount <= 0) {
            return "Deposit amount must be greater than zero.";
        }

        balance += amount;
        addTransaction("Deposit", amount, "Cash deposited");
        return "Deposit successful.";
    }

    public String withdraw(double amount) {
        if (amount <= 0) {
            return "Withdrawal amount must be greater than zero.";
        }

        if (amount > balance) {
            return "Insufficient balance.";
        }

        balance -= amount;
        addTransaction("Withdrawal", amount, "Cash withdrawn");
        return "Withdrawal successful.";
    }

    public String transfer(BankAccount receiver, double amount) {
        if (receiver == null) {
            return "Receiver account not found.";
        }

        if (receiver.accountNumber == accountNumber) {
            return "Sender and receiver account cannot be the same.";
        }

        if (amount <= 0) {
            return "Transfer amount must be greater than zero.";
        }

        if (amount > balance) {
            return "Insufficient balance for transfer.";
        }

        balance -= amount;
        receiver.balance += amount;

        addTransaction("Transfer Sent", amount, "To account " + receiver.accountNumber);
        receiver.addTransaction("Transfer Received", amount, "From account " + accountNumber);

        return "Transfer successful.";
    }

    private void addTransaction(String type, double amount, String details) {
        transactionHistory.add(new Transaction(type, amount, details, balance));
    }
}

public class BankAccountManagementSystem extends JFrame {
    private final ArrayList<BankAccount> accounts = new ArrayList<>();

    private final JTextField accountNumberField = new JTextField();
    private final JTextField accountHolderField = new JTextField();
    private final JTextField initialBalanceField = new JTextField();
    private final JTextField selectedAccountField = new JTextField();
    private final JTextField amountField = new JTextField();
    private final JTextField receiverAccountField = new JTextField();

    private final DefaultTableModel accountTableModel = new DefaultTableModel(
            new String[]{"Account No.", "Holder Name", "Balance"}, 0);
    private final DefaultTableModel transactionTableModel = new DefaultTableModel(
            new String[]{"Date and Time", "Type", "Amount", "Details", "Balance After"}, 0);

    private final JTable accountTable = new JTable(accountTableModel);
    private final JTable transactionTable = new JTable(transactionTableModel);

    public BankAccountManagementSystem() {
        setTitle("Bank Account Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(950, 620));
        setLocationRelativeTo(null);

        add(createHeader(), BorderLayout.NORTH);
        add(createFormPanel(), BorderLayout.WEST);
        add(createTableTabs(), BorderLayout.CENTER);

        preloadSampleAccounts();
        refreshAccountTable();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BankAccountManagementSystem().setVisible(true));
    }

    private JLabel createHeader() {
        JLabel header = new JLabel("Bank Account Management System", JLabel.CENTER);
        header.setOpaque(true);
        header.setBackground(new Color(28, 60, 92));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 24));
        header.setBorder(BorderFactory.createEmptyBorder(16, 10, 16, 10));
        return header;
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setPreferredSize(new Dimension(320, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.gridx = 0;

        addSectionTitle(panel, gbc, "Create Account");
        addField(panel, gbc, "Account Number", accountNumberField);
        addField(panel, gbc, "Account Holder Name", accountHolderField);
        addField(panel, gbc, "Initial Balance", initialBalanceField);
        addButton(panel, gbc, "Create Account", this::createAccount);

        addSectionTitle(panel, gbc, "Transaction");
        addField(panel, gbc, "Account Number", selectedAccountField);
        addField(panel, gbc, "Amount", amountField);
        addField(panel, gbc, "Receiver Account No. for Transfer", receiverAccountField);
        addButton(panel, gbc, "Deposit", this::deposit);
        addButton(panel, gbc, "Withdraw", this::withdraw);
        addButton(panel, gbc, "Transfer", this::transfer);
        addButton(panel, gbc, "Show Transaction History", this::showSelectedHistory);

        gbc.weighty = 1;
        panel.add(new JLabel(), gbc);
        return panel;
    }

    private JTabbedPane createTableTabs() {
        accountTable.setRowHeight(26);
        transactionTable.setRowHeight(26);

        accountTable.getSelectionModel().addListSelectionListener(event -> {
            int row = accountTable.getSelectedRow();
            if (!event.getValueIsAdjusting() && row >= 0) {
                String accountNumber = accountTable.getValueAt(row, 0).toString();
                selectedAccountField.setText(accountNumber);
                showHistory(findAccount(Integer.parseInt(accountNumber)));
            }
        });

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Accounts", new JScrollPane(accountTable));
        tabs.addTab("Transaction History", new JScrollPane(transactionTable));
        return tabs;
    }

    private void addSectionTitle(JPanel panel, GridBagConstraints gbc, String title) {
        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setBorder(BorderFactory.createEmptyBorder(10, 0, 2, 0));
        panel.add(label, gbc);
    }

    private void addField(JPanel panel, GridBagConstraints gbc, String labelText, JTextField field) {
        panel.add(new JLabel(labelText), gbc);
        field.setPreferredSize(new Dimension(220, 30));
        panel.add(field, gbc);
    }

    private void addButton(JPanel panel, GridBagConstraints gbc, String text, Runnable action) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.addActionListener(event -> action.run());
        panel.add(button, gbc);
    }

    private void createAccount() {
        Integer accountNumber = readInteger(accountNumberField, "Enter a valid account number.");
        if (accountNumber == null) {
            return;
        }

        if (findAccount(accountNumber) != null) {
            showMessage("Account already exists.");
            return;
        }

        String holderName = accountHolderField.getText().trim();
        if (holderName.isEmpty()) {
            showMessage("Account holder name cannot be empty.");
            return;
        }

        Double initialBalance = readAmount(initialBalanceField, "Enter a valid initial balance.");
        if (initialBalance == null) {
            return;
        }

        if (initialBalance < 0) {
            showMessage("Initial balance cannot be negative.");
            return;
        }

        accounts.add(new BankAccount(accountNumber, holderName, initialBalance));
        clearCreateFields();
        refreshAccountTable();
        showMessage("Account created successfully.");
    }

    private void deposit() {
        BankAccount account = readSelectedAccount();
        Double amount = readAmount(amountField, "Enter a valid deposit amount.");

        if (account != null && amount != null) {
            showMessage(account.deposit(amount));
            refreshAfterTransaction(account);
        }
    }

    private void withdraw() {
        BankAccount account = readSelectedAccount();
        Double amount = readAmount(amountField, "Enter a valid withdrawal amount.");

        if (account != null && amount != null) {
            showMessage(account.withdraw(amount));
            refreshAfterTransaction(account);
        }
    }

    private void transfer() {
        BankAccount sender = readSelectedAccount();
        Integer receiverAccountNumber = readInteger(receiverAccountField, "Enter a valid receiver account number.");
        Double amount = readAmount(amountField, "Enter a valid transfer amount.");

        if (sender != null && receiverAccountNumber != null && amount != null) {
            BankAccount receiver = findAccount(receiverAccountNumber);
            showMessage(sender.transfer(receiver, amount));
            refreshAfterTransaction(sender);
        }
    }

    private void showSelectedHistory() {
        BankAccount account = readSelectedAccount();
        if (account != null) {
            showHistory(account);
        }
    }

    private void showHistory(BankAccount account) {
        transactionTableModel.setRowCount(0);

        for (Transaction transaction : account.getTransactionHistory()) {
            transactionTableModel.addRow(new Object[]{
                    transaction.getFormattedDateTime(),
                    transaction.getType(),
                    String.format("Rs. %.2f", transaction.getAmount()),
                    transaction.getDetails(),
                    String.format("Rs. %.2f", transaction.getBalanceAfterTransaction())
            });
        }
    }

    private void refreshAfterTransaction(BankAccount account) {
        amountField.setText("");
        refreshAccountTable();
        showHistory(account);
    }

    private void refreshAccountTable() {
        accountTableModel.setRowCount(0);

        for (BankAccount account : accounts) {
            accountTableModel.addRow(new Object[]{
                    account.getAccountNumber(),
                    account.getAccountHolderName(),
                    String.format("Rs. %.2f", account.getBalance())
            });
        }
    }

    private BankAccount readSelectedAccount() {
        Integer accountNumber = readInteger(selectedAccountField, "Enter a valid account number.");
        if (accountNumber == null) {
            return null;
        }

        BankAccount account = findAccount(accountNumber);
        if (account == null) {
            showMessage("Account not found.");
        }
        return account;
    }

    private BankAccount findAccount(int accountNumber) {
        for (BankAccount account : accounts) {
            if (account.getAccountNumber() == accountNumber) {
                return account;
            }
        }
        return null;
    }

    private Integer readInteger(JTextField field, String errorMessage) {
        try {
            return Integer.parseInt(field.getText().trim());
        } catch (NumberFormatException ex) {
            showMessage(errorMessage);
            return null;
        }
    }

    private Double readAmount(JTextField field, String errorMessage) {
        try {
            return Double.parseDouble(field.getText().trim());
        } catch (NumberFormatException ex) {
            showMessage(errorMessage);
            return null;
        }
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    private void clearCreateFields() {
        accountNumberField.setText("");
        accountHolderField.setText("");
        initialBalanceField.setText("");
    }

    private void preloadSampleAccounts() {
        accounts.add(new BankAccount(1001, "Akshay", 5000));
        accounts.add(new BankAccount(1002, "Rahul", 3000));
    }
}
