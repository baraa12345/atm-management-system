package src.gui;

import src.classes.*;
import java.io.*;
import java.time.LocalDateTime;
import java.util.*;

public class ATM {
    private List<User> users;
    private Admin admin;
    private static final String DATA_DIR = "data/";
    private static final String ACCOUNTS_FILE = "accounts.txt";
    private static final String USER_CREDENTIALS_FILE = "user_credentials.txt";
    private static final String TRANSACTIONS_FILE = "transactions.txt";

    public ATM() {
        users = new ArrayList<>();
        createDataDirectory();
        initializeSystem();
    }

    private void createDataDirectory() {
        File directory = new File(DATA_DIR);
        if (!directory.exists()) {
            directory.mkdirs();
        }
    }

    private void initializeSystem() {
        // Create default admin
        admin = new Admin("admin", "admin123");
        
        // Try to load existing users
        loadUsers();
        
        // If no users exist, create default user
        if (users.isEmpty()) {
            createDefaultUser();
        }
    }

    private void createDefaultUser() {
        // Create default user
        User defaultUser = new User("1001", "1234");
        
        // Create a checking account
        CheckAccount checkingAccount = new CheckAccount("1001", "John Doe", 1000.0, 500.0);
        defaultUser.addAccount(checkingAccount);
        
        // Create a savings account
        SavingsAccount savingsAccount = new SavingsAccount("1002", "John Doe", 2000.0);
        defaultUser.addAccount(savingsAccount);
        
        // Add the user to the system
        users.add(defaultUser);
        
        // Save initial data
        saveInitialData(defaultUser);
    }

    private void saveInitialData(User user) {
        try {
            // Save user credentials
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(DATA_DIR + USER_CREDENTIALS_FILE))) {
                writer.write(user.getUserID() + "," + user.getPIN() + "\n");
            }

