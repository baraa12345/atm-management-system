package src.classes;

/**
 * Represents a checking account with overdraft protection
 * Extends the base Account class with overdraft functionality
 */
public class CheckAccount extends Account {
    private double overdraftLimit;

    /**
     * Creates a new checking account with specified overdraft limit
     * @param overdraftLimit Maximum amount account can go negative
     */
    public CheckAccount(String accountNumber, String accountHolderName, double initialBalance, double overdraftLimit) {
        super(accountNumber, accountHolderName, initialBalance);
        this.overdraftLimit = overdraftLimit;
    }

    /**
     * Withdraws money from the account if within overdraft limit
     * @return true if withdrawal successful, false otherwise
     */
    @Override
    public boolean withdraw(double amount) {
        if (amount <= 0) {
            return false;
        }
        if (balance - amount >= -overdraftLimit) {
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
     * Gets the current overdraft limit
     * @return Maximum amount account can go negative
     */
    public double getOverdraftLimit() {
        return overdraftLimit;
    }

    /**
     * Returns detailed account summary including overdraft limit
     */
    @Override
    public String getAccountSummary() {
        return super.getAccountSummary() + String.format("\nOverdraft Limit: $%.2f", overdraftLimit);
    }
} 