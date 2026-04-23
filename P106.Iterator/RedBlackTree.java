import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
public class RedBlackTree<T extends Comparable<T>> extends BSTRotation<T> {

    public RedBlackTree() {
        root = null;
    }

    /**
     * Checks if a new red node in the RedBlackTree causes a red property violation
     * by having a red parent. If this is not the case, the method terminates without
     * making any changes to the tree. If a red property violation is detected, then
     * the method repairs this violation and any additional red property violations
     * that are generated as a result of the applied repair operation.
     * Using this method might cause nodes with a value equal to the value of one of
     * their ancestors to appear within the left and the right subtree of that ancestor,
     * even if the original insertion procedure consistently inserts such nodes into only
     * the left or the right subtree. But it will preserve the ordering of nodes within
     * the tree.
     * @param newNode a newly inserted red node, or a node turned red by previous repair
     */
    protected void ensureRedProperty(RedBlackNode<T> newNode) {
        if (newNode == null) {
            return;
        }

        RedBlackNode<T> parent = newNode.getUp();

        if (parent == null || parent.isBlackNode()) {
            return;
        }

        RedBlackNode<T> grandparent = parent.getUp();
        if (grandparent == null) {
            return;
        }

        // If parent is right side
        if (parent.isRightChild()) {
            // Then aunt is left
            RedBlackNode<T> aunt = grandparent.getLeft();
            // If aunt is red
            if (aunt != null && !aunt.isBlackNode()) {
                // Recolor aunt, parent, and grandparent
                aunt.flipColor();
                parent.flipColor();
                grandparent.flipColor();
                ensureRedProperty(grandparent);
            } else {
                // If aunt is black or null
                if (!newNode.isRightChild()) {
                    // And newNode is left child, rotate newNode and parent to be in a straight line
                    rotate(newNode, parent);    
                    newNode = parent;
                    parent = newNode.getUp();
                } 
                // Then rotate parent and grandparent and recolor
                rotate(parent, grandparent);
                parent.flipColor();
                grandparent.flipColor();
            }
        } else {
            // Then is parent is left, aunt is right
            RedBlackNode<T> aunt = grandparent.getRight();
            // If aunt is red
            if (aunt != null && !aunt.isBlackNode()) {
                // Recolor aunt, parent, and grandparent
                aunt.flipColor();
                parent.flipColor();
                grandparent.flipColor();
                ensureRedProperty(grandparent);
            } else {
                // If aunt is black or null
                if (newNode.isRightChild()) {
                    // And newNode is right child, rotate newNode and parent to be in a straight line
                    rotate(newNode, parent);
                    newNode = parent;
                    parent = newNode.getUp();
                } 
                // Then rotate parent and grandparent and recolor
                rotate(parent, grandparent);
                parent.flipColor();
                grandparent.flipColor();
            }
        }
        // If the root is red, recolor to black
        if (!((RedBlackNode<T>)this.root).isBlackNode()) {
            ((RedBlackNode<T>)this.root).flipColor();
        }
    }

    /**
     * Inserts a new node into the RedBlackTree.
     * @param data the value to be inserted
     */
    @Override 
    public void insert(T data) throws NullPointerException {
        if (data == null) {
            throw new NullPointerException("Data cannot be null");
        }

        RedBlackNode<T> toAdd = new RedBlackNode<T>(data);

        if (root == null) {
            root = toAdd;
            ((RedBlackNode<T>)this.root).isBlackNode = true;
            return;
        }

        //Inserts the new node
        insertHelper(toAdd, root);
        // And then recolors
        ensureRedProperty(toAdd);
        // Then sets the root to be black
        ((RedBlackNode<T>)this.root).isBlackNode = true;
    }

    // Test from quiz
    @Test 
    public void RBTest1() {
        RedBlackTree<Integer> tree = new RedBlackTree<>();
        tree.insert(3);
        tree.insert(16);
        tree.insert(4);
        tree.insert(17);
        tree.insert(1);
        tree.insert(5);
        tree.insert(18);

        RedBlackNode<Integer> treeRoot = (RedBlackNode<Integer>)tree.root;

        assertTrue(treeRoot.isBlackNode());
        assertTrue(treeRoot.getLeft().isBlackNode());
        assertFalse(treeRoot.getRight().isBlackNode());
        assertFalse(treeRoot.getLeft().getLeft().isBlackNode());
        assertTrue(treeRoot.getRight().getLeft().isBlackNode());
        assertTrue(treeRoot.getRight().getRight().isBlackNode());
        assertFalse(treeRoot.getRight().getRight().getRight().isBlackNode());
        assertEquals(treeRoot.toLevelOrderString(), "[ 4.b, 3.b, 16.r, 1.r, 5.b, 17.b, 18.r ]");
    }

    // Other test from quiz
    @Test
    public void RBTest2() {
        RedBlackTree<Integer> tree = new RedBlackTree<>();
        tree.insert(3);
        tree.insert(4);
        tree.insert(10);
        tree.insert(2);
        tree.insert(8);
        RedBlackNode<Integer> treeRoot = (RedBlackNode<Integer>)tree.root;
        assertTrue(treeRoot.isBlackNode());
        assertTrue(treeRoot.getLeft().isBlackNode());
        assertTrue(treeRoot.getRight().isBlackNode());
        assertFalse(treeRoot.getLeft().getLeft().isBlackNode());
        assertFalse(treeRoot.getRight().getLeft().isBlackNode());
        assertEquals(tree.root.toLevelOrderString(), "[ 4.b, 3.b, 10.b, 2.r, 8.r ]");
    }

    // Tests double rotation and recolor
    @Test
    public void RBTest3() {
        RedBlackTree<Integer> tree = new RedBlackTree<>();
        
        tree.insert(10);
        tree.insert(5);
        tree.insert(7);
        tree.insert(3);

        RedBlackNode<Integer> treeRoot = (RedBlackNode<Integer>)tree.root;
        assertTrue(treeRoot.isBlackNode());
        assertTrue(treeRoot.getLeft().isBlackNode());
        assertTrue(treeRoot.getRight().isBlackNode());
        assertFalse(treeRoot.getLeft().getLeft().isBlackNode());
        assertEquals(treeRoot.toLevelOrderString(), "[ 7.b, 5.b, 10.b, 3.r ]");

        
    }
}