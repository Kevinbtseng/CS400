/**
 * Author: Maxwell Weston
 * Email: mdweston@wisc.edu
 * 
 * Class: CS 400 Spring 2026
 * Assignment: P103 RoleCode
 */
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Backend test suite, for each class in tandem.
 * @author Maxwell Weston
 */
public class BackendTests {
    /**
     * Test of readData method, ensures file handling and correct insertion.
     */
    @Test
    public void roleTest1() {
        Backend backend = new Backend(new Tree_Placeholder());

        try {
            backend.readData("records.csv");
        } catch (IOException ioe) {
            fail("Failed to open file!");
        }

        // This is the last entry in the file, used because the tree can only store one value.
        // If the tree is storing the last entry, the method works correctly.
        String name = "bobaGl1mm3r";
        GameRecord.Continent location = GameRecord.Continent.valueOf("EUROPE");
        int score = 112143;
        int damageTaken = 506;
        int damageGiven = 4691;
        String completionTime = "645:40:36";

        GameRecord testRecord = new GameRecord(name, location, score, damageTaken, 
                damageGiven, completionTime);

        GameRecord lastAdded = backend.tree.lastAddedGameRecord;

        compareRecords(lastAdded, testRecord);
    }

    /**
     * Tests each backend class that returns a list individually
     */
    @Test
    public void roleTest2() {
    	// TEST getAndSetRange BEGIN
        Backend backend = new Backend(new Tree_Placeholder());
        
        Integer scoreCeiling = 42050;
        Integer scoreFloor = null;
        
        List<String> filteredList = backend.getAndSetRange(scoreFloor, scoreCeiling);
        
        // Record with the lowest score in records, should be only record in list.
        String testName = "v0idt3mp0";
        
        assertTrue(filteredList.get(0).equals(testName), "Filter return mismatch!");
        
        scoreCeiling = null;
        scoreFloor = 48000;
        testName = "xXxgamer47xXx";
        
        filteredList = backend.getAndSetRange(scoreFloor, scoreCeiling);
        
        assertTrue(filteredList.get(0).equals(testName), "Filter return mismatch!");
        // TEST getAndSetRange END
        // TEST applyAndSetFilter BEGIN
        backend = new Backend(new Tree_Placeholder()); // Reset tree, delete old restrictions
        
        String maxTime  = "640:00:00";
        
        filteredList = backend.applyAndSetFilter(maxTime);
        
        assertTrue(filteredList.size() == 1, "Time filter return mismatch!");
        
        maxTime  = "650:00:00";
        
        filteredList = backend.applyAndSetFilter(maxTime);
        
        assertTrue(filteredList.size() == 2, "Time filter return mismatch!");
        
        maxTime  = "999:00:00";
        
        filteredList = backend.applyAndSetFilter(maxTime);
        
        assertTrue(filteredList.size() == 3, "Time filter return mismatch!");
        
        maxTime  = null;
        
        filteredList = backend.applyAndSetFilter(maxTime);
        
        assertTrue(filteredList.size() == 3, "Time filter return mismatch!");
        
        // TEST applyAndSetFilter END
        // TEST getTopTen BEGIN
        
        backend = new Backend(new Tree_Placeholder());
        
        filteredList = backend.getTopTen();
        
        // Order should go min -> max in terms of damage taken
        
        String minDmg = "xXxgamer47xXx"; // dmgTaken: 79
        String midDmg = "speedRoyalty"; // dmgTaken: 80
        String maxDmg = "v0idt3mp0"; // dmgTaken: 181
        
        assertTrue(filteredList.get(0).equals(minDmg), "getTopTen filter return mismatch!");
        
        assertTrue(filteredList.get(1).equals(midDmg), "getTopTen filter return mismatch!");
        
        assertTrue(filteredList.get(2).equals(maxDmg), "getTopTen filter return mismatch!");
        
        // TEST getTopTen END
    }
    
    /**
     * Tests backend classes returning lists in tandem, to form
     * lists with multiple parameters applied at once.
     * 
     * Disreguards order testing as this is tested in test 2.
     */
    @Test
    public void roleTest3() {
    	Backend backend = new Backend(new Tree_Placeholder());
    	
    	// Retrieving filtered list for comparison, tested in test 2
    	List<String> filteredList = backend.getAndSetRange(null, null);
    	
    	assertTrue(filteredList.size() == 3, "Range filter return mismatch!");
    	
    	
        Integer scoreCeiling = 48500;
        Integer scoreFloor = 43000;
        
        filteredList = backend.getAndSetRange(scoreFloor, scoreCeiling);
        
        assertTrue(filteredList.size() == 1, "Range filter return mismatch!");
        
        String maxTime = "635:00:00";
        
        // Compound filters together
        filteredList = backend.applyAndSetFilter(maxTime);
        
        assertTrue(filteredList.size() == 0, "Range and Time filter return mismatch!");
        
        scoreFloor = null;
        
        filteredList = backend.getAndSetRange(scoreFloor, scoreCeiling);
        
        assertTrue(filteredList.size() == 1, "Range and Time filter return mismatch!");
        
        maxTime = null;
        
        filteredList = backend.applyAndSetFilter(maxTime);
        
        assertTrue(filteredList.size() == 2, "Range and Time filter return mismatch!");
        
        filteredList = backend.getTopTen();
        
        assertTrue(filteredList.size() == 2, "Range and Time Top Ten filter return mismatch!");
        
    }
    
    /**
     * Tool to verify records match, uses assertion for JUnit testing
     * 
     * @param record1
     * @param record2
     */
    private static void compareRecords(GameRecord record1, GameRecord record2) {
    	assertTrue(record1 != null && record2 != null, "Game record mismatch!");

        assertTrue(record1.getScore() == record2.getScore(), 
        		"Game record mismatch! Is vs Should be: " 
                + record1.getScore() + " " + record2.getScore());

        assertTrue(record1.getDamageTaken() == record2.getDamageTaken(), 
        		"Game record mismatch!");

        assertTrue(record1.getDamageGiven() == record2.getDamageGiven(), 
        		"Game record mismatch!");

        assertTrue(record1.getContinent().equals(record2.getContinent()), 
        		"Game record mismatch!");

        assertTrue(record1.getName().equals(record2.getName()), 
        		"Game record mismatch!");

        assertTrue(record1.getCompletionTime().equals(record2.getCompletionTime()), 
        		"Game record mismatch!");
    }
}
