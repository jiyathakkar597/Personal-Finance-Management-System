import java.util.ArrayList;
import java.util.HashMap;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Scanner;

/**
 * Represents a single transaction node for the linked list.
 * This class acts as the "Node" for our custom stack.
 */
class Transaction {
    String type;
    int amount;
    String category;
    String person;
    Transaction next;

    public Transaction(String type, int amount, String category, String person) {
        this.type = type;
        this.amount = amount;
        this.category = category;
        this.person = person;
        this.next = null;
    }

    @Override
    public String toString() {
        if (type.equals("Income")) {
            return "Income of " + amount + " by " + person;
        } else {
            return "Expense of " + amount + " on " + category + " by " + person;
        }
    }
}

/**
 * Custom Stack implemented using a Linked List.
 * Used for the Undo/Redo history stacks.
 */
class TransactionStack {
    private Transaction top;

    public TransactionStack() {
        this.top = null;
    }

    // Push operation (LIFO)
    public void push(Transaction t) {
        t.next = top;
        top = t;
    }

    // Pop operation (LIFO)
    public Transaction pop() {
        if (top == null) {
            return null;
        }
        Transaction temp = top;
        top = top.next;
        return temp;
    }

    public boolean isEmpty() {
        return top == null;
    }

    // Traverses the linked list to display all transactions
    public void display() {
        Transaction current = top;
        if (current == null) {
            System.out.println("  No transactions yet.");
            return;
        }
        while (current != null) {
            System.out.println("  -> " + current.toString());
            current = current.next;
        }
    }

    /**
     * Finds and displays the top K largest expenses using a Min-Heap (based on Transaction objects).
     * @param k The number of expenses to find (e.g., 3)
     */
    public void viewTopExpenses(int k) {
        // 1. Create a Min-Heap that stores the entire Transaction object.
        // The Comparator tells the heap to compare objects based on their 'amount' field.
        PriorityQueue<Transaction> topExpenses = new PriorityQueue<>(
                (t1, t2) -> Integer.compare(t1.amount, t2.amount)
        );

        // 2. Traverse the stack (linked list) non-destructively
        Transaction current = top;
        while (current != null) {
            if (current.type.equals("Expense")) {
                // 3. Add the entire Transaction object to the heap
                topExpenses.add(current);

                // 4. If heap is too big, remove the smallest item
                if (topExpenses.size() > k) {
                    topExpenses.poll(); // .poll() removes the Transaction with the smallest amount
                }
            }
            current = current.next; // Move to the next transaction
        }

        // 5. Display the results
        if (topExpenses.isEmpty()) {
            System.out.println("  No expenses found.");
            return;
        }

        // Poll and store the transactions (they will come out smallest amount first)
        List<Transaction> results = new ArrayList<>();
        while (!topExpenses.isEmpty()) {
            results.add(topExpenses.poll());
        }

        // Print in reverse (largest first) in the new format
        for (int i = results.size() - 1; i >= 0; i--) {
            Transaction tx = results.get(i);
            System.out.println("  " + tx.amount + " " + tx.category);
        }
    }
}

/**
 * Node for the Expense Category Tree.
 * Each node holds its name and a list of its children.
 */
class CategoryNode {
    String categoryName;
    List<CategoryNode> children;

    public CategoryNode(String name) {
        this.categoryName = name;
        this.children = new ArrayList<>();
    }

    public void addChild(CategoryNode child) {
        this.children.add(child);
    }

    public boolean isLeaf() {
        return this.children.isEmpty();
    }
}

/**
 * Holds all data for a single user.
 * This class encapsulates all personal data for privacy.
 */
class User {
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

/**
 * Manages all financial logic by managing User objects.
 * This is the main "controller" of the application.
 */
class FinanceManager {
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

/**
 * Main class to run the menu-driven Personal Finance Management System.
 */
public class FinanceSystem {

