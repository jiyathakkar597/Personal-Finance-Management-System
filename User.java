/**
 * Holds all data for a single user.
 * This class encapsulates all personal data for privacy.
 */
public class User {
    String name;
    int balance;
    TransactionStack history;   // User's personal transaction history
    TransactionStack redoStack; // User's personal redo stack

    public User(String name, int initialIncome) {
        this.name = name;
        this.balance = initialIncome;
        this.history = new TransactionStack();
        this.redoStack = new TransactionStack();

        // Log the initial income as the first transaction
        Transaction initial = new Transaction("Income", initialIncome, "-", name);
        this.history.push(initial);
    }
}
