import java.util.Scanner;
import java.util.List;
import java.io.IOException;

/**
 * Frontend for Game Leaderboard
 */
public class Frontend implements FrontendInterface { 

    Scanner in;
    BackendInterface backend;
    private Integer low = null;
    private Integer high = null;
    private boolean isRunning = true;

    public Frontend(Scanner in, BackendInterface backend) {
        this.in = in;
        this.backend = backend;

    }

    /**
     * Continually runs command loop until user enters "quit"
     */
    @Override
    public void runCommandLoop() {

        String input;
        showCommandInstructions();

        while(isRunning) {
            input = in.nextLine();
            try {
                processSingleCommand(input);
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }       
        }
    }

    /**
     * Prints out possible commands and their syntax
     */
    @Override
    public void showCommandInstructions() {
        System.out.println("submit NAME CONTINENT SCORE DAMAGE_TAKEN DAMAGE_GIVEN COMPLETION_TIME");
        System.out.println("submit multiple FILEPATH");
        System.out.println("score MAX");
        System.out.println("score MIN to MAX");
        System.out.println("time TIME");
        System.out.println("show MAX_COUNT");
        System.out.println("show least damage");
        System.out.println("help");
        System.out.println("quit");
    }
    
    /**
     * Processes command entered by user
     * 
     * @param command input from user
     */
    @Override
    public void processSingleCommand(String command) {
        // Check if command is null or whitespace
        if (command == null || command.isEmpty()) {
            System.out.println("Command is null/incomplete");
            return;
        }

        // Split command into words in an array for easy access
        String[] commands = command.split(" ");

        String firstWord = commands[0];

        if (firstWord.equals("submit")) { // If first word is "submit"
            if (commands[1].equals("multiple") && commands.length == 3) { // If second word is "multiple"
                try {
                    // Then read data from file
                    String fileName = commands[2];
                    backend.readData(fileName);
                } catch (IOException e) {
                    System.out.println("File not found");
                }
            } else if (commands.length == 7) {
                // If not, then submit a single record, which is the word "submit" + 6 fields
                try {
                    // Fields to be parsed into a GameRecord
                    String name = commands[1];
                    GameRecord.Continent continent = GameRecord.Continent.valueOf(commands[2]);
                    int score = Integer.parseInt(commands[3]);
                    int damageTaken = Integer.parseInt(commands[4]);
                    int damageGiven = Integer.parseInt(commands[5]);
                    String completionTime = commands[6];

                    // Check if completion time is in correct format with regex
                    if (completionTime.matches("\\d{3}:\\d{2}:\\d{2}")) { // \\d{n} matches n digits (hhh:mm:ss)
                        // If so, add record
                        backend.addRecord(new GameRecord(name, continent, score, damageTaken, damageGiven, completionTime));
                    } else {
                        System.out.println("Completion time must be in the format hhh:mm:ss");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Score, damage taken, and damage given must all be integers");
                } catch (IllegalArgumentException e) {
                    System.out.println("Continent is invalid");
                } catch (NullPointerException e) {
                    System.out.println("Command is null/incomplete");
                }
            } else {
                System.out.println("Command is null/incomplete");
            }
        } else if (firstWord.equals("score")) { // If first word is "score"
            if (commands.length == 2) {
                // Second word is the max score the user wants
                try {
                    // Sets low to null (unbounded), high to MAX, in order to access later with command "show"
                    low = null;
                    high = Integer.parseInt(commands[1]); // MAX
                    // Sets range, but doesn't print
                    backend.getAndSetRange(low, high);
                } catch (NumberFormatException e) {
                    System.out.println("Score must be an integer");
                }
            } else if (commands.length == 4 && commands[2].equals("to")) {
                // If command if 4 words, then it must be "score MIN to MAX"
                try {
                    // Sets low to min, high to max
                    low = Integer.parseInt(commands[1]); // MIN
                    high = Integer.parseInt(commands[3]); // MAX

                    // If low is less than high, then set range
                    if (low < high) {
                        backend.getAndSetRange(low, high);
                    } else {
                        // If low is greater than high, then print error
                        System.out.println("Low score cannot be greater than high score");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Score must be an integer");
                }
            } else {
                System.out.println("Command is null/incomplete");
            }
        } else if (firstWord.equals("time")) { // If first word is "time"
            if (commands.length == 2) {
                // Check if time is in correct format
                String time = commands[1];
                if (time.matches("\\d{3}:\\d{2}:\\d{2}")) { // hhh:mm:ss
                    backend.applyAndSetFilter(time);
                } else {
                    System.out.println("Time must be in the format hhh:mm:ss");
                }
            } else {
                System.out.println("Command is null/incomplete");
            }
        } else if (firstWord.equals("show")) { // If first word is "show"
            if (commands.length == 1) {
                // And no other words
                List<String> results = backend.getAndSetRange(low, high);
                for (String result: results) {
                    // Print all results
                    System.out.println(result);
                }
            } else if (commands.length == 2) { // If second word is the MAX_COUNT
                try {
                    int max = Integer.parseInt(commands[1]); // MAX_COUNT
                    List<String> results = backend.getAndSetRange(low, high); // Fetch results with saved "low" and "high"
                    // If there are less results than MAX_COUNT, then set MAX_COUNT to number of results
                    if (results.size() < max) { 
                        max = results.size();
                    } 
                    // Print MAX_COUNT results
                    for (int i = 0; i < max; i++) {
                        System.out.println(results.get(i));
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Max count must be an integer");
                }
            } else if (commands.length == 3) {
                // If second word is "least" and third word is "damage"
                if (commands[1].equals("least") && commands[2].equals("damage")) {
                    // Print results from getTopTen
                    List<String> results = backend.getTopTen();
                    for (String result: results) {
                        System.out.println(result);
                    }
                } else {
                    System.out.println("Command is null/incomplete");
                }
            } else {
                System.out.println("Command is null/incomplete");
            }
        } else if (firstWord.equals("help") && commands.length == 1) {
            // If first word is "help", print instructions again
            showCommandInstructions();
        } else if (firstWord.equals("quit") && commands.length == 1) {
            // If first word is "quit", set isRunning to false, ending command loop
            isRunning = false;
        } else {
            // Otherwise, print error
            System.out.println("Command is null/incomplete");
        }
    }
}