            // Save accounts
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(DATA_DIR + ACCOUNTS_FILE))) {
                for (Account account : user.getAccounts()) {
                    String accountType = account instanceof CheckAccount ? "CHECKING" : "SAVINGS";
                    String data = String.format("%s,%.2f,%s,%s",
                        account.getAccountNumber(),
                        account.getBalance(),
                        account.getAccountHolderName(),
                        accountType
                    );
                    if (account instanceof CheckAccount) {
                        data += "," + ((CheckAccount) account).getOverdraftLimit();
                    }
                    writer.write(data + "\n");
                }
            }

            // Save initial transactions
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(DATA_DIR + TRANSACTIONS_FILE))) {
                writer.write("1001,TXN1,500.00,deposit,2024-03-20T10:00:00\n");
                writer.write("1001,TXN2,200.00,withdraw,2024-03-20T11:30:00\n");
            }
        } catch (IOException e) {
            System.err.println("Error saving initial data: " + e.getMessage());
        }
    }

    private void loadUsers() {
        try (BufferedReader reader = new BufferedReader(new FileReader(DATA_DIR + USER_CREDENTIALS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] userData = line.split(",");
                if (userData.length >= 2) {
                    String userID = userData[0];
                    String PIN = userData[1];
                    User user = new User(userID, PIN);
                    loadUserAccounts(user);
                    users.add(user);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading users: " + e.getMessage());
        }
    }

    private void loadUserAccounts(User user) {
        try (BufferedReader reader = new BufferedReader(new FileReader(DATA_DIR + ACCOUNTS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] accountData = line.split(",");
                String accountNumber = accountData[0];
                double balance = Double.parseDouble(accountData[1]);
                String accountHolderName = accountData[2];
                String accountType = accountData[3];
                
                // Only load accounts that belong to this user
                if (accountNumber.startsWith(user.getUserID())) {
                    Account account;
                    if ("CHECKING".equals(accountType)) {
                        double overdraftLimit = Double.parseDouble(accountData[4]);
                        account = new CheckAccount(accountNumber, accountHolderName, balance, overdraftLimit);
                    } else {
                        account = new SavingsAccount(accountNumber, accountHolderName, balance);
                    }
                    
                    user.addAccount(account);
                    loadTransactions(account);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading accounts: " + e.getMessage());
        }
    }

    private void loadTransactions(Account account) {
        try (BufferedReader reader = new BufferedReader(new FileReader(DATA_DIR + TRANSACTIONS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] transactionData = line.split(",");
                String accountNumber = transactionData[0];
                
                // Only load transactions for this account
                if (accountNumber.equals(account.getAccountNumber())) {
                    String transactionID = transactionData[1];
                    double amount = Double.parseDouble(transactionData[2]);
                    String type = transactionData[3];
                    LocalDateTime timestamp = LocalDateTime.parse(transactionData[4].trim());
                    Transaction transaction = new Transaction(transactionID, accountNumber, amount, type, timestamp);
                    account.addTransaction(transaction);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading transactions: " + e.getMessage());
        }
    }

    public User createNewUser(String userID, String PIN, String accountHolderName) {
        // Check if userID already exists
        for (User user : users) {
            if (user.getUserID().equals(userID)) {
                throw new IllegalArgumentException("User ID already exists");
            }
        }

        User newUser = admin.createUser(userID, PIN, accountHolderName);
        users.add(newUser);
        
        // Save user data
        saveUserCredentials(newUser);
        for (Account account : newUser.getAccounts()) {
            saveAccountData(account);
        }
        
        return newUser;
    }

    private void saveUserCredentials(User user) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DATA_DIR + USER_CREDENTIALS_FILE, true))) {
            writer.write(user.getUserID() + "," + user.getPIN() + "\n");
        } catch (IOException e) {
            System.err.println("Error saving user credentials: " + e.getMessage());
        }
    }

    private void saveAccountData(Account account) {
        try {
            // Read all existing accounts
            List<String> accounts = new ArrayList<>();
            File accountsFile = new File(DATA_DIR + ACCOUNTS_FILE);
            if (accountsFile.exists()) {
                try (BufferedReader reader = new BufferedReader(new FileReader(accountsFile))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        accounts.add(line);
                    }
                }
            }

            // Update or add the account
            String accountType = account instanceof CheckAccount ? "CHECKING" : "SAVINGS";
            String newAccountData = String.format("%s,%.2f,%s,%s",
                account.getAccountNumber(),
                account.getBalance(),
                account.getAccountHolderName(),
                accountType
            );
            if (account instanceof CheckAccount) {
                newAccountData += "," + ((CheckAccount) account).getOverdraftLimit();
            }

            // Find and replace existing account or add new one
            boolean found = false;
            for (int i = 0; i < accounts.size(); i++) {
                if (accounts.get(i).startsWith(account.getAccountNumber() + ",")) {
                    accounts.set(i, newAccountData);
                    found = true;
                    break;
                }
            }
            if (!found) {
                accounts.add(newAccountData);
            }

            // Write all accounts back to file
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(accountsFile))) {
                for (String acc : accounts) {
                    writer.write(acc + "\n");
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving account data: " + e.getMessage());
        }
    }

    public boolean performTransaction(Account account, String type, double amount) {
        boolean success = false;
        switch (type.toLowerCase()) {
            case "deposit":
                success = account.deposit(amount);
                break;
            case "withdraw":
                success = account.withdraw(amount);
                break;
            default:
                throw new IllegalArgumentException("Invalid transaction type.");
        }

        if (success) {
            Transaction transaction = new Transaction(
                "TXN" + System.currentTimeMillis(),
                account.getAccountNumber(),
                amount,
                type,
                LocalDateTime.now()
            );
            account.addTransaction(transaction);
            saveAccountData(account);
            saveTransactionHistory(account);
        }
        return success;
    }

    private void saveTransactionHistory(Account account) {
        try {
            // Read all existing transactions
            List<String> transactions = new ArrayList<>();
            File transactionsFile = new File(DATA_DIR + TRANSACTIONS_FILE);
            if (transactionsFile.exists()) {
                try (BufferedReader reader = new BufferedReader(new FileReader(transactionsFile))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        transactions.add(line);
                    }
                }
            }

            // Add the new transaction
            Transaction lastTransaction = account.getTransactions().get(account.getTransactions().size() - 1);
            String newTransaction = String.format("%s,%s,%.2f,%s,%s",
                account.getAccountNumber(),
                lastTransaction.getTransactionID(),
                lastTransaction.getAmount(),
                lastTransaction.getTransactionType(),
                lastTransaction.getTimestamp());

            // Write all transactions back to file
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(transactionsFile))) {
                for (String transaction : transactions) {
                    writer.write(transaction + "\n");
                }
                writer.write(newTransaction + "\n");
            }
        } catch (IOException e) {
            System.err.println("Error saving transaction: " + e.getMessage());
        }
    }

    public User login(String userID, String PIN) {
        for (User user : users) {
            if (userID.equals(user.getUserID()) && user.authenticate(PIN)) {
                return user;
            }
        }
        return null;
    }

    public Admin getAdmin() {
        return admin;
    }

    public boolean adminLogin(String adminID, String password) {
        return admin != null && admin.getAdminID().equals(adminID) && admin.authenticate(password);
    }
} 