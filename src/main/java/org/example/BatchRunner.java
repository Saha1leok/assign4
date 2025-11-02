package org.example;

import org.example.graph.io.JsonGraphLoader;
import org.example.graph.metrics.Metrics;
import org.example.graph.scc.SCC;
import org.example.graph.dagsp.DAGShortestPaths;
import org.example.graph.scc.SCC.Condensation;
import org.example.graph.common.Graph;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.List;

/**
 * Batch runner: iterate over data/*.json, run SCC/topo/DAG-SP pipeline, and emit CSV of metrics.
 * Run with: mvn exec:java -Dexec.mainClass=org.example.BatchRunner
 */
public class BatchRunner {
    public static void main(String[] args) throws Exception {
        File dataDir = new File("data");
        if (!dataDir.exists() || !dataDir.isDirectory()) {
            System.err.println("data/ directory not found");
            return;
        }
        File out = new File("metrics_results.csv");
        try (PrintWriter pw = new PrintWriter(new FileWriter(out))) {
            pw.println("dataset,n,edges,components,cond_nodes,elapsed_ns,dfs_visits,dfs_edges,kahn_pops,kahn_pushes,dagsp_relaxations,critical_length");
            File[] files = dataDir.listFiles((d, name) -> name.endsWith(".json"));
            if (files == null) return;
            for (File f : files) {
                try {
                    System.out.println("Processing " + f.getName());
                    JsonGraphLoader.GraphData gd = JsonGraphLoader.loadFromFile(f.getPath());
                    Graph g = gd.graph;
                    Metrics metrics = new Metrics();
                    metrics.startTimer();
                    SCC scc = new SCC(g, metrics);
                    List<List<Integer>> comps = scc.run();
                    Condensation cond = scc.buildCondensation();
                    metrics.stopTimer();

                    Graph condG = cond.condGraph;
                    // run DAG SPs
                    int source = 0;
                    try { source = Math.max(0, Math.min(cond.compId.length - 1, cond.compId[gd.source])); } catch (Exception ignored) {}
                    metrics.startTimer();
                    DAGShortestPaths.Result sp = DAGShortestPaths.shortestPaths(condG, source, metrics);
                    DAGShortestPaths.Result lp = DAGShortestPaths.longestPaths(condG, source, metrics);
                    metrics.stopTimer();

                    long critical = Long.MIN_VALUE;
                    for (long v : lp.dist) if (v > critical) critical = v;

                    int edgesCount = 0;
                    for (int u = 0; u < g.size(); u++) edgesCount += g.neighbors(u).size();
                    pw.printf("%s,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d\n",
                            f.getName(), g.size(), edgesCount, comps.size(), condG.size(), metrics.getElapsedNanos(),
                            metrics.getCounter("dfs_visits"), metrics.getCounter("dfs_edges"),
                            metrics.getCounter("kahn_pops"), metrics.getCounter("kahn_pushes"),
                            metrics.getCounter("dagsp_relaxations"), critical == Long.MIN_VALUE ? 0 : critical);
                } catch (Exception ex) {
                    System.err.println("Failed processing " + f.getName() + ": " + ex.getMessage());
                }
            }
        }
        System.out.println("Wrote metrics_results.csv");
    }
}

