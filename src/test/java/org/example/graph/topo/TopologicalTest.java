package org.example.graph.topo;

import org.example.graph.common.Graph;
import org.example.graph.metrics.Metrics;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TopologicalTest {
    @Test
    public void testChainDAG() {
        Graph g = new Graph(5, true);
        // chain 0->1->2->3->4
        g.addEdge(0,1,1);
        g.addEdge(1,2,1);
        g.addEdge(2,3,1);
        g.addEdge(3,4,1);

        Metrics m = new Metrics();
        List<Integer> order = TopologicalSort.kahnOrder(g, m);
        assertEquals(List.of(0,1,2,3,4), order);
        // counters: we expect at least some pops/pushes
        assertTrue(m.getCounter("kahn_pops") > 0);
    }
}

