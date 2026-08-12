import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Manages all financial logic by managing User objects.
 * This is the main "controller" of the application.
 */
public class FinanceManager {
    // DSA: Map for User Management (Privacy)
    private Map<String, User> users;

    // DSA: Tree for Expense Categories
    private CategoryNode rootCategory;

    // DSA: Map for "Splitwise" Debt Tracking
    private Map<String, Double> groupBalances;

    public FinanceManager() {
        this.users = new HashMap<>();
        this.groupBalances = new HashMap<>();
        buildCategoryTree();
    }

    /**
     * Initializes the category tree structure in memory.
     */
    private void buildCategoryTree() {
        this.rootCategory = new CategoryNode("Expenses");

        CategoryNode food = new CategoryNode("Food");
        food.addChild(new CategoryNode("Groceries"));
        food.addChild(new CategoryNode("Dining Out"));
        food.addChild(new CategoryNode("Other"));
        rootCategory.addChild(food);

        CategoryNode transport = new CategoryNode("Transport");
        transport.addChild(new CategoryNode("Fuel"));
        transport.addChild(new CategoryNode("Public Transport"));
        transport.addChild(new CategoryNode("Other"));
        rootCategory.addChild(transport);

        CategoryNode utilities = new CategoryNode("Utilities");
        utilities.addChild(new CategoryNode("Electricity"));
        utilities.addChild(new CategoryNode("Water"));
        utilities.addChild(new CategoryNode("Internet"));
        utilities.addChild(new CategoryNode("Other"));
        rootCategory.addChild(utilities);

        CategoryNode entertainment = new CategoryNode("Entertainment");
        entertainment.addChild(new CategoryNode("Movies"));
        entertainment.addChild(new CategoryNode("Subscriptions"));
        entertainment.addChild(new CategoryNode("Other"));
        rootCategory.addChild(entertainment);

        rootCategory.addChild(new CategoryNode("Other")); // Top-level Other
    }

    /**
     * Helper method to get a user object by name (O(1) average).
     */
    private User getUser(String name) {
        return users.get(name);
    }

    /**
     * Creates a new user and adds them to the user map and group map.
     */
    public void addPerson(String name, int initialIncome) {
        if (users.containsKey(name)) {
            System.out.println("Error: User '" + name + "' already exists.");
            return;
        }
        User newUser = new User(name, initialIncome);
        users.put(name, newUser);
        groupBalances.put(name, 0.0); // Add to group balance tracker
        System.out.println("Created user " + name + " with initial income: " + initialIncome);
    }

    /**
     * Adds income to a specific user's account.
     */
    public void addIncome(String personName, int amount) {
        User u = getUser(personName);
        if (u == null) return;

        u.redoStack = new TransactionStack(); // Clear redo stack on new action
        Transaction t = new Transaction("Income", amount, "-", personName);
        u.history.push(t);
        u.balance += amount;
        System.out.println("Income added for " + personName);
    }

    /**
     * Handles the process of adding a personal expense for a user.
     */
    public void handleAddExpense(String personName, Scanner sc) {
        User u = getUser(personName);
        if (u == null) return;

        // Use the tree traversal method to get a category
        CategoryNode selectedCategory = selectCategory(rootCategory, sc);

        if (selectedCategory != null) {
            int amount = FinanceSystem.getValidIntInput(sc, "Enter expense amount: ");
            u.redoStack = new TransactionStack(); // Clear redo stack
            Transaction t = new Transaction("Expense", amount, selectedCategory.categoryName, personName);
            u.history.push(t);
            u.balance -= amount;
            System.out.println("Expense added under " + selectedCategory.categoryName + " for " + personName);
        } else {
            System.out.println("Expense cancelled.");
        }
    }

    /**
     * Recursive algorithm to traverse the category tree.
     */
    private CategoryNode selectCategory(CategoryNode currentNode, Scanner sc) {
        List<CategoryNode> children = currentNode.children;
        System.out.println("\nSelect Category (or 0 to go back):");
        for (int i = 0; i < children.size(); i++) {
            System.out.println((i + 1) + ". " + children.get(i).categoryName);
        }

        int choice = FinanceSystem.getValidIntInput(sc, "Choose category: ");
        if (choice == 0) return null; // Go back

        if (choice < 1 || choice > children.size()) {
            System.out.println("Invalid category choice.");
            return selectCategory(currentNode, sc); // Recurse on same node
        }

        CategoryNode chosenNode = children.get(choice - 1);
        if (chosenNode.isLeaf()) {
            return chosenNode; // Base case: Found a leaf
        } else {
            // Recursive step: Traverse deeper
            CategoryNode leafNode = selectCategory(chosenNode, sc);
            // This handles the "go back" logic
            return (leafNode == null) ? selectCategory(currentNode, sc) : leafNode;
        }
    }

    /**
     * Displays the personal report for a single user.
     */
    public void viewReport(String personName) {
        User u = getUser(personName);
        if (u == null) return;

        System.out.println("\n----- Financial Report for " + u.name + " -----");
        System.out.println("Transaction History:");
        u.history.display(); // Traverses the user's stack

        System.out.println("\n----- Current Balance for " + u.name + " -----");
        System.out.println(u.name + ": " + u.balance);
    }

