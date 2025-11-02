package org.example.graph.io;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.example.graph.common.Graph;

import java.io.FileReader;
import java.io.Reader;

/**
 * Loads graph data from a JSON file with structure similar to tasks.json in the assignment.
 */
public class JsonGraphLoader {
    public static class GraphData {
        public final Graph graph;
        public final int source;
        public final String weightModel;

        public GraphData(Graph graph, int source, String weightModel) {
            this.graph = graph;
            this.source = source;
            this.weightModel = weightModel;
        }
    }

    public static GraphData loadFromFile(String path) throws Exception {
        Gson gson = new Gson();
        try (Reader r = new FileReader(path)) {
            JsonObject obj = gson.fromJson(r, JsonObject.class);
            boolean directed = obj.has("directed") && obj.get("directed").getAsBoolean();
            int n = obj.get("n").getAsInt();
            Graph g = new Graph(n, directed);
            JsonArray edges = obj.getAsJsonArray("edges");
            if (edges != null) {
                for (JsonElement je : edges) {
                    JsonObject e = je.getAsJsonObject();
                    int u = e.get("u").getAsInt();
                    int v = e.get("v").getAsInt();
                    long w = e.has("w") ? e.get("w").getAsLong() : 1L;
                    g.addEdge(u, v, w);
                }
            }
            int source = obj.has("source") ? obj.get("source").getAsInt() : 0;
            String wm = obj.has("weight_model") ? obj.get("weight_model").getAsString() : "edge";
            return new GraphData(g, source, wm);
        }
    }
}

