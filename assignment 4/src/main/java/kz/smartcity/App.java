package kz.smartcity;

import kz.smartcity.data.GraphLoader;
import kz.smartcity.graph.dagsp.DagShortestPaths;
import kz.smartcity.graph.scc.TarjanSCC;
import kz.smartcity.graph.topo.TopologicalSort;
import kz.smartcity.metrics.Metrics;
import kz.smartcity.metrics.SimpleMetrics;
import kz.smartcity.model.CondensationGraph;
import kz.smartcity.model.Edge;
import kz.smartcity.model.Graph;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class App {

    public static void main(String[] args) {
        File dataDir = new File("data");
        File[] files = dataDir.listFiles((dir, name) -> name.endsWith(".json") && !name.equals("tasks.json"));

        if (files == null || files.length == 0) {
            System.err.println("No dataset files found in /data/");
            return;
        }

        File outFile = new File("data/results_summary.csv");
        try (FileWriter writer = new FileWriter(outFile)) {
            writer.write("dataset,nodes,edges,scc_count,topo_time_ms,dag_sp_time_ms,dag_lp_time_ms,critical_path_length\n");

            for (File f : files) {
                System.out.println("\n=== Processing " + f.getName() + " ===");

                GraphLoader.LoadedGraph lg = GraphLoader.loadFromFile(f.getPath());
                Graph g = lg.graph();
                int source = lg.source();

                Metrics metrics = new SimpleMetrics();

                TarjanSCC scc = new TarjanSCC(g, metrics);
                List<List<Integer>> components = scc.run();
                int sccCount = components.size();

                CondensationGraph dag = new CondensationGraph(sccCount);
                Map<Integer, Integer> v2c = new HashMap<>();
                for (int i = 0; i < sccCount; i++) {
                    for (int v : components.get(i)) v2c.put(v, i);
                }
                for (int u = 0; u < g.size(); u++) {
                    int cu = v2c.get(u);
                    for (Edge e : g.edgesFrom(u)) {
                        int cv = v2c.get(e.to());
                        if (cu != cv) dag.addEdge(cu, cv);
                    }
                }

                TopologicalSort topo = new TopologicalSort(dag, metrics);
                List<Integer> topoOrder = topo.sort();

                Graph dagForSp = buildWeightedDag(g, components, v2c);
                DagShortestPaths dagSp = new DagShortestPaths(dagForSp, metrics);
                int srcComp = v2c.get(source);
                int[] longest = dagSp.longest(srcComp, topoOrder);

                int criticalPathLength = Integer.MIN_VALUE / 4;
                for (int d : longest) criticalPathLength = Math.max(criticalPathLength, d);

                int edgeCount = 0;
                for (int i = 0; i < g.size(); i++) edgeCount += g.edgesFrom(i).size();

                writer.write(String.format(Locale.US,
                        "%s,%d,%d,%d,%.3f,%.3f,%.3f,%d\n",
                        f.getName(), g.size(), edgeCount, sccCount,
                        metrics.getTimeNanos("topo_time") / 1_000_000.0,
                        metrics.getTimeNanos("dag_sp_time") / 1_000_000.0,
                        metrics.getTimeNanos("dag_lp_time") / 1_000_000.0,
                        criticalPathLength
                ));
            }

            System.out.println("\n✅ Results summary saved to data/results_summary.csv");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static Graph buildWeightedDag(Graph g, List<List<Integer>> comps, Map<Integer, Integer> v2c) {
        Graph cd = new Graph(comps.size(), true, "edge");
        Map<Long, Integer> best = new HashMap<>();
        for (int u = 0; u < g.size(); u++) {
            int cu = v2c.get(u);
            for (Edge e : g.edgesFrom(u)) {
                int cv = v2c.get(e.to());
                if (cu != cv) {
                    long key = (((long) cu) << 32) | (cv & 0xffffffffL);
                    best.merge(key, e.weight(), Math::min);
                }
            }
        }
        for (var entry : best.entrySet()) {
            int from = (int) (entry.getKey() >> 32);
            int to = (int) (entry.getKey().longValue());
            cd.addEdge(from, to, entry.getValue());
        }
        return cd;
    }
}
