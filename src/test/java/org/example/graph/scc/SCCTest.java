package org.example.graph.scc;

import org.example.graph.common.Graph;
import org.example.graph.metrics.Metrics;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SCCTest {
    @Test
    public void testSmallGraph() {
        Graph g = new Graph(5, true);
        // cycle 0->1->2->0 and edge 3->4
        g.addEdge(0,1,1);
        g.addEdge(1,2,1);
        g.addEdge(2,0,1);
        g.addEdge(3,4,1);

        Metrics m = new Metrics();
        SCC scc = new SCC(g, m);
        List<List<Integer>> comps = scc.run();
        // expect 3 components: {0,1,2}, {3}, {4} (order may vary)
        assertEquals(3, comps.size());
        boolean foundBig=false, found3=false, found4=false;
        for (List<Integer> c : comps) {
            if (c.size() == 3) foundBig = true;
            if (c.size() == 1 && c.contains(3)) found3 = true;
            if (c.size() == 1 && c.contains(4)) found4 = true;
        }
        assertTrue(foundBig && found3 && found4);
    }
}

