import java.util.Scanner;

/**
 * Main entry point for running the CS400 Project 1: Game Records Leaderboard app.
 */
public class App {
    public static void main(String[] args) {
        RBTreeIterable<GameRecord> tree = new RBTreeIterable<>();
        Backend backend = new Backend(tree);
        Scanner in = new Scanner(System.in);
        Frontend frontend = new Frontend(in,backend);

        System.out.println("Welcome to the Leaderboards");
        System.out.println("==================");

        frontend.runCommandLoop();

        System.out.println();
        System.out.println("====================");
        System.out.println("Thanks, and Goodbye.");
    }
}
