/**
 * Author: Maxwell Weston
 * Email: mdweston@wisc.edu
 * 
 * Class: CS 400 Spring 2026
 * Assignment: P103 RoleCode
 */
import java.io.IOException;
import java.util.List;
import java.io.FileReader;
import java.io.FileNotFoundException;
import java.util.Scanner;
import java.util.Iterator;
import java.util.ArrayList;

/**
 * Backend implementation for game scoreboard
 * @author Maxwell Weston
 */
public class Backend implements BackendInterface {

    protected RBTreeIterable tree;
    
    private String maxDisplayedTime = null;

    /**
     * Backend constructor, stores the tree passed
     * @param tree to which backend stores data
     */
    public Backend(IterableSortedCollection<GameRecord> tree) {
        this.tree = (RBTreeIterable)tree;
    }

    /** Add and stores the specified record to the tree. This will be used to store these records in order within your
     *  tree, and to retrieve them by score range in the getRange method.
     * @param record the game record to add
     */
	@Override
    public void addRecord(GameRecord record) {
        tree.insert(record);
    }

    /**
     * Loads data from the .csv file referenced by filename.
     * After reading records from the file, the records are inserted into
     * the tree passed to this backend's constructor. This will be used to store these records in order within your
     * tree, and to retrieve them by score range in the getRange method.
     * @param filename is the name of the csv file to load data from
     * @throws IOException when there is trouble finding/reading file
     */
	@Override
    public void readData(String filename) throws IOException {
        final int NAME_COL = 0;
        final int LOCATION_COL = 1;
        final int SCORE_COL = 2;
        final int DAMAGETAKEN_COL = 3;
        final int DAMAGEGIVEN_COL = 4;
        final int COMPLETIONTIME_COL = 5;

        FileReader reader;
        try {
            reader = new FileReader(filename);
        } catch (FileNotFoundException fnfe) {
            throw new IOException("File not found!");
        }

        Scanner fileIn = new Scanner(reader);
        fileIn.useDelimiter(",");

        // 0: name, 1: location, 2: score, 3: damageTaken, 4: damageGiven, 5: completionTime
        int[] columnNumbers = {-1, -1, -1, -1, -1, -1}; // init to -1 for error handling

        // Parse file format first, determine necessary data.

        String[] line;
        if (!fileIn.hasNext()) {
            fileIn.close();
            throw new IOException("File empty!");
        } else {
            // Split input into String array Line
            line = fileIn.nextLine().split(",");
        }

        for (int column = 0; column < line.length; column++) {
            switch (line[column]) {
                case "name":
                    columnNumbers[NAME_COL] = column;
                    break;
                case "continent":
                    columnNumbers[LOCATION_COL] = column;
                    break;
                case "score":
                    columnNumbers[SCORE_COL] = column;
                    break;
                case "damage_taken":
                    columnNumbers[DAMAGETAKEN_COL] = column;
                    break;
                case "damage_given":
                    columnNumbers[DAMAGEGIVEN_COL] = column;
                    break;
                case "completion_time":
                    columnNumbers[COMPLETIONTIME_COL] = column;
                    break;
            }
        }

        // Check that all fields are accounted for
        for (int i = 0; i < columnNumbers.length; i++) {
            // System.out.println(columnNumbers[i]);
            // If a column is -1 it has not been initialized
            if (columnNumbers[i] == -1) {
                fileIn.close();
                throw new IOException("File format: Invalid number of columns!");
            }
        }

		try {
			while (fileIn.hasNextLine()) {
				line = fileIn.nextLine().split(",");

				// Retrieves each field per column from the "line" array
				String name = line[columnNumbers[NAME_COL]];
				GameRecord.Continent location = GameRecord.Continent.valueOf(line[columnNumbers[LOCATION_COL]]);
				int score = Integer.parseInt(line[columnNumbers[SCORE_COL]]);
				int damageTaken = Integer.parseInt(line[columnNumbers[DAMAGETAKEN_COL]]);
				int damageGiven = Integer.parseInt(line[columnNumbers[DAMAGEGIVEN_COL]]);
				String completionTime = line[columnNumbers[COMPLETIONTIME_COL]];

				// Suggested by kbtseng -- checks value of completion time.
				if (!completionTime.matches("\\d{3}:\\d{2}:\\d{2}")) {
					throw new IllegalArgumentException("Invalid time!");
				}

				// Create new GameRecord from parsed data
				GameRecord data = new GameRecord(name, location, score,
                    damageTaken, damageGiven, completionTime);

            
				//System.out.println(data.getName() + data.getContinent() + data.getScore() + 
				//    data.getDamageTaken() +data.getDamageGiven() +data.getCompletionTime());

				tree.insert(data);
			}
        } catch (IllegalArgumentException iae) {
			// Catches parseInt and valueOf invalid input
			throw new IOException("File format: Invalid fields!" + iae.getMessage());
		}

        fileIn.close();
    }

