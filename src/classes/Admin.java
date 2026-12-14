package src.classes;

import java.io.*;

/**
 * Represents an administrator with system management capabilities
 * Handles user creation, data persistence, and system configuration
 */
public class Admin {
    private String adminID;
    private String password;
    private static final String DATA_DIR = "data/";
    private static final String ADMIN_FILE = DATA_DIR + "admin_credentials.txt";

    /**
     * Creates a new administrator with specified credentials
     * @param adminID Unique identifier for the admin
     * @param password Admin's password for authentication
     */
    public Admin(String adminID, String password) {
        this.adminID = adminID;
        this.password = password;
    }

    /**
     * Verifies admin's password
     * @return true if password matches, false otherwise
     */
    public boolean authenticate(String password) {
        return this.password.equals(password);
    }

    /**
     * Gets the admin's unique identifier
     */
    public String getAdminID() {
        return adminID;
    }

    /**
     * Creates a new user with default checking and savings accounts
     * @param userID Unique identifier for the new user
     * @param PIN User's PIN for authentication
     * @param accountHolderName Name of the account holder
     * @return The newly created user
     */
    public User createUser(String userID, String PIN, String accountHolderName) {
        User user = new User(userID, PIN);
        
        // Create default accounts for the new user
        CheckAccount checkingAccount = new CheckAccount(
            userID + "1", // Checking account number
            accountHolderName,
            0.0, // Initial balance
            500.0 // Default overdraft limit
        );
        
        SavingsAccount savingsAccount = new SavingsAccount(
            userID + "2", // Savings account number
            accountHolderName,
            0.0 // Initial balance
        );
        
        user.addAccount(checkingAccount);
        user.addAccount(savingsAccount);
        
        return user;
    }

    /**
     * Saves user credentials to a file
     * @param user The user whose credentials to save
     */
    public void saveUserCredentials(User user) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DATA_DIR + "user_credentials.txt", true))) {
            writer.write(user.getUserID() + "," + user.getPIN() + "\n");
        } catch (IOException e) {
            System.err.println("Error saving user credentials: " + e.getMessage());
        }
    }

    /**
     * Saves account data to a file
     * @param account The account whose data to save
     */
    public void saveAccountData(Account account) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DATA_DIR + account.getAccountNumber() + "_accounts.txt"))) {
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
        } catch (IOException e) {
            System.err.println("Error saving account data: " + e.getMessage());
        }
    }

    /**
     * Loads admin credentials from file
     * @return Admin object if found, null otherwise
     */
    public static Admin loadAdmin() {
        try (BufferedReader reader = new BufferedReader(new FileReader(ADMIN_FILE))) {
            String line = reader.readLine();
            if (line != null) {
                String[] adminData = line.split(",");
                return new Admin(adminData[0], adminData[1]);
            }
        } catch (IOException e) {
            System.err.println("Error loading admin: " + e.getMessage());
        }
        return null;
    }

    /**
     * Saves admin credentials to file
     * @param admin The admin whose credentials to save
     */
    public static void saveAdmin(Admin admin) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ADMIN_FILE))) {
            writer.write(admin.getAdminID() + "," + admin.password + "\n");
        } catch (IOException e) {
            System.err.println("Error saving admin: " + e.getMessage());
        }
    }
} 