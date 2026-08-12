/**
 * Represents a single transaction node for the linked list.
 * This class acts as the "Node" for our custom stack.
 */
public class Transaction {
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
