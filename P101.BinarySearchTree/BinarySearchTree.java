/**
 * A Binary Search Tree implementation 
 */
public class BinarySearchTree<T extends Comparable<T>> implements SortedCollection<T> {
    // Reference to root of the tree 
    protected BinaryNode<T> root;

    /**
     * Initializes an empty BST
     */
    public BinarySearchTree() {
        root = null;
    }

    /**
     * Inserts data into BST
     * Duplicates are stored into left subtree
     * @param data value to insert
     */
    @Override
    public void insert(T data) throws NullPointerException{
        if (data == null) {
            throw new NullPointerException("Data cannot be null");
        }

        // If tree is empty, data becomes root
        if (root == null) {
            root = new BinaryNode(data);
            return;
        }

        // Insert recursively
        insertHelper(new BinaryNode(data), root);
    }

    /**
     * Helper method to recursively insert
     * @param newNode the node to be inserted
     * @param subtree the subtree to traverse/insert at
     */
    protected void insertHelper(BinaryNode<T> newNode, BinaryNode<T> subtree) {
        T newData = newNode.getData();
        T subData = subtree.getData();

        // If newData is (lexicographically or numerically) less than subData...
        if (newData.compareTo(subData) <= 0) {
            if (subtree.getLeft() == null) {
                // Try to insert to the left
                subtree.setLeft(newNode);
                newNode.setUp(subtree);
            } else {
                // If left has element, recurse left
                insertHelper(newNode, subtree.getLeft());
            }
        } else {
            // if newData greater then subData...
            if (subtree.getRight() == null) {
                // Try to insert right
                subtree.setRight(newNode);
                newNode.setUp(subtree);
            } else {
                // If right has element, recurse right
                insertHelper(newNode, subtree.getRight());
            }
        }
    }

    /**
     * Checks to see if BST contains element 'find'
     * @param find element to search for
     * @return true if found, false if not
     */
    @Override
    public boolean contains(Comparable<T> find) {
        if (find == null) {
            throw new NullPointerException("Find cannot be null");
        }
        return containsHelper(find, root);
    }

    /**
     * Recursively searches for element 'find'
     * @param find element to search for
     * @param subtree the subtree to traverse through
     * @return true if found, false if not
     */
    public boolean containsHelper(Comparable<T> find, BinaryNode<T> subtree) {
        // If subtree is null, element not in BST
        if (subtree == null) {
            return false;
        }
        // If found, returns true
        if (find.equals(subtree.getData())) {
            return true;
        }
        // If find is less than the node of subtree, recurse left
        if (find.compareTo(subtree.getData()) <= 0) {
            return containsHelper(find, subtree.getLeft());
        } else {
            // If greater, recurse right
            return containsHelper(find, subtree.getRight());
        }
    }

    /**
     * @return size of BST
     */
    @Override
    public int size() {
        if (root == null) {
            return 0;
        }
        return sizeHelper(root);
    }

    /**
     * Helper method to recursively count number of nodes in BST
     * @param node node to count
     * @return size of BST
     */
    public int sizeHelper(BinaryNode<T> node) {
        if (node == null) {
            return 0;
        }
        // Count node, then count left and right subtrees
        return (1 + sizeHelper(node.getLeft()) + sizeHelper(node.getRight()));
    }

    /**
     * Checks to see if BST is empty
     * @return true if empty, false if not
     */
    @Override
    public boolean isEmpty() {
        return root == null;
    }

    /**
     * Sets BST to empty
     */
    @Override
    public void clear() {
        root = null;
    }


    /**
     * Test to create differently shaped BSTs
     */
    public boolean test1() {
        boolean allPass = true;

        BinarySearchTree<String> tree1 = new BinarySearchTree<>();
        tree1.insert("e");
        tree1.insert("d");
        tree1.insert("b");
        tree1.insert("a");
        tree1.insert("f");

        BinarySearchTree<String> tree2 = new BinarySearchTree<>();
        tree2.insert("b");
        tree2.insert("a");
        tree2.insert("d");
        tree2.insert("f");
        tree2.insert("e");
        allPass &= !(tree1.root.getData().equals(tree2.root.getData()));
        allPass &= !(tree1.root.getLeft().getData().equals(tree2.root.getLeft().getData()));
        allPass &= !(tree1.root.getRight().getData().equals(tree2.root.getRight().getData()));
        allPass &= (tree1.root.getLeft().getLeft() != null);
        allPass &= (tree2.root.getLeft().getLeft() == null);
        allPass &= (tree1.size() == tree2.size());
        allPass &= (tree1.size() == 5);

        return allPass;
    }
    
    /**
     * Test to find values within BSTs interior
     */
    public boolean test2() {
        boolean allPass = true;

        BinarySearchTree<Integer> tree = new BinarySearchTree<>();
        tree.insert(2);
        tree.insert(1);
        tree.insert(4);
        tree.insert(8);
        tree.insert(5);

        allPass &= tree.size() == 5;
        allPass &= tree.contains(2);
        allPass &= tree.contains(1);
        allPass &= tree.contains(4);
        allPass &= tree.contains(8);
        allPass &= tree.contains(5);
        return allPass;
    }

    /**
     * Test to ensure size and clear work with multiple trees worth of data
     */
    public boolean test3() {
        boolean allPass = true;

        BinarySearchTree<Integer> tree = new BinarySearchTree<>();

        allPass &= tree.size() == 0;

        tree.insert(5);

        allPass &= tree.size() == 1;

        tree.insert(3);
        tree.insert(2);
        tree.insert(8); 

        allPass &= tree.size() == 4;

        tree.clear();

        allPass &= tree.size() == 0;

        tree.insert(6);
        tree.insert(2);
        tree.insert(4); 
        tree.insert(5);
        tree.insert(9);
        tree.insert(8); 

        allPass &= tree.size() == 6;

        tree.clear();

        allPass &= tree.size() == 0;

        return allPass;
    }

    /**
     * Test to check duplicate insertion
     */
    public boolean test4() {
        boolean allPass = true;

        BinarySearchTree<Integer> tree = new BinarySearchTree<>();
        
        tree.insert(5);
        tree.insert(5);

        allPass &= (tree.root.getLeft().getData() == 5);

        return allPass;
    }
}