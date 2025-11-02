package org.example.graph.dagsp;

import org.example.graph.common.Graph;
import org.example.graph.metrics.Metrics;
import org.example.graph.topo.TopologicalSort;

import java.util.*;

/**
 * Shortest and longest path algorithms on a DAG (edge-weight model).
 * We choose edge-weight model for this assignment: each edge has a duration/weight.
 */
public class DAGShortestPaths {

    public static class Result {
        public final long[] dist;
        public final int[] parent;

        public Result(long[] dist, int[] parent) {
            this.dist = dist;
            this.parent = parent;
        }
    }

    private static final long INF = Long.MAX_VALUE / 4;

    public static Result shortestPaths(Graph g, int source, Metrics metrics) {
        int n = g.size();
        if (n == 0) {
            return new Result(new long[0], new int[0]);
        }
        if (source < 0 || source >= n) {
            throw new IllegalArgumentException("source out of range: " + source);
        }
        long[] dist = new long[n];
        Arrays.fill(dist, INF);
        int[] parent = new int[n];
        Arrays.fill(parent, -1);
        dist[source] = 0;

        List<Integer> topo = TopologicalSort.kahnOrder(g, metrics);
        if (topo.isEmpty()) return new Result(dist, parent); // not a DAG

        for (int u : topo) {
            if (dist[u] == INF) continue;
            for (Graph.Edge e : g.neighbors(u)) {
                if (metrics != null) metrics.incrementCounter("dagsp_relaxations");
                if (dist[e.to] > dist[u] + e.weight) {
                    dist[e.to] = dist[u] + e.weight;
                    parent[e.to] = u;
                }
            }
        }
        return new Result(dist, parent);
    }

    public static Result longestPaths(Graph g, int source, Metrics metrics) {
        int n = g.size();
        if (n == 0) {
            return new Result(new long[0], new int[0]);
        }
        if (source < 0 || source >= n) {
            throw new IllegalArgumentException("source out of range: " + source);
        }
        long[] dist = new long[n];
        Arrays.fill(dist, Long.MIN_VALUE / 4);
        int[] parent = new int[n];
        Arrays.fill(parent, -1);
        dist[source] = 0;

        List<Integer> topo = TopologicalSort.kahnOrder(g, metrics);
        if (topo.isEmpty()) return new Result(dist, parent); // not a DAG

        for (int u : topo) {
            if (dist[u] == Long.MIN_VALUE / 4) continue;
            for (Graph.Edge e : g.neighbors(u)) {
                if (metrics != null) metrics.incrementCounter("dagsp_relaxations");
                if (dist[e.to] < dist[u] + e.weight) {
                    dist[e.to] = dist[u] + e.weight;
                    parent[e.to] = u;
                }
            }
        }
        return new Result(dist, parent);
    }

    public static List<Integer> reconstructPath(int[] parent, int target) {
        if (target < 0) return Collections.emptyList();
        List<Integer> path = new ArrayList<>();
        int cur = target;
        while (cur != -1) {
            path.add(cur);
            cur = parent[cur];
        }
        Collections.reverse(path);
        return path;
    }
}
