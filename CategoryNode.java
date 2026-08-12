import java.util.ArrayList;
import java.util.List;

/**
 * Node for the Expense Category Tree.
 * Each node holds its name and a list of its children.
 */
public class CategoryNode {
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
