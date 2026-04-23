import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class BackendTests {
    
    /**
     * Tests thats loading graph data works
     */
    @Test
    public void roleTest1() throws IOException {
        Graph_Placeholder graph = new Graph_Placeholder();
        Backend backend = new Backend(graph);

        List<String> nodes = backend.getListOfAll();
        assertTrue(0 == nodes.size());
        try {
            backend.loadGraphData("europeanRail.dot");
        } catch (IOException e) {
            assertFalse(true);
        }
        
        nodes = backend.getListOfAll();

        assertFalse(0 == nodes.size());
    }

    /**
     * Tests that finding shortest path and times works
     */
    @Test
    public void roleTest2() throws IOException {
        Graph_Placeholder graph = new Graph_Placeholder();
        Backend backend = new Backend(graph);

        List<String> path = backend.findLocationsOnShortestPath("Union South", "Computer Sciences and Statistics");

        assertFalse(path == null);
        assertTrue(path.contains("Union South"));
        assertTrue(path.contains("Computer Sciences and Statistics"));

        List<Double> times = backend.findTimesOnShortestPath("Union South", "Computer Sciences and Statistics");
        assertFalse(times == null);
        for (Double time : times) {
            assertTrue(time > 0);
        }
    }

    /**
     *  Tests that finding closest locations works
     */
    @Test
    public void roleTest3() throws IOException {
        Graph_Placeholder graph = new Graph_Placeholder();
        Backend backend = new Backend(graph);

        backend.nodes.addAll(graph.path);

        List<String> locations = backend.getTenClosestLocations("Union South");
        assertFalse(locations == null);

        assertFalse(locations.contains("Union South"));
        assertTrue(locations.contains("Computer Sciences and Statistics"));
        assertTrue(locations.contains("Weeks Hall for Geological Sciences"));
    }
}