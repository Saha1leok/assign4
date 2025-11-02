package org.example.graph.scc;

import org.example.graph.common.Graph;
import org.example.graph.metrics.Metrics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tarjan's algorithm for Strongly Connected Components (SCC).
 * <p>
 * Usage:
 *  - instantiate with a directed Graph and a Metrics collector
 *  - call {@link #run()} to obtain the list of components (each is a list of node indices)
 *  - call {@link #buildCondensation()} to get the component id mapping and the condensation DAG
 */
public class SCC {
    private final Graph g;
    private final Metrics metrics;

    private int time = 0;
    private int[] disc;
    private int[] low;
    private boolean[] onStack;
    private java.util.Deque<Integer> stack;
    private final List<List<Integer>> components = new ArrayList<>();

    public SCC(Graph g, Metrics metrics) {
        this.g = g;
        this.metrics = metrics;
    }

    /**
     * Run Tarjan's algorithm and return list of strongly connected components.
     * Each component is a list of vertex indices (sorted ascending inside component).
     */
    public List<List<Integer>> run() {
        int n = g.size();
        disc = new int[n];
        low = new int[n];
        onStack = new boolean[n];
        stack = new java.util.ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            if (disc[i] == 0) dfs(i);
        }
        return components;
    }

    private void dfs(int u) {
        disc[u] = ++time;
        low[u] = disc[u];
        stack.push(u);
        onStack[u] = true;
        metrics.incrementCounter("dfs_visits");

        for (Graph.Edge e : g.neighbors(u)) {
            metrics.incrementCounter("dfs_edges");
            int v = e.to;
            if (disc[v] == 0) {
                dfs(v);
                low[u] = Math.min(low[u], low[v]);
            } else if (onStack[v]) {
                low[u] = Math.min(low[u], disc[v]);
            }
        }

        if (low[u] == disc[u]) {
            List<Integer> comp = new ArrayList<>();
            int w;
            do {
                w = stack.pop();
                onStack[w] = false;
                comp.add(w);
            } while (w != u);
            Collections.sort(comp);
            components.add(comp);
        }
    }

    /**
     * Build condensation graph (component id for each node and condensed Graph)
     * @return pair: componentId array (length n) and condensation Graph
     */
    public Condensation buildCondensation() {
        if (components.isEmpty()) run();
        int n = g.size();
        int c = components.size();
        int[] compId = new int[n];
        for (int i = 0; i < c; i++) {
            for (int v : components.get(i)) compId[v] = i;
        }
        Graph cond = new Graph(c, true);
        for (int u = 0; u < n; u++) {
            for (Graph.Edge e : g.neighbors(u)) {
                int v = e.to;
                int cu = compId[u];
                int cv = compId[v];
                if (cu != cv) {
                    // Keep edge weight as-is; multiple edges between components may exist.
                    cond.addEdge(cu, cv, e.weight);
                }
            }
        }
        return new Condensation(compId, cond, components);
    }

    /**
     * Condensation helper: holds mapping node -> component id, condensation DAG, and component lists.
     */
    public static class Condensation {
        public final int[] compId;
        public final Graph condGraph;
        public final List<List<Integer>> components;

        public Condensation(int[] compId, Graph condGraph, List<List<Integer>> components) {
            this.compId = compId;
            this.condGraph = condGraph;
            this.components = components;
        }
    }
}
