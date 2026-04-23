import java.util.LinkedList;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class HashTableMap<KeyType, ValueType> implements MapADT<KeyType, ValueType> {
    protected class Pair {
        public KeyType key;
        public ValueType value;

        public Pair(KeyType key, ValueType value) {
            this.key = key;
            this.value = value;
        }
    }

    protected LinkedList<Pair>[] table = null;
    
    @SuppressWarnings("unchecked")
    public HashTableMap(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException();
        }
        table = (LinkedList<Pair>[]) new LinkedList[capacity];
    }

    public HashTableMap() {
        this(8);
    }

    @Override
    public void put(KeyType key, ValueType value) throws IllegalArgumentException {
        if (key == null) {
            throw new NullPointerException();
        }

        int index = Math.abs(key.hashCode()) % table.length;

        LinkedList<Pair> pairs = table[index];

        if (pairs == null) {
            pairs = new LinkedList<Pair>();
            table[index] = pairs;
        }

        for (Pair pair : pairs) {
            if (pair.key.equals(key)) {
                throw new IllegalArgumentException();
            }
        }

        pairs.add(new Pair(key, value));
        if ((double) getSize() / table.length >= 0.75) {
            resize();
        }
    }

    @Override
    public boolean containsKey(KeyType key) {
        if (key == null) {
            throw new NullPointerException();
        }
        int index = Math.abs(key.hashCode()) % table.length;

        LinkedList<Pair> pairs = table[index];

        if (pairs == null) {
            return false;
        } 

        for (Pair pair : pairs) {
            if (pair.key.equals(key)) {
                return true;
            }
        }
        return false;
        
    }

    @Override
    public ValueType get(KeyType key) throws NoSuchElementException {
        if (key == null) {
            throw new NullPointerException();
        }

        int index = Math.abs(key.hashCode()) % table.length;

        LinkedList<Pair> pairs = table[index];

        if (pairs == null) {
            throw new NoSuchElementException();
        }

        for (Pair pair : pairs) {
            if (pair.key.equals(key)) {
                return pair.value;
            }
        }
        
        throw new NoSuchElementException();
    }

    @Override
    public ValueType remove(KeyType key) throws NoSuchElementException {
        if (key == null) {
            throw new NullPointerException();
        }

        int index = Math.abs(key.hashCode()) % table.length;

        LinkedList<Pair> pairs = table[index];

        if (pairs == null) {
            throw new NoSuchElementException();
        } 

        for (int i = 0; i < pairs.size(); i++) {
            Pair pair = pairs.get(i);
            if (pair.key.equals(key)) {
                ValueType value = pair.value;
                pairs.remove(i);
                return value;
            }
        }
        
        throw new NoSuchElementException();
    }

    @Override
    public void clear() {
        for (int i = 0; i < table.length; i++) {
            if (table[i] != null) {
                table[i].clear();
            }
        }
    }

    @Override
    public int getSize() {
        int count = 0;
        for (LinkedList<Pair> pairs : table) {
            if (pairs != null) {
                count += pairs.size();
            }
        }
        return count;
    }

    @Override 
    public int getCapacity() {
        return table.length;
    }

    @Override 
    public List<KeyType> getKeys() {
        List<KeyType> keys = new LinkedList<>();

        for (LinkedList<Pair> pairs : table) {
            if (pairs == null) {
                continue;
            }
            for (Pair pair : pairs) {
                keys.add(pair.key);
            }
        }

        return keys;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        LinkedList<Pair>[] oldTable = table;

        table = (LinkedList<Pair>[]) new LinkedList[oldTable.length * 2];

        for (LinkedList<Pair> pairs : oldTable) {
            if (pairs != null) {
                for (Pair pair : pairs) {
                    int index = Math.abs(pair.key.hashCode()) % table.length;

                    if (table[index] == null) {
                        table[index] = new LinkedList<Pair>();
                    }

                    table[index].add(pair);
                }
            }
        }
    }

    @Test 
    public void test1() {
        HashTableMap<String, Integer> map = new HashTableMap<>();

        map.put("a", 1);
        map.put("b", 2);

        assertEquals(1, map.get("a"));
        assertEquals(2, map.get("b"));

        assertEquals(2, map.getSize());
    }

    @Test 
    public void test2() {
        HashTableMap<String, Integer> map = new HashTableMap<>();

        map.put("a", 1);
        map.put("b", 2);

        assertTrue(map.containsKey("a"));
        assertTrue(map.containsKey("b"));

        map.remove("b");

        assertTrue(map.containsKey("a"));
        assertFalse(map.containsKey("b"));
        assertEquals(1, map.getSize());
    }

    @Test
    public void test3() {
        HashTableMap<String, Integer> map = new HashTableMap<>();

        map.put("a", 1);
        map.put("b", 2);

        map.clear();

        assertFalse(map.containsKey("a"));
        assertFalse(map.containsKey("b"));
        assertEquals(0, map.getSize());
    }

    @Test
    public void test4() {
        HashTableMap<String, Integer> map = new HashTableMap<>(4);

        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        assertEquals(8, map.getCapacity());
    }

    @Test
    public void test5() {
        HashTableMap<String, Integer> map = new HashTableMap<>();

        map.put("a", 1);
        map.put("b", 2);

        List<String> keys = map.getKeys();
        assertTrue(keys.contains("a"));
        assertTrue(keys.contains("b"));
        assertEquals(2, keys.size());
    }
}