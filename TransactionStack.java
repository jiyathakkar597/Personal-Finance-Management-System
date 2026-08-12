import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Custom Stack implemented using a Linked List.
 * Used for the Undo/Redo history stacks.
 */
public class TransactionStack {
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
