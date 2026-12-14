package src.gui;

import src.classes.*;
import javax.swing.*;
import java.awt.*;

public class ATMGUI extends JFrame {
    private ATM atm;
    private User currentUser;
    private Admin currentAdmin;
    private JPanel mainPanel;
    private CardLayout cardLayout;
    private JTextField userIDField;
    private JPasswordField pinField;
    private JComboBox<String> accountSelector;
    private JTextField amountField;
    private JTextArea transactionArea;
    private JTextField newUserIDField;
    private JPasswordField newUserPINField;
    private JTextField newUserNameField;
    private String currentTransactionType;

    public ATMGUI() {
        atm = new ATM();
        setupGUI();
    }

    private void setupGUI() {
        setTitle("ATM System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Create panels
        mainPanel.add(createLoginPanel(), "LOGIN");
        mainPanel.add(createMainMenuPanel(), "MAIN_MENU");
        mainPanel.add(createTransactionPanel(), "TRANSACTION");
        mainPanel.add(createHistoryPanel(), "HISTORY");
        mainPanel.add(createAdminPanel(), "ADMIN");
        mainPanel.add(createCreateUserPanel(), "CREATE_USER");

        add(mainPanel);
        cardLayout.show(mainPanel, "LOGIN");
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Welcome to ATM System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 20, 0);
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridy = 1;
        panel.add(new JLabel("User ID:"), gbc);

        gbc.gridx = 1;
        userIDField = new JTextField(20);
        panel.add(userIDField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("PIN:"), gbc);

        gbc.gridx = 1;
        pinField = new JPasswordField(20);
        panel.add(pinField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> handleLogin());
        panel.add(loginButton, gbc);

        gbc.gridy = 4;
        JButton adminLoginButton = new JButton("Admin Login");
        adminLoginButton.addActionListener(e -> handleAdminLogin());
        panel.add(adminLoginButton, gbc);

        return panel;
    }

    private JPanel createMainMenuPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // User Info Panel
        JPanel userInfoPanel = new JPanel(new GridBagLayout());
        GridBagConstraints infoGbc = new GridBagConstraints();
        userInfoPanel.setBorder(BorderFactory.createTitledBorder("Account Information"));
        
        if (currentUser != null) {
            // Account Balances
            infoGbc.gridx = 0;
            infoGbc.gridy = 0;
            infoGbc.gridwidth = 2;
            infoGbc.insets = new Insets(5, 5, 5, 5);
            
            JLabel accountsLabel = new JLabel("Account Balances:");
            accountsLabel.setFont(new Font("Arial", Font.BOLD, 14));
            userInfoPanel.add(accountsLabel, infoGbc);

            int row = 1;
            for (Account account : currentUser.getAccounts()) {
                String accountType = account instanceof CheckAccount ? "Checking" : "Savings";
                JLabel accountLabel = new JLabel(String.format("%s Account (%s): $%.2f",
                    accountType,
                    account.getAccountNumber(),
                    account.getBalance()));
                infoGbc.gridy = row++;
                userInfoPanel.add(accountLabel, infoGbc);
            }
        }

