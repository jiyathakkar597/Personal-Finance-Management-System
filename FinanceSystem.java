import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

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