    /**
     * Undoes the last personal transaction for a user.
     */
    public void undoLastTransaction(String personName) {
        User u = getUser(personName);
        if (u == null) return;

        Transaction undone = u.history.pop(); // Pop from history
        if (undone == null) {
            System.out.println("Nothing to undo for " + personName + ".");
            return;
        }

        // Revert balance
        if (undone.type.equals("Expense")) {
            u.balance += undone.amount;
        } else if (undone.type.equals("Income")) {
            u.balance -= undone.amount;
        }

        u.redoStack.push(undone); // Push onto redo stack
        System.out.println("Undone transaction: " + undone.toString());
    }

    /**
     * Redoes the last undone personal transaction for a user.
     */
    public void redoLastTransaction(String personName) {
        User u = getUser(personName);
        if (u == null) return;

        Transaction redone = u.redoStack.pop(); // Pop from redo
        if (redone == null) {
            System.out.println("Nothing to redo for " + personName + ".");
            return;
        }

        // Re-apply balance
        if (redone.type.equals("Expense")) {
            u.balance -= redone.amount;
        } else if (redone.type.equals("Income")) {
            u.balance += redone.amount;
        }

        u.history.push(redone); // Push back onto history stack
        System.out.println("Redone transaction: " + redone.toString());
    }

    /**
     * Handles the logic for viewing top K expenses for a user.
     */
    public void handleViewTopExpenses(String personName, int k) {
        User u = getUser(personName);
        if (u == null) return;

        System.out.println("\n--- Top " + k + " Largest Expenses for " + personName + " ---");
        u.history.viewTopExpenses(k);
    }

    /**
     * Helper to get a person's name from the ArrayList.
     */
    public String getPersonByChoice(ArrayList<String> people, int choice) {
        if (choice < 1 || choice > people.size()) {
            return null;
        }
        return people.get(choice - 1);
    }

    /**
     * Handles adding a shared expense to the group ledger.
     */
    public void handleAddSharedExpense(Scanner sc, ArrayList<String> allPeople) {
        System.out.println("--- Add a Shared Expense ---");

        // 1. Select Payer
        System.out.println("Who paid for this expense?");
        for (int i = 0; i < allPeople.size(); i++) {
            System.out.println((i + 1) + ". " + allPeople.get(i));
        }
        int payerChoice = FinanceSystem.getValidIntInput(sc, "Choose payer (1-" + allPeople.size() + "): ");
        String payerName = getPersonByChoice(allPeople, payerChoice);
        if (payerName == null) {
            System.out.println("Invalid payer. Cancelling.");
            return;
        }

        // 2. Get Amount
        double totalAmount = FinanceSystem.getValidDoubleInput(sc, "Enter total amount: ");
        if (totalAmount <= 0) {
            System.out.println("Amount must be positive. Cancelling.");
            return;
        }

        // 3. Select Participants (Payer included by default)
        ArrayList<String> participants = new ArrayList<>();
        participants.add(payerName);
        System.out.println("Added " + payerName + " (payer) to the split by default.");
        System.out.println("Select *other* participants (enter 0 when done):");

        while (true) {
            for (int i = 0; i < allPeople.size(); i++) {
                String name = allPeople.get(i);
                if (!participants.contains(name)) { // Filter out payer
                    System.out.println((i + 1) + ". " + name);
                }
            }
            int participantChoice = FinanceSystem.getValidIntInput(sc, "Add participant: ");
            if (participantChoice == 0) {
                break;
            }
            String participantName = getPersonByChoice(allPeople, participantChoice);
            if (participantName != null && !participants.contains(participantName)) {
                participants.add(participantName);
                System.out.println("Added " + participantName + ".");
            } else {
                System.out.println("Invalid or duplicate selection.");
            }
        }

        // 4. Calculate and update balances in the Map
        double share = totalAmount / participants.size();
        System.out.printf("Total: %.2f. Split %d ways. Each share: %.2f%n", totalAmount, participants.size(), share);

        for (String person : participants) {
            double oldBalance = groupBalances.get(person);
            groupBalances.put(person, oldBalance - share); // Their share
        }

        double payerBalance = groupBalances.get(payerName);
        groupBalances.put(payerName, payerBalance + totalAmount); // Add back what they paid

        System.out.println("Shared expense recorded.");
    }

    /**
     * Displays the current balances for the group.
     * This iterates through the Map.
     */
    public void viewGroupBalances() {
        System.out.println("\n--- Current Group Balances ---");
        boolean allSettled = true;
        for (Map.Entry<String, Double> entry : groupBalances.entrySet()) {
            double balance = entry.getValue();
            System.out.printf("%s: %.2f%n", entry.getKey(), balance);
            // Check if anyone has a balance that isn't zero
            if (Math.abs(balance) > 0.01) { // Use a small tolerance for floating-point math
                allSettled = false;
            }
        }
        if (allSettled) {
            System.out.println("Everyone is settled up!");
        } else {
            System.out.println("(Positive = You are owed. Negative = You owe.)");
        }
    }
}
