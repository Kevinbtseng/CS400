import java.util.Iterator;
import java.util.Stack;
import java.util.NoSuchElementException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * This class extends RedBlackTree into a tree that supports iterating over the values it
 * stores in sorted, ascending order.
 */
public class RBTreeIterable<T extends Comparable<T>>
        extends RedBlackTree<T> implements IterableSortedCollection<T> {
    
    private Comparable<T> min = null;
    private Comparable<T> max = null;

    /**
     * Allows setting the start (minimum) value of the iterator. When this method is called,
     * every iterator created after it will use the minimum set by this method until this method
     * is called again to set a new minimum value.
     *
     * @param min the minimum for iterators created for this tree, or null for no minimum
     */
    public void setIteratorMin(Comparable<T> min) {
        this.min = min;
    }

    /**
     * Allows setting the stop (maximum) value of the iterator. When this method is called,
     * every iterator created after it will use the maximum set by this method until this method
     * is called again to set a new maximum value.
     *
     * @param max the maximum for iterators created for this tree, or null for no maximum
     */
    public void setIteratorMax(Comparable<T> max) {
        this.max = max; 
    }

    /**
     * Returns an iterator over the values stored in this tree. The iterator uses the
     * start (minimum) value set by a previous call to setIteratorMin, and the stop (maximum)
     * value set by a previous call to setIteratorMax. If setIteratorMin has not been called
     * before, or if it was called with a null argument, the iterator uses no minimum value
     * and starts with the lowest value that exists in the tree. If setIteratorMax has not been
     * called before, or if it was called with a null argument, the iterator uses no maximum
     * value and finishes with the highest value that exists in the tree.
     */
    public Iterator<T> iterator() {
        return (new TreeIterator<T>(root, min, max));
    }

    /**
     * Nested class for Iterator objects created for this tree and returned by the iterator method.
     * This iterator follows an in-order traversal of the tree and returns the values in sorted,
     * ascending order.
     */
    protected static class TreeIterator<R extends Comparable<R>> implements Iterator<R> {

        // stores the start point (minimum) for the iterator
        Comparable<R> min = null;
        // stores the stop point (maximum) for the iterator
        Comparable<R> max = null;
        // stores the stack that keeps track of the inorder traversal
        Stack<BinaryNode<R>> stack = null;

        /**
         * Constructor for a new iterator if the tree with root as its root node, and
         * min as the start (minimum) value (or null if no start value) and max as the
         * stop (maximum) value (or null if no stop value) of the new iterator.
         * Time complexity should be O(log n).
         *
         * @param root root node of the tree to traverse
         * @param min  the minimum value that the iterator will return
         * @param max  the maximum value that the iterator will return
         */
        public TreeIterator(BinaryNode<R> root, Comparable<R> min, Comparable<R> max) {
            this.min = min;
            this.max = max;
            this.stack = new Stack<BinaryNode<R>>();
            updateStack(root);
        }

        /**
         * Helper method for initializing and updating the stack. This method both
         * - finds the next data value stored in the tree (or subtree) that is between
         * start(minimum) and stop(maximum) point (including start and stop points
         * themselves), and
         * - builds up the stack of ancestor nodes that contain values between
         * start(minimum) and stop(maximum) values (including start and stop values
         * themselves) so that those nodes can be visited in the future.
         *
         * @param node the root node of the subtree to process
         */
        private void updateStack(BinaryNode<R> node) {
            if (node == null) {
                return;
            }
            if (min != null && node.getData().compareTo((R)min) < 0) {
                updateStack(node.getRight());
            }
            else {
                stack.push(node);
                updateStack(node.getLeft());
            }
        }

        /**
         * Returns true if the iterator has another value to return, and false otherwise.
         */
        public boolean hasNext() {
            if (stack.isEmpty()) {
                return false;
            }
            if (max != null && stack.peek().getData().compareTo((R)max) > 0) {
                return false;
            }
            return true;
        }

        /**
         * Returns the next value of the iterator.
         * Amortized time complexity should be O(1).
         * Worst case time complexity should be O(log n).
         * Do not implement this method by linearly walking through the
         * entire tree from the smallest element until the start bound is reached.
         * That process should occur only once during construction of the
         * iterator object.
         *
         * @throws NoSuchElementException if the iterator has no more values to return
         */
        public R next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            BinaryNode<R> next = stack.pop();
            R result = next.getData();
            if (next.getRight() != null) {
                updateStack(next.getRight());
            }
            return result;
        }
    }

    /**
     * Test to check iterator min with integers
     */
    @Test
    public void IterTest1() {
        RBTreeIterable<Integer> tree = new RBTreeIterable<>();

        tree.insert(25);
        tree.insert(15);
        tree.insert(20);
        tree.insert(5);
        tree.insert(10);

        tree.setIteratorMin(10);

        Iterator<Integer> iterator = tree.iterator();

        assertEquals(10, iterator.next());
        assertEquals(15, iterator.next());
        assertEquals(20, iterator.next());
        assertEquals(25, iterator.next());
    }

    /**
     * Test to check iterator max with strings
     */
    @Test
    public void IterTest2() {
        RBTreeIterable<String> tree = new RBTreeIterable<>();

        tree.insert("b");
        tree.insert("a");
        tree.insert("d");
        tree.insert("c");
        tree.insert("e");

        tree.setIteratorMax("c");

        Iterator<String> iterator = tree.iterator();

        assertEquals("a", iterator.next());
        assertEquals("b", iterator.next());
        assertEquals("c", iterator.next());
    }

    /**
     * Test to check iterator min and max
     */
    @Test
    public void IterTest3() {
        RBTreeIterable<Integer> tree = new RBTreeIterable<>();

        tree.insert(25);
        tree.insert(15);
        tree.insert(20);
        tree.insert(5);
        tree.insert(15);
        tree.insert(10);
        tree.insert(20);

        tree.setIteratorMin(10);
        tree.setIteratorMax(20);

        Iterator<Integer> iterator = tree.iterator();

        assertEquals(10, iterator.next());
        assertEquals(15, iterator.next());
        assertEquals(15, iterator.next());
        assertEquals(20, iterator.next());
        assertEquals(20, iterator.next());
    }
}
