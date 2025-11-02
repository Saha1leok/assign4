// Implement TopologicalSort: Kahn's algorithm and helper to expand component order
package org.example.graph.topo;

import org.example.graph.common.Graph;
import org.example.graph.metrics.Metrics;

import java.util.*;

/**
 * Topological ordering utilities (Kahn's algorithm).
 */
public class TopologicalSort {

    /**
     * Returns a topological order of nodes in a DAG using Kahn's algorithm.
     * If the graph has a cycle, returns an empty list.
     */
    public static List<Integer> kahnOrder(Graph g, Metrics metrics) {
        int n = g.size();
        int[] indeg = new int[n];
        for (int u = 0; u < n; u++) {
            for (Graph.Edge e : g.neighbors(u)) {
                indeg[e.to]++;
                if (metrics != null) metrics.incrementCounter("kahn_edges_counted");
            }
        }
        Deque<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) if (indeg[i] == 0) q.add(i);
        List<Integer> order = new ArrayList<>();
        while (!q.isEmpty()) {
            int u = q.removeFirst();
            order.add(u);
            if (metrics != null) metrics.incrementCounter("kahn_pops");
            for (Graph.Edge e : g.neighbors(u)) {
                indeg[e.to]--;
                if (metrics != null) metrics.incrementCounter("kahn_relax");
                if (indeg[e.to] == 0) {
                    q.addLast(e.to);
                    if (metrics != null) metrics.incrementCounter("kahn_pushes");
                }
            }
        }
        if (order.size() != n) {
            // cycle detected
            return Collections.emptyList();
        }
        return order;
    }

    /**
     * Given SCC components and a topological order of component indices, produce an ordering of original tasks.
     */
    public static List<Integer> orderOriginalTasks(List<List<Integer>> components, List<Integer> compTopOrder) {
        List<Integer> res = new ArrayList<>();
        for (int compIdx : compTopOrder) {
            List<Integer> comp = components.get(compIdx);
            // components are expected to be internally sorted; append
            for (int v : comp) res.add(v);
        }
        return res;
    }
}

