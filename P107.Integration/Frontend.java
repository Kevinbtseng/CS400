import java.util.Scanner;
import java.util.List;
import java.io.IOException;

/**
 * Frontend for Game Leaderboard
 */
public class Frontend implements FrontendInterface { 

    private Scanner in;
    private BackendInterface backend;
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

        while(isRunning && in.hasNextLine()) {
            input = in.nextLine();
            try {
                processSingleCommand(input);
            } catch (Exception e) {
                System.out.println("Invalid command, type 'help' for instructions");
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
        if (command == null || command.trim().isEmpty()) {
            System.out.println("Command is null/incomplete");
            return;
        }

        // Split command into words in an array for easy access
        String[] commands = command.trim().split("\\s+");

        if (commands.length == 0) {
            System.out.println("Command is null/incomplete");
            return;
        }

        String firstWord = commands[0];

        switch (firstWord.toLowerCase()) {
            case "submit":
                handleSubmitCommand(commands);
                break;

            case "score":
                handleScoreCommand(commands);
                break;

            case "time":
                handleTimeCommand(commands);
                break;

            case "show":
                handleShowCommand(commands);
                break;

            case "help":
                showCommandInstructions();
                break;

            case "quit":
                isRunning = false;
                break;

            default:
                System.out.println("Command is null/incomplete");
                break;
        }
    }

    private void handleSubmitCommand(String[] commands) {
        switch (commands.length) {
            case 3: // submit multiple FILEPATH
                if (commands[1].toLowerCase().equals("multiple")) {
                    try {
                        String fileName = commands[2];
                        backend.readData(fileName);
                    } catch (IOException e) {
                        System.out.println("File not found");
                    }
                } else {
                    System.out.println("Command is null/incomplete");
                }
                break;

            case 7: // submit NAME CONTINENT SCORE DAMAGE_TAKEN DAMAGE_GIVEN COMPLETION_TIME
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
                break;
            default:
                System.out.println("""
Command is null/incomplete:
    submit NAME CONTINENT SCORE DAMAGE_TAKEN DAMAGE_GIVEN COMPLETION_TIME
    submit multiple FILEPATH
""");
                break;
        }
    }

    private void handleScoreCommand(String[] commands) {
        switch (commands.length) {
            case 2: // score MAX
                try {
                    // Sets low to null (unbounded), high to MAX, in order to access later with command "show"
                    low = null;
                    high = Integer.parseInt(commands[1]); // MAX
                    // Sets range, but doesn't print
                    backend.getAndSetRange(low, high);
                } catch (NumberFormatException e) {
                    System.out.println("Score must be an integer");
                }
                break;

            case 4: // score MIN to MAX
                if (commands[2].toLowerCase().equals("to")) {
                    try {
                        // Sets low to min, high to max
                        low = Integer.parseInt(commands[1]); // MIN
                        high = Integer.parseInt(commands[3]); // MAX

                        // If low is less than or equal to high, then set range
                        if (low <= high) {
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
                break;

            default:
                System.out.println("Command is null/incomplete");
                break;
        }
    }

    private void handleTimeCommand(String[] commands) {
        if (commands.length == 2) { // time TIME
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
    }

    private void handleShowCommand(String[] commands) {
        switch (commands.length) {
            case 1: // show
                List<String> results1 = backend.getAndSetRange(low, high);
                for (String result: results1) {
                    // Print all results
                    System.out.println(result);
                }
                break;
        
            case 2: // show MAX_COUNT
                try {
                    int max = Integer.parseInt(commands[1]); // MAX_COUNT
                    if (max <= 0) {
                        System.out.println("Max count cannot be negative");
                        break;
                    }
                    List<String> results2 = backend.getAndSetRange(low, high); // Fetch results with saved "low" and "high"
                    // If there are less results than MAX_COUNT, then set MAX_COUNT to number of results
                    if (results2.size() < max) { 
                        max = results2.size();
                    } 
                    // Print MAX_COUNT results
                    for (int i = 0; i < max; i++) {
                        System.out.println(results2.get(i));
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Max count must be an integer");
                }
                break;

            case 3: // show least damage
                // If second word is "least" and third word is "damage"
                if (commands[1].toLowerCase().equals("least") && commands[2].toLowerCase().equals("damage")) {
                    // Print results from getTopTen
                    List<String> results3 = backend.getTopTen();
                    for (String result: results3) {
                        System.out.println(result);
                    }
                } else {
                    System.out.println("Command is null/incomplete");
                }
                break;

            default:
                System.out.println("Command is null/incomplete");
                break;
        }
    }
}
