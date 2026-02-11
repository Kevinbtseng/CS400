import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.util.Scanner;

public class FrontendTests {

    /**
     * Tests manually submitting a record, which is hardcoded to "ne0nVandal"
     */
    @Test
    public void roleTest1() {
        TextUITester tester = new TextUITester("submit Player AFRICA 1 1 1 111:11:11\nshow\nquit");

        Scanner in = new Scanner(System.in);

        Backend_Placeholder backend = new Backend_Placeholder(new Tree_Placeholder());

        Frontend frontend = new Frontend(in, backend);

        frontend.runCommandLoop();

        String output = tester.checkOutput();

        assertTrue(output.contains("ne0nVandal"), "Output should contain ne0nVandal"); 
        assertTrue(output.contains("speedRoyalty"), "Output should contain speedRoyalty");
        assertTrue(output.contains("xXxgamer47xXx"), "Output should contain xXxgamer47xXx");
        assertTrue(output.contains("v0idt3mp0"), "Output should contain v0idt3mp0");
    }

    /**
     * Tests submitting a file, which is hardcoded to submit one record with the name "voidR1fter".
     * Also tests wheteher score correctly filters out records
     */
    @Test
    public void roleTest2() {
        TextUITester tester = new TextUITester("submit multiple aaa\nscore 50882 to 50884\nshow\nquit");

        Scanner in = new Scanner(System.in);

        Backend_Placeholder backend = new Backend_Placeholder(new Tree_Placeholder());

        Frontend frontend = new Frontend(in, backend);

        frontend.runCommandLoop();

        String output = tester.checkOutput();

        assertTrue(output.contains("voidR1fter"), "Output should contain voidR1fter");
        assertFalse(output.contains("speedRoyalty"), "Output should not contain speedRoyalty");
        assertFalse(output.contains("xXxgamer47xXx"), "Output should not contain xXxgamer47xXx");
        assertFalse(output.contains("v0idt3mp0"), "Output should not contain v0idt3mp0");
    }

    /**
     * Tests whether time filter, which should just return getTopTen, and show MAX_COUNT works correctly
     */
    @Test
    public void roleTest3() {
        TextUITester tester = new TextUITester("time 123:12:12\nshow 2\nquit");

        Scanner in = new Scanner(System.in);

        Backend_Placeholder backend = new Backend_Placeholder(new Tree_Placeholder());

        Frontend frontend = new Frontend(in, backend);

        frontend.runCommandLoop();

        String output = tester.checkOutput();

        assertTrue(output.contains("speedRoyalty"), "Output should contain speedRoyalty");
        assertTrue(output.contains("xXxgamer47xXx"), "Output should contain xXxgamer47xXx");
        assertFalse(output.contains("v0idt3mp0"), "Output should not contain v0idt3mp0");
        
    }
}