    /**
     * Helper method for safe integer input with try-catch.
     */
    public static int getValidIntInput(Scanner sc, String prompt) {
        int value;
        while (true) {
            System.out.print(prompt);
            try {
                value = sc.nextInt();
                sc.nextLine(); // Consume newline
                break;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a valid number.");
                sc.nextLine(); // Clear bad input
            }
        }
        return value;
    }

    /**
     * Helper method for safe double input with try-catch.
     */
    public static double getValidDoubleInput(Scanner sc, String prompt) {
        double value;
        while (true) {
            System.out.print(prompt);
            try {
                value = sc.nextDouble();
                sc.nextLine(); // Consume newline
                break;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a valid number.");
                sc.nextLine(); // Clear bad input
            }
        }
        return value;
    }

    /**
     * Helper method for safe, non-empty string input.
     */
    public static String getValidStringInput(Scanner sc, String prompt) {
        String input;
        while (true) {
            System.out.print(prompt);
            input = sc.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("Input cannot be empty. Please try again.");
            } else {
                break;
            }
        }
        return input;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        FinanceManager manager = new FinanceManager();
        ArrayList<String> people = new ArrayList<>();

        manager.addPerson("Vihaan", 40000);
        people.add("Vihaan");
        manager.addPerson("Dev", 50000);
        people.add("Dev");
        manager.addPerson("Jiya", 30000);
        people.add("Jiya");
        manager.addPerson("Tara", 45000);
        people.add("Tara");

        while (true) {
            System.out.println("\n--- Personal Finance System ---");
            System.out.println("--- Personal Menu ---");
            System.out.println("1. Add Income");
            System.out.println("2. Add Personal Expense");
            System.out.println("3. View Personal Report");
            System.out.println("4. Undo Last Personal Transaction");
            System.out.println("5. Redo Last Personal Transaction");
            System.out.println("6. View Top 3 Expenses");
            System.out.println("--- Group Menu ---");
            System.out.println("7. Add Shared Expense");
            System.out.println("8. View Group Balances");
            System.out.println("--- System ---");
            System.out.println("9. Add New User");
            System.out.println("10. Exit");

            int choice = getValidIntInput(sc, "Enter choice: ");

            if (choice < 1 || choice > 10) {
                System.out.println("Invalid choice! Please enter a number between 1 and 10.");
                continue;
            }

            if (choice == 10) {
                System.out.println("Exiting...");
                break;
            }

            if (choice == 9) { // Add User
                String name = getValidStringInput(sc, "Enter new user's name: ");
                int income = getValidIntInput(sc, "Enter " + name + "'s initial income: ");
                manager.addPerson(name, income);
                people.add(name);
                continue;
            }

            if (choice == 7) { // Add Shared Expense
                manager.handleAddSharedExpense(sc, people);
                continue;
            }

            if (choice == 8) { // View Group Balances
                manager.viewGroupBalances();
                continue;
            }

            // All other actions (1-6) are personal and require a person
            System.out.println("Select Person for this action:");
            for (int i = 0; i < people.size(); i++) {
                System.out.println((i + 1) + ". " + people.get(i));
            }
            int personChoice = getValidIntInput(sc, "Choose person (1-" + people.size() + "): ");
            String person = manager.getPersonByChoice(people, personChoice);
            if (person == null) {
                System.out.println("Invalid person choice!");
                continue;
            }

            switch (choice) {
                case 1: // Add Income
                    int inc = getValidIntInput(sc, "Enter income amount: ");
                    manager.addIncome(person, inc);
                    break;
                case 2: // Add Personal Expense
                    manager.handleAddExpense(person, sc);
                    break;
                case 3: // View Personal Report
                    manager.viewReport(person);
                    break;
                case 4: // Undo
                    manager.undoLastTransaction(person);
                    break;
                case 5: // Redo
                    manager.redoLastTransaction(person);
                    break;
                case 6: // View Top 3 Expenses
                    manager.handleViewTopExpenses(person, 3);
                    break;
            }
        }
        sc.close();
    }
}
