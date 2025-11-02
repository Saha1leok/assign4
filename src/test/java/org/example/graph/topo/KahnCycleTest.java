package org.example.graph.topo;

import org.example.graph.common.Graph;
import org.example.graph.metrics.Metrics;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class KahnCycleTest {
    @Test
    public void testCycleDetected() {
        Graph g = new Graph(3, true);
        // 0->1->2->0 forms a cycle
        g.addEdge(0,1,1);
        g.addEdge(1,2,1);
        g.addEdge(2,0,1);

        Metrics m = new Metrics();
        List<Integer> order = TopologicalSort.kahnOrder(g, m);
        // Kahn should return empty list when cycle exists
        assertTrue(order.isEmpty());
    }
}

