package org.example.graph.io;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.example.graph.common.Graph;

import java.io.FileWriter;
import java.io.Writer;
import java.util.Random;

/**
 * Simple dataset generator to create JSON graphs under the project's data/ directory.
 * Generates a directed graph with given n, edgeProbability and small integer weights.
 */
public class GraphGenerator {
    public static void generate(String path, int n, double edgeProb, long maxWeight, long seed) throws Exception {
        Random rnd = new Random(seed);
        JsonObject obj = new JsonObject();
        obj.addProperty("directed", true);
        obj.addProperty("n", n);
        JsonArray edges = new JsonArray();
        for (int u = 0; u < n; u++) {
            for (int v = 0; v < n; v++) {
                if (u == v) continue;
                if (rnd.nextDouble() < edgeProb) {
                    JsonObject e = new JsonObject();
                    e.addProperty("u", u);
                    e.addProperty("v", v);
                    e.addProperty("w", 1 + rnd.nextInt((int)Math.max(1, maxWeight)));
                    edges.add(e);
                }
            }
        }
        obj.add("edges", edges);
        obj.addProperty("source", 0);
        obj.addProperty("weight_model", "edge");

        try (Writer w = new FileWriter(path)) {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            gson.toJson(obj, w);
        }
    }

    public static void main(String[] args) throws Exception {
        // Example usage: generate 9 datasets automatically (small/medium/large variations)
        String base = "data/generated_";
        long seed = System.currentTimeMillis();
        generate(base + "small_sparse.json", 8, 0.08, 5, seed + 1);
        generate(base + "small_dense.json", 8, 0.4, 5, seed + 2);
        generate(base + "small_mixed.json", 10, 0.15, 5, seed + 3);

        generate(base + "medium_sparse.json", 14, 0.05, 10, seed + 4);
        generate(base + "medium_dense.json", 16, 0.3, 10, seed + 5);
        generate(base + "medium_mixed.json", 18, 0.12, 10, seed + 6);

        generate(base + "large_sparse.json", 28, 0.03, 20, seed + 7);
        generate(base + "large_dense.json", 30, 0.18, 20, seed + 8);
        generate(base + "large_mixed.json", 40, 0.08, 20, seed + 9);

        System.out.println("Generated datasets under data/ with seed=" + seed);
    }
}

