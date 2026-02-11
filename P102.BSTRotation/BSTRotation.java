/**
 * Class to rotate nodes in a BST
 */
public class BSTRotation<T extends Comparable<T>> extends BinarySearchTree_Placeholder<T>{
    
    // Initialize empty tree
    public BSTRotation() {
        root = null;
    }

    /**
     * Performs the rotation operation on the provided nodes within this tree.
     * When the provided child is a left child of the provided parent, this
     * method will perform a right rotation. When the provided child is a right
     * child of the provided parent, this method will perform a left rotation.
     *
     * @param child is the node being rotated from child to parent position 
     * @param parent is the node being rotated from parent to child position
     */
    protected void rotate(BinaryNode<T> child, BinaryNode<T> parent) {
        // Checks that child and parent are valid
        if (child == null || parent == null) {throw new NullPointerException("child or parent cannot be null");}
        if (child.getUp() != parent) {throw new IllegalArgumentException("parent is not child's parent node");}


        if (child.isRightChild()) {
            // If parent is root, child becomes root
            if (parent == root) {
                root = child;
                child.setUp(null);
            } else {
                // If parent is not root, child and parent swap places
                if (parent.isRightChild()) {
                    parent.getUp().setRight(child);
                } else {
                    parent.getUp().setLeft(child);
                }
                child.setUp(parent.getUp());
            }
            // For left rotation, left child of child becomes right child of parent, set up pointers accordingly
            if (child.getLeft() != null) {
                child.getLeft().setUp(parent);
            }
            parent.setRight(child.getLeft());
            child.setLeft(parent);
            parent.setUp(child);
        } else {
            if (parent == root) {
                root = child;
                child.setUp(null);
            } else {
                // Once again, if parent is not root, child and parent swap places
                if (parent.isRightChild()) {
                    parent.getUp().setRight(child);
                } else {
                    parent.getUp().setLeft(child);
                }
                child.setUp(parent.getUp());
            }
            // For right rotation, right child of child becomes left child of parent
            if (child.getRight() != null) {
                child.getRight().setUp(parent);
            }
            parent.setLeft(child.getRight());
            child.setRight(parent); 
            parent.setUp(child);
        }
    }

    // Test for left and right rotations
    public boolean test1() {
        boolean allPass = true;

        BSTRotation test = new BSTRotation();

        BinaryNode originalRoot = new BinaryNode(10);
        BinaryNode left = new BinaryNode(5);
        BinaryNode right = new BinaryNode(15);
        test.root = originalRoot;
        test.root.setLeft(left);
        test.root.setRight(right);
        left.setUp(test.root);
        right.setUp(test.root);
        
        test.rotate(left, test.root);

        allPass &= test.root == left;
        allPass &= test.root.getRight() == originalRoot;
        allPass &= test.root.getRight().getRight() == right;

        test.rotate(right, originalRoot);

        allPass &= test.root == left;
        allPass &= test.root.getRight() == right;
        allPass &= test.root.getRight().getLeft() == originalRoot;

        return allPass;
    }

    // Tests root and nonroot rotations
    public boolean test2() {
        boolean allPass = true;

        BSTRotation test = new BSTRotation();

        BinaryNode originalRoot = new BinaryNode(10);
        BinaryNode left = new BinaryNode(5);
        BinaryNode right = new BinaryNode(15);
        BinaryNode rightLeft = new BinaryNode(12);
        test.root = originalRoot;
        test.root.setLeft(left);
        test.root.setRight(right);
        right.setLeft(rightLeft);
        left.setUp(test.root);
        right.setUp(test.root);
        rightLeft.setUp(right);

        test.rotate(rightLeft, right);

        allPass &= test.root == originalRoot;
        allPass &= test.root.getRight() == rightLeft;
        allPass &= test.root.getRight().getRight() == right;

        test.rotate(rightLeft, originalRoot);

        allPass &= test.root == rightLeft;
        allPass &= test.root.getRight() == right;
        allPass &= test.root.getLeft() == originalRoot;
        allPass &= test.root.getLeft().getLeft() == left;

        return allPass;
    }

    // Tests and manually checks rotation with multiple shared children
    public boolean test3() {
        boolean allPass = true;

        BSTRotation test = new BSTRotation();

        BinaryNode originalRoot = new BinaryNode(10);
        BinaryNode rootLeft = new BinaryNode(5);
        BinaryNode left = new BinaryNode(15);
        BinaryNode mid = new BinaryNode(20);
        BinaryNode right = new BinaryNode(25);
        BinaryNode leftLeft = new BinaryNode(13);
        BinaryNode leftRight = new BinaryNode(16);
        BinaryNode rightLeft = new BinaryNode(22);
        BinaryNode rightRight = new BinaryNode(28);


        test.root = originalRoot;
        test.root.setLeft(rootLeft);
        test.root.setRight(mid);
        mid.setLeft(left);
        mid.setRight(right);
        left.setLeft(leftLeft);
        left.setRight(leftRight);
        right.setLeft(rightLeft);
        right.setRight(rightRight);

        rootLeft.setUp(test.root);
        mid.setUp(test.root);
        left.setUp(mid);
        right.setUp(mid);
        leftLeft.setUp(left);
        leftRight.setUp(left);
        rightLeft.setUp(right);
        rightRight.setUp(right);

        test.rotate(left, mid);

        allPass &= test.root == originalRoot;
        allPass &= test.root.getRight() == left;
        allPass &= test.root.getRight().getLeft() == leftLeft;
        allPass &= test.root.getRight().getRight() == mid;
        allPass &= test.root.getRight().getRight().getLeft() == leftRight;
        allPass &= test.root.getRight().getRight().getRight() == right;
        allPass &= test.root.getRight().getRight().getRight().getLeft() == rightLeft;
        allPass &= test.root.getRight().getRight().getRight().getRight() == rightRight;

        test.rotate(left, originalRoot);

        allPass &= test.root == left;
        allPass &= test.root.getLeft() == originalRoot;
        allPass &= test.root.getLeft().getLeft() == rootLeft;
        allPass &= test.root.getLeft().getRight() == leftLeft;
        allPass &= test.root.getRight() == mid;
        allPass &= test.root.getRight().getLeft() == leftRight;
        allPass &= test.root.getRight().getRight() == right;
        allPass &= test.root.getRight().getRight().getLeft() == rightLeft;
        allPass &= test.root.getRight().getRight().getRight() == rightRight;

        return allPass;
    }
}