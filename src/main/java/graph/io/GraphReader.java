package graph.io;
/**
 * Utility class for reading graph data from a JSON file.
 * Input format includes number of nodes, list of directed weighted edges.
 * Output: Graph object ready for algorithm execution.
 */

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import graph.model.Edge;
import graph.model.Graph;

import java.io.FileReader;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

public class GraphReader {
    public static Graph readFromJson(String path) {
        try (FileReader reader = new FileReader(path)) {
            Gson gson = new Gson();
            JsonObject obj = gson.fromJson(reader, JsonObject.class);

            boolean directed = obj.get("directed").getAsBoolean();
            int n = obj.get("n").getAsInt();

            Graph graph = new Graph(n, directed);

            // Parse edges
            JsonArray edges = obj.getAsJsonArray("edges");
            for (JsonElement e : edges) {
                JsonObject eo = e.getAsJsonObject();
                int u = eo.get("u").getAsInt();
                int v = eo.get("v").getAsInt();
                double w = eo.get("w").getAsDouble();
                graph.addEdge(u, v, w);
            }

            return graph;
        } catch (Exception e) {
            throw new RuntimeException("Error reading JSON: " + e.getMessage(), e);
        }
    }
}
