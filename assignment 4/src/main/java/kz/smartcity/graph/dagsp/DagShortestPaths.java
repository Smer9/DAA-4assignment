package kz.smartcity.graph.dagsp;

import kz.smartcity.metrics.Metrics;
import kz.smartcity.model.Graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DagShortestPaths {

    private final Graph dag;
    private final Metrics metrics;

    public DagShortestPaths(Graph dag, Metrics metrics) {
        this.dag = dag;
        this.metrics = metrics;
    }

    public int[] shortest(int source, List<Integer> topoOrder) {
        metrics.startTimer("dag_sp_time");
        int n = dag.size();
        final int INF = Integer.MAX_VALUE / 4;
        int[] dist = new int[n];
        int[] parent = new int[n];
        for (int i = 0; i < n; i++) {
            dist[i] = INF;
            parent[i] = -1;
        }
        dist[source] = 0;

        for (int u : topoOrder) {
            if (dist[u] == INF) continue;
            for (var e : dag.edgesFrom(u)) {
                int v = e.to();
                int nd = dist[u] + e.weight();
                metrics.inc("dag_relax");
                if (nd < dist[v]) {
                    dist[v] = nd;
                    parent[v] = u;
                }
            }
        }
        metrics.stopTimer("dag_sp_time");
        return dist;
    }

    public int[] longest(int source, List<Integer> topoOrder) {
        metrics.startTimer("dag_lp_time");
        int n = dag.size();
        final int NEG_INF = Integer.MIN_VALUE / 4;
        int[] dist = new int[n];
        for (int i = 0; i < n; i++) dist[i] = NEG_INF;
        dist[source] = 0;

        for (int u : topoOrder) {
            if (dist[u] == NEG_INF) continue;
            for (var e : dag.edgesFrom(u)) {
                int v = e.to();
                int nd = dist[u] + e.weight();
                metrics.inc("dag_lp_relax");
                if (nd > dist[v]) {
                    dist[v] = nd;
                }
            }
        }
        metrics.stopTimer("dag_lp_time");
        return dist;
    }

    public static List<Integer> reconstructPath(int target, int[] parent) {
        if (parent[target] == -1 && target != 0) {
            return Collections.emptyList();
        }
        List<Integer> path = new ArrayList<>();
        int cur = target;
        while (cur != -1) {
            path.add(cur);
            cur = parent[cur];
        }
        Collections.reverse(path);
        return path;
    }
}
