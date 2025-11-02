package org.example.graph.dagsp;

import org.example.graph.common.Graph;
import org.example.graph.metrics.Metrics;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class EmptyAndSingleNodeTest {
    @Test
    public void testSingleNode() {
        Graph g = new Graph(1, true);
        Metrics m = new Metrics();
        DAGShortestPaths.Result sp = DAGShortestPaths.shortestPaths(g, 0, m);
        assertEquals(0, sp.dist[0]);
        DAGShortestPaths.Result lp = DAGShortestPaths.longestPaths(g, 0, m);
        assertEquals(0, lp.dist[0]);
    }

    @Test
    public void testEmptyGraph() {
        Graph g = new Graph(0, true);
        Metrics m = new Metrics();
        // For empty graph, methods should not throw; distances arrays will be length 0
        DAGShortestPaths.Result sp = DAGShortestPaths.shortestPaths(g, 0, m);
        assertEquals(0, sp.dist.length);
    }
}

