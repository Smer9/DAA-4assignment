package kz.smartcity.graph.topo;

import kz.smartcity.metrics.Metrics;
import kz.smartcity.model.CondensationGraph;

import java.util.*;

public class TopologicalSort {

    private final CondensationGraph dag;
    private final Metrics metrics;

    public TopologicalSort(CondensationGraph dag, Metrics metrics) {
        this.dag = dag;
        this.metrics = metrics;
    }

    public List<Integer> sort() {
        metrics.startTimer("topo_time");
        int n = dag.size();
        int[] indeg = new int[n];
        for (int u = 0; u < n; u++) {
            for (int v : dag.edgesFrom(u)) {
                indeg[v]++;
            }
        }

        Queue<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            if (indeg[i] == 0) {
                q.add(i);
            }
        }

        List<Integer> order = new ArrayList<>();
        while (!q.isEmpty()) {
            int u = q.poll();
            order.add(u);
            metrics.inc("topo_pops");
            for (int v : dag.edgesFrom(u)) {
                indeg[v]--;
                metrics.inc("topo_relax_like");
                if (indeg[v] == 0) {
                    q.add(v);
                    metrics.inc("topo_pushes");
                }
            }
        }
        metrics.stopTimer("topo_time");
        return order;
    }
}
