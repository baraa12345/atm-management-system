package src.classes;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Represents a savings account with interest earning capabilities
 * Extends the base Account class with interest-related functionality
 */
public class SavingsAccount extends Account {
    private double interestRate;
    private LocalDateTime lastInterestDate;

    /**
     * Creates a new savings account with default 5% interest rate
     */
    public SavingsAccount(String accountNumber, String accountHolderName, double initialBalance) {
        super(accountNumber, accountHolderName, initialBalance);
        this.interestRate = 0.05; // Default 5% annual interest rate
        this.lastInterestDate = LocalDateTime.now();
    }

    /**
     * Creates a new savings account with custom interest rate
     * @param interestRate Annual interest rate (0.0 to 1.0)
     */
    public SavingsAccount(String accountNumber, String accountHolderName, double initialBalance, double interestRate) {
        super(accountNumber, accountHolderName, initialBalance);
        this.interestRate = interestRate;
        this.lastInterestDate = LocalDateTime.now();
    }

    /**
     * Withdraws money from the account if sufficient balance exists
     * @return true if withdrawal successful, false otherwise
     */
    @Override
    public boolean withdraw(double amount) {
        if (amount <= 0) {
            return false;
        }
        if (balance - amount >= MINIMUM_BALANCE) {
            balance -= amount;
            return true;
        }
        return false;
    }

    /**
     * Deposits money into the account
     * @return true if deposit successful, false otherwise
     */
    @Override
    public boolean deposit(double amount) {
        if (amount <= 0) {
            return false;
        }
        balance += amount;
        return true;
    }

    /**
     * Adds accumulated interest to the account balance
     */
    public void addInterest() {
        double interest = calculateInterest();
        balance += interest;
        lastInterestDate = LocalDateTime.now();
    }

    /**
     * Calculates interest based on time since last interest payment
     * @return Amount of interest earned
     */
    public double calculateInterest() {
        long monthsSinceLastInterest = ChronoUnit.MONTHS.between(lastInterestDate, LocalDateTime.now());
        if (monthsSinceLastInterest > 0) {
            return balance * (interestRate / 12) * monthsSinceLastInterest;
        }
        return 0;
    }

    /**
     * Checks if interest should be added (monthly)
     * @return true if a month has passed since last interest payment
     */
    public boolean shouldAddInterest() {
        return ChronoUnit.MONTHS.between(lastInterestDate, LocalDateTime.now()) >= 1;
    }

    // Getters and setters for interest-related properties
    public double getInterestRate() {
        return interestRate;
    }

    /**
     * Updates the interest rate if within valid range (0-100%)
     */
    public void setInterestRate(double interestRate) {
        if (interestRate >= 0 && interestRate <= 1) {
            this.interestRate = interestRate;
        }
    }

    public LocalDateTime getLastInterestDate() {
        return lastInterestDate;
    }

    /**
     * Returns detailed account summary including interest information
     */
    @Override
    public String getAccountSummary() {
        return super.getAccountSummary() + 
               String.format("\nInterest Rate: %.1f%%", interestRate * 100) +
               String.format("\nLast Interest Added: %s", lastInterestDate.toString());
    }
} 