package src.classes;

import java.time.LocalDateTime;

/**
 * Represents a financial transaction in the banking system
 * Records details of deposits, withdrawals, and transfers
 */
public class Transaction {
    private String transactionID;
    private String accountNumber;
    private double amount;
    private String transactionType;
    private LocalDateTime timestamp;

    /**
     * Creates a new transaction record
     * @param transactionID Unique identifier for the transaction
     * @param accountNumber Account involved in the transaction
     * @param amount Transaction amount
     * @param transactionType Type of transaction (e.g., "DEPOSIT", "WITHDRAWAL")
     * @param timestamp When the transaction occurred
     */
    public Transaction(String transactionID, String accountNumber, double amount, String transactionType, LocalDateTime timestamp) {
        this.transactionID = transactionID;
        this.accountNumber = accountNumber;
        this.amount = amount;
        this.transactionType = transactionType;
        this.timestamp = timestamp;
    }

    // Getters for transaction details
    public String getTransactionID() {
        return transactionID;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public double getAmount() {
        return amount;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * Returns a formatted string representation of the transaction
     * Format: "ID - Type: $Amount at Timestamp"
     */
    @Override
    public String toString() {
        return String.format("%s - %s: $%.2f at %s",
            transactionID,
            transactionType,
            amount,
            timestamp.toString());
    }
} 