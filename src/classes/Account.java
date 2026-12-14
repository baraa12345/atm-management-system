package src.classes;

import java.util.ArrayList;
import java.util.List;

/**
 * Abstract base class representing a bank account
 * Provides common functionality for all account types
 */
public abstract class Account {
    // Account details
    protected String accountNumber;
    protected double balance;
    protected String accountHolderName;
    protected List<Transaction> transactions;
    protected static final double MINIMUM_BALANCE = 0.0;

    /**
     * Creates a new account with initial balance
     * @param accountNumber Unique identifier for the account
     * @param accountHolderName Name of the account owner
     * @param initialBalance Starting balance for the account
     */
    public Account(String accountNumber, String accountHolderName, double initialBalance) {
        this.accountNumber = accountNumber;
        this.accountHolderName = accountHolderName;
        this.balance = initialBalance;
        this.transactions = new ArrayList<>();
    }

    // Abstract methods to be implemented by specific account types
    public abstract boolean withdraw(double amount);
    public abstract boolean deposit(double amount);

    // Getters for account information
    public String getAccountNumber() {
        return accountNumber;
    }

    public double getBalance() {
        return balance;
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    /**
     * Returns a copy of the transaction history
     * @return List of all transactions
     */
    public List<Transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }

    /**
     * Adds a new transaction to the account history
     * @param transaction The transaction to add
     */
    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }

    /**
     * Generates a summary of the account details
     * @return Formatted string with account information
     */
    public String getAccountSummary() {
        return String.format("Account: %s\nHolder: %s\nBalance: $%.2f", 
            accountNumber, accountHolderName, balance);
    }
} 