    /**
     * Retrieves a list of names from the tree passed to the constructor.
     * The records should be ordered by the record's score, and fall within
     * the specified range of score values.  This score range will
     * also be used by future calls to filterRecords and getTopTen.
     *
     * If a completion time filter has been set using the filterRecords method
     * below, then only records that pass that filter should be included in the
     * list of names returned by this method.
     *
     * When null is passed as either the low or high argument to this method,
     * that end of the range is understood to be unbounded.  For example, a 
     * null argument for the high parameter means that there is no maximum 
     * score to include in the returned list.
     *
     * @param low is the minimum score of records in the returned list
     * @param high is the maximum score of records in the returned list
     * @return List of names for all records from low to high that pass any
     *     set filter, or an empty list when no such records can be found
     */
	@Override
    public List<String> getAndSetRange(Integer low, Integer high) {
        // Set high and low, as these are stored in the tree
        if (low != null) {
            GameRecord compareLow = new GameRecord("", GameRecord.Continent.EUROPE,
                low, 0, 0, "");

            tree.setIteratorMin(compareLow);
        } else {
            tree.setIteratorMin(null);
        }

        if (high != null) {
            GameRecord compareHigh = new GameRecord("", GameRecord.Continent.EUROPE,
                high, 0, 0, "");

            tree.setIteratorMax(compareHigh);
        } else {
            tree.setIteratorMax(null);
        }
        
        List<GameRecord> filteredRecords = retrieveFilteredList();
        
        ArrayList<String> filteredNames = new ArrayList<>();

        for (GameRecord record : filteredRecords) {
            filteredNames.add(record.getName());
        }

        return filteredNames;
    }

    /**
     * Retrieves a list of record names that have a completion time that is smaller than the specified
     * completion time.  
     * Similar to the getRange method: this list of record names should be ordered by the records'
     * score, and should only include records that fall within the specified
     * range of score values that was established by the most recent call
     * to getRange.  If getRange has not previously been called, then no low
     * or high score bound should be used.  The filter set by this method
     * will be used by future calls to the getRange and getTopTen methods.
     *
     * When null is passed as the completion time to this method, then no 
     * completion time filter should be used.  This clears the filter.
     *
     * @param completion time filters returned record names to only include records that
     *     have a completion time that are smaller than the specified value. Formatted hhh:mm:ss
	 *	   Only updates display time if the time inputted is valid, otherwise it is unchanged
     * @return List of names for records that meet this filter requirement and
     *     are within any previously set score range, or an empty list 
     *     when no such records can be found.
     */
	@Override
    public List<String> applyAndSetFilter(String time) {

		// Suggested by kbtseng -- checks value of completion time.
		if (time == null || time.matches("\\d{3}:\\d{2}:\\d{2}")) {
			maxDisplayedTime = time;
		}

		// Note: Null check not required as null values are allowed.
        
        List<GameRecord> filteredList = retrieveFilteredList();
        List<String> filteredNames = new ArrayList<>();
        
        for (GameRecord record : filteredList) {
        	filteredNames.add(record.getName());
        }
        
        return filteredNames;
    }

    /**
     * This method returns a list of record names representing the top
     * ten lowest damage taken records that both fall within any attribute range specified
     * by the most recent call to getRange, and conform to any filter set by
     * the most recent call to filteredRecords.  The order of the record names 
     * in this returned list is lowest to highest.
     *
     * If fewer than ten such records exist, return all of them.  And return an
     * empty list when there are no such records.
     *
     * @return List of ten lowest damage taken record names
     */
	@Override
    public List<String> getTopTen() {
    	final int TOP_X = 10;
    	
    	List<GameRecord> filteredList = retrieveFilteredList();
    	List<String> topX = new ArrayList<>();
    	
    	if (filteredList.size() == 0) {
    		return topX;
    	}
    	
    	Integer minDamage = null;
    	GameRecord minRecord = filteredList.get(0);
    	
    	// Find absolute minimum TOP_X times, add it to topX
    	for (int i = 0; i < TOP_X; i++) {
    		
    		// Stop iterating if empty list
    		if (filteredList.size() == 0) {
    			break;
    		}
    		
    		// Assume first element is min
    		minRecord = filteredList.get(0);
    		minDamage = minRecord.getDamageTaken();
    		
    		for (GameRecord record : filteredList) {
    			
    			// Find min damage taken
    			if (record.getDamageTaken() < minDamage) {
    				minDamage = record.getDamageTaken();
    				minRecord = record;
    			}
    			
    		}
    		
    		// Remove current minimum, add to topX
    		filteredList.remove(minRecord);
    		topX.add(minRecord.getName());
    	}
    	
        return topX;
    }
    
    /**
     * Retrieves and sorts list output from tree iterator by Score
     * Additionally applies min, max, and max time filters.
     * 
     * @return filteredRecords list, sorted by score and filtered.
     */
    private List<GameRecord> retrieveFilteredList() {
    	// Get filtered iterator from the tree and build a list of filtered records
        Iterator<GameRecord> rangeIterator = tree.iterator();
        ArrayList<GameRecord> filteredRecords = new ArrayList<GameRecord>();

        while (rangeIterator.hasNext()) {
            filteredRecords.add(rangeIterator.next());
        }
        
        // Sort the records by score and parse for names
        filteredRecords.sort(null);
        
        if (maxDisplayedTime != null) {
        	for (int i = 0; i < filteredRecords.size(); i++) {
            	if (filteredRecords.get(i).getCompletionTime().compareTo(maxDisplayedTime) > 0) {
            		filteredRecords.remove(filteredRecords.get(i));
            		i--;
            	}
            }
        }
        
        return filteredRecords;
    }
}
