import java.io.IOException;
import java.io.FileReader;
import java.io.BufferedReader;
import java.util.List;
import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.TreeMap;

public class Backend implements BackendInterface {

    private GraphADT<String, Double> graph;
    protected List<String> nodes; // Protected for use in tests

    public Backend(GraphADT<String, Double> graph) {
        this.graph = graph;
        this.nodes = new ArrayList<String>();
    }

    /**
     * Loads data from a dot file into graph
     */
    @Override
    public void loadGraphData(String filename) throws IOException {
        // Clear graph if already populated
        if (!nodes.isEmpty()) {
            for (String node : nodes) {
                graph.removeNode(node); 
            }
            nodes.clear();
        }

        try {
            BufferedReader reader = new BufferedReader(new FileReader(filename));
            String line = reader.readLine();

            while (line != null) {
                line = line.trim();

                // Skips first and last lines
                if (line.contains("digraph") || line.contains("}")) {
                    line = reader.readLine();
                    continue;
                }

                // 1st. Before splits, "Amsterdam" -> "Cologne" [minutes=157];

                // 2nd. split = [ "Amsterdam" , "Cologne" [minutes=157]; ]
                String[] split = line.split("->");
                
                // 3rd. split = [ "Amsterdam" , "Cologne" [minutes=157]; ]
                //      splitDestination = [ "Cologne" , 157]; ]
                String[] splitDestination = split[1].split("\\[minutes="); // regex for [minutes=, need '\\'(string literal) since '[' is an expression in regex

                // 4th. Remove unneeded characters: origin = "Amsterdam", destination = "Cologne", minutes = 157
                String origin = split[0].replace("\"", "").trim();
                String destination = splitDestination[0].replace("\"", "").trim();
                String minutes = splitDestination[1].replace("];", "");

                graph.insertNode(origin);
                graph.insertNode(destination);
                graph.insertEdge(origin, destination, Double.parseDouble(minutes));

                // Add nodes to nodes list if not already there
                if (!nodes.contains(origin)) {
                    nodes.add(origin);
                }
                if (!nodes.contains(destination)) {
                    nodes.add(destination);
                }

                line = reader.readLine();
            }
        } catch (IOException e) {
            throw new IOException("File not found");
        }
    }

    @Override
    public List<String> getListOfAll() {
        return nodes;
    }

    @Override
    public List<String> findLocationsOnShortestPath(String start, String end) {
        try {
            return graph.shortestPathData(start, end);
        } catch (NoSuchElementException e) {
            return new ArrayList<String>();
        }
    }

    @Override
    public List<Double> findTimesOnShortestPath(String start, String end) {
        List<String> paths = findLocationsOnShortestPath(start, end);
        List<Double> time = new ArrayList<>();

        for (int i = 0; i < paths.size() - 1; i++) {
            // Caculates distances from i to i + 1 and adds to time
            time.add(graph.getEdge(paths.get(i), paths.get(i + 1)));
        }
        return time;
    }

    @Override
    public List<String> getTenClosestLocations(String start) {
        // Check if start node is in graph
        if (!nodes.contains(start) || graph.getNodeCount() == 0) {
            throw new NoSuchElementException();
        }

        // TreeMap stores values in key, values pairs in order of key.
        // For this case, key = distance, value = node/name of city, sorted by distance
        // Similar to python dicts, but ordered and sorted
        TreeMap<Double, String> distances = new TreeMap<>();

        for (String node : nodes) {
            if (!node.equals(start)) {
                try {
                    double cost = graph.shortestPathCost(start, node);
                    distances.put(cost, node);
                } catch (NoSuchElementException e) {
                    continue;
                }
            }
        }

        if (distances.isEmpty()) {
            throw new NoSuchElementException();
        }

        List<String> locations = new ArrayList<>();

        for (String node : distances.values()) {
            locations.add(node);
            if (locations.size() == 10) {
                break;
            }
        }
        
        return locations;
    }
}