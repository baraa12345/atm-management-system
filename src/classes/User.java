package src.classes;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a bank user with multiple accounts
 * Handles user authentication and account management
 */
public class User {
    private String userID;
    private String PIN;
    private List<Account> accounts;

    /**
     * Creates a new user with specified credentials
     * @param userID Unique identifier for the user
     * @param PIN Personal Identification Number for authentication
     */
    public User(String userID, String PIN) {
        this.userID = userID;
        this.PIN = PIN;
        this.accounts = new ArrayList<>();
    }

    /**
     * Verifies user's PIN
     * @return true if PIN matches, false otherwise
     */
    public boolean authenticate(String PIN) {
        return this.PIN.equals(PIN);
    }

    /**
     * Gets the user's unique identifier
     */
    public String getUserID() {
        return userID;
    }

    /**
     * Gets the user's PIN
     */
    public String getPIN() {
        return PIN;
    }

    /**
     * Returns a copy of the user's account list
     */
    public List<Account> getAccounts() {
        return new ArrayList<>(accounts);
    }

    /**
     * Adds a new account to the user's account list
     */
    public void addAccount(Account account) {
        accounts.add(account);
    }

    /**
     * Finds an account by its account number
     * @return The account if found, null otherwise
     */
    public Account getAccount(String accountNumber) {
        for (Account account : accounts) {
            if (account.getAccountNumber().equals(accountNumber)) {
                return account;
            }
        }
        return null;
    }

    /**
     * Generates a summary of the user's information and accounts
     * @return Formatted string with user details and account summaries
     */
    public String getUserSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("User ID: ").append(userID).append("\n");
        summary.append("Number of Accounts: ").append(accounts.size()).append("\n");
        for (Account account : accounts) {
            summary.append("\n").append(account.getAccountSummary());
        }
        return summary.toString();
    }
} 