        // Add user info panel to main panel
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 20, 0);
        panel.add(userInfoPanel, gbc);

        // Transaction Buttons
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(5, 5, 5, 5);

        JButton depositButton = new JButton("Deposit");
        depositButton.addActionListener(e -> showTransactionPanel("Deposit"));
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(depositButton, gbc);

        JButton withdrawButton = new JButton("Withdraw");
        withdrawButton.addActionListener(e -> showTransactionPanel("Withdraw"));
        gbc.gridx = 1;
        panel.add(withdrawButton, gbc);

        JButton historyButton = new JButton("Transaction History");
        historyButton.addActionListener(e -> showHistoryPanel());
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(historyButton, gbc);

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> handleLogout());
        gbc.gridx = 1;
        panel.add(logoutButton, gbc);

        return panel;
    }

    private JPanel createTransactionPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 20, 0);
        JLabel titleLabel = new JLabel("Transaction");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridy = 1;
        panel.add(new JLabel("Select Account:"), gbc);

        gbc.gridx = 1;
        accountSelector = new JComboBox<>();
        panel.add(accountSelector, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Amount:"), gbc);

        gbc.gridx = 1;
        amountField = new JTextField(20);
        panel.add(amountField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        JButton confirmButton = new JButton("Confirm");
        confirmButton.addActionListener(e -> handleTransaction());
        panel.add(confirmButton, gbc);

        gbc.gridy = 4;
        JButton backButton = new JButton("Back to Menu");
        backButton.addActionListener(e -> cardLayout.show(mainPanel, "MAIN_MENU"));
        panel.add(backButton, gbc);

        return panel;
    }

    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Transaction History");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(titleLabel, BorderLayout.NORTH);

        transactionArea = new JTextArea();
        transactionArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(transactionArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        JButton backButton = new JButton("Back to Menu");
        backButton.addActionListener(e -> cardLayout.show(mainPanel, "MAIN_MENU"));
        panel.add(backButton, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createAdminPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Admin Panel");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 20, 0);
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(5, 5, 5, 5);

        JButton createUserButton = new JButton("Create New User");
        createUserButton.addActionListener(e -> cardLayout.show(mainPanel, "CREATE_USER"));
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(createUserButton, gbc);

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> handleAdminLogout());
        gbc.gridx = 1;
        panel.add(logoutButton, gbc);

        return panel;
    }

    private JPanel createCreateUserPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Create New User");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 20, 0);
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridy = 1;
        panel.add(new JLabel("User ID:"), gbc);

        gbc.gridx = 1;
        newUserIDField = new JTextField(20);
        panel.add(newUserIDField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("PIN:"), gbc);

        gbc.gridx = 1;
        newUserPINField = new JPasswordField(20);
        panel.add(newUserPINField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Account Holder Name:"), gbc);

        gbc.gridx = 1;
        newUserNameField = new JTextField(20);
        panel.add(newUserNameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        JButton createButton = new JButton("Create User");
        createButton.addActionListener(e -> handleCreateUser());
        panel.add(createButton, gbc);

        gbc.gridy = 5;
        JButton backButton = new JButton("Back to Admin Panel");
        backButton.addActionListener(e -> cardLayout.show(mainPanel, "ADMIN"));
        panel.add(backButton, gbc);

        return panel;
    }

    private void handleLogin() {
        String userID = userIDField.getText();
        String PIN = new String(pinField.getPassword());

        currentUser = atm.login(userID, PIN);
        if (currentUser != null) {
            // Update the main menu panel with current user info
            mainPanel.remove(mainPanel.getComponent(1)); // Remove old main menu panel
            mainPanel.add(createMainMenuPanel(), "MAIN_MENU", 1); // Add new main menu panel
            cardLayout.show(mainPanel, "MAIN_MENU");
            updateAccountSelector();
        } else {
            JOptionPane.showMessageDialog(this,
                "Invalid User ID or PIN",
                "Login Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleLogout() {
        currentUser = null;
        userIDField.setText("");
        pinField.setText("");
        cardLayout.show(mainPanel, "LOGIN");
    }

    private void updateAccountSelector() {
        accountSelector.removeAllItems();
        for (Account account : currentUser.getAccounts()) {
            accountSelector.addItem(account.getAccountNumber() + " - " + account.getAccountHolderName());
        }
    }

    private void showTransactionPanel(String type) {
        currentTransactionType = type;
        updateAccountSelector();
        cardLayout.show(mainPanel, "TRANSACTION");
    }

    private void showHistoryPanel() {
        Account selectedAccount = getSelectedAccount();
        if (selectedAccount != null) {
            StringBuilder history = new StringBuilder();
            for (Transaction transaction : selectedAccount.getTransactions()) {
                history.append(transaction.toString()).append("\n");
            }
            transactionArea.setText(history.toString());
            cardLayout.show(mainPanel, "HISTORY");
        }
    }

    private Account getSelectedAccount() {
        String selected = (String) accountSelector.getSelectedItem();
        if (selected != null) {
            String accountNumber = selected.split(" - ")[0];
            return currentUser.getAccount(accountNumber);
        }
        return null;
    }

    private void handleTransaction() {
        Account account = getSelectedAccount();
        if (account == null) {
            JOptionPane.showMessageDialog(this,
                "Please select an account",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        String amountText = amountField.getText().trim();
        // Remove any currency symbols and commas
        amountText = amountText.replace("$", "").replace(",", "");

        try {
            if (amountText.isEmpty()) {
                throw new NumberFormatException("Amount cannot be empty");
            }
            double amount = Double.parseDouble(amountText);
            
            if (amount <= 0) {
                JOptionPane.showMessageDialog(this,
                    "Please enter an amount greater than zero",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (atm.performTransaction(account, currentTransactionType.toLowerCase(), amount)) {
                JOptionPane.showMessageDialog(this,
                    "Transaction successful!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                amountField.setText("");
                
                mainPanel.remove(mainPanel.getComponent(1));
                mainPanel.add(createMainMenuPanel(), "MAIN_MENU", 1);
                
                cardLayout.show(mainPanel, "MAIN_MENU");
            } else {
                JOptionPane.showMessageDialog(this,
                    "Transaction failed. Please check your balance and try again.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Please enter a valid amount (e.g., 100 or 100.50)",
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleAdminLogin() {
        String adminID = userIDField.getText();
        String password = new String(pinField.getPassword());

        if (atm.adminLogin(adminID, password)) {
            currentAdmin = atm.getAdmin();
            cardLayout.show(mainPanel, "ADMIN");
        } else {
            JOptionPane.showMessageDialog(this,
                "Invalid Admin ID or Password",
                "Login Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleAdminLogout() {
        currentAdmin = null;
        userIDField.setText("");
        pinField.setText("");
        cardLayout.show(mainPanel, "LOGIN");
    }

    private void handleCreateUser() {
        String userID = newUserIDField.getText();
        String PIN = new String(newUserPINField.getPassword());
        String accountHolderName = newUserNameField.getText();

        if (userID.isEmpty() || PIN.isEmpty() || accountHolderName.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please fill in all fields",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            User newUser = atm.createNewUser(userID, PIN, accountHolderName);
            JOptionPane.showMessageDialog(this,
                "User created successfully!\nUser ID: " + userID + "\nAccount Holder: " + accountHolderName,
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
            
            // Clear fields
            newUserIDField.setText("");
            newUserPINField.setText("");
            newUserNameField.setText("");
            
            // Return to admin panel
            cardLayout.show(mainPanel, "ADMIN");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error creating user: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ATMGUI().setVisible(true);
        });
    }
} 