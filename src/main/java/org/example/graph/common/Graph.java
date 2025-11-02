package org.example.graph.common;

import java.util.ArrayList;
import java.util.List;

/**
 * Simple directed (or undirected) weighted graph representation.
 * Uses adjacency lists. Edge weights are long to support total durations.
 *
 * Public API: construct with number of nodes and directed flag, call
 * {@link #addEdge(int,int,long)} and {@link #neighbors(int)}.
 */
public class Graph {
    public static class Edge {
        public final int to;
        public final long weight;

        public Edge(int to, long weight) {
            this.to = to;
            this.weight = weight;
        }
    }

    private final int n;
    private final List<List<Edge>> adj;
    private final boolean directed;

    public Graph(int n, boolean directed) {
        this.n = n;
        this.directed = directed;
        this.adj = new ArrayList<>(n);
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
    }

    public int size() {
        return n;
    }

    /**
     * Add an edge u->v with weight w. If the graph is undirected, also adds v->u.
     */
    public void addEdge(int u, int v, long w) {
        adj.get(u).add(new Edge(v, w));
        if (!directed) adj.get(v).add(new Edge(u, w));
    }

    /**
     * Returns adjacency list for node u. The returned list is mutable but
     * should be treated as read-only by callers to avoid accidental modifications.
     */
    public List<Edge> neighbors(int u) {
        return adj.get(u);
    }
}
