package org.example;

import org.example.graph.common.Graph;
import org.example.graph.dagsp.DAGShortestPaths;
import org.example.graph.io.JsonGraphLoader;
import org.example.graph.metrics.Metrics;
import org.example.graph.scc.SCC;
import org.example.graph.topo.TopologicalSort;

import java.util.List;

/**
 * Small CLI to run the assignment pipeline on a JSON dataset.
 */
public class SchedulerApp {
    public static void main(String[] args) {
        String path = args != null && args.length > 0 ? args[0] : "data/tasks.json";
        try {
            System.out.println("Loading " + path);
            JsonGraphLoader.GraphData gd = JsonGraphLoader.loadFromFile(path);
            Graph g = gd.graph;
            Metrics metrics = new Metrics();

            // SCC
            SCC scc = new SCC(g, metrics);
            metrics.startTimer();
            List<List<Integer>> comps = scc.run();
            metrics.stopTimer();
            System.out.println("Found " + comps.size() + " components:");
            for (List<Integer> c : comps) {
                System.out.println(c + " (size=" + c.size() + ")");
            }

            // Condensation
            SCC.Condensation cond = scc.buildCondensation();
            Graph condG = cond.condGraph;
            System.out.println("Condensation graph has " + condG.size() + " nodes.");

            // Topological order on condensation
            List<Integer> compTopo = TopologicalSort.kahnOrder(condG, metrics);
            System.out.println("Topological order of components: " + compTopo);

            // Derived order of original tasks
            List<Integer> taskOrder = TopologicalSort.orderOriginalTasks(cond.components, compTopo);
            System.out.println("Derived order of original tasks after SCC compression: " + taskOrder);

            // DAG SP on condensation graph
            int source = 0;
            try { source = Math.max(0, Math.min(cond.compId.length - 1, cond.compId[gd.source])); } catch (Exception ignored) {}
            System.out.println("Using source component: " + source);

            metrics.startTimer();
            DAGShortestPaths.Result shortest = DAGShortestPaths.shortestPaths(condG, source, metrics);
            metrics.stopTimer();

            // Show shortest distances
            System.out.println("Shortest distances on condensation DAG from source component:");
            for (int i = 0; i < shortest.dist.length; i++) {
                System.out.println("comp " + i + " : " + shortest.dist[i]);
            }

            // Longest path (critical path)
            metrics.startTimer();
            DAGShortestPaths.Result longest = DAGShortestPaths.longestPaths(condG, source, metrics);
            metrics.stopTimer();
            long max = Long.MIN_VALUE;
            int argmax = -1;
            for (int i = 0; i < longest.dist.length; i++) {
                if (longest.dist[i] > max) {
                    max = longest.dist[i];
                    argmax = i;
                }
            }
            System.out.println("Critical path length on condensation DAG: " + max + ", endpoint component: " + argmax);
            List<Integer> compPath = DAGShortestPaths.reconstructPath(longest.parent, argmax);
            System.out.println("Critical path (components): " + compPath);
            // Map component path to representative original nodes (pick first node in each component)
            System.out.print("Critical path (original tasks - representative): ");
            for (int c : compPath) {
                List<Integer> comp = cond.components.get(c);
                System.out.print(comp.get(0) + " ");
            }
            System.out.println();

            System.out.println("Metrics: time(ns)=" + metrics.getElapsedNanos() + ", counters=" + metrics.allCounters());
        } catch (Exception ex) {
            System.err.println("Error running SchedulerApp: " + ex.getMessage());
            ex.printStackTrace(System.err);
        }
    }
}
