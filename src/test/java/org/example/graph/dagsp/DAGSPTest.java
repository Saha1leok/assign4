package org.example.graph.dagsp;

import org.example.graph.common.Graph;
import org.example.graph.metrics.Metrics;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DAGSPTest {
    @Test
    public void testShortestAndLongest() {
        Graph g = new Graph(6, true);
        // DAG: 0->1(2), 0->2(3), 1->3(4), 2->3(1), 3->4(2), 3->5(5)
        g.addEdge(0,1,2);
        g.addEdge(0,2,3);
        g.addEdge(1,3,4);
        g.addEdge(2,3,1);
        g.addEdge(3,4,2);
        g.addEdge(3,5,5);

        Metrics m = new Metrics();
        DAGShortestPaths.Result sp = DAGShortestPaths.shortestPaths(g,0,m);
        assertEquals(0, sp.dist[0]);
        assertEquals(2, sp.dist[1]);
        assertEquals(3, sp.dist[2]);
        assertEquals(4, sp.dist[3]); // via 0->2->3 (3+1)
        assertEquals(6, sp.dist[4]);
        assertEquals(9, sp.dist[5]);

        DAGShortestPaths.Result lp = DAGShortestPaths.longestPaths(g,0,m);
        // longest to 5 should be 0->1->3->5 = 2+4+5 =11
        assertEquals(11, lp.dist[5]);
        List<Integer> path = DAGShortestPaths.reconstructPath(lp.parent,5);
        assertEquals(List.of(0,1,3,5), path);
    }
}
