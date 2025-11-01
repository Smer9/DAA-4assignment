package kz.smartcity.graph.scc;

import kz.smartcity.metrics.Metrics;
import kz.smartcity.model.Graph;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class TarjanSCC {

    private final Graph graph;
    private final Metrics metrics;

    private int time = 0;
    private final int[] disc;
    private final int[] low;
    private final boolean[] inStack;
    private final Stack<Integer> stack = new Stack<>();
    private final List<List<Integer>> components = new ArrayList<>();

    public TarjanSCC(Graph graph, Metrics metrics) {
        this.graph = graph;
        this.metrics = metrics;
        int n = graph.size();
        this.disc = new int[n];
        this.low = new int[n];
        this.inStack = new boolean[n];
        for (int i = 0; i < n; i++) {
            disc[i] = -1;
            low[i] = -1;
        }
    }

    public List<List<Integer>> run() {
        metrics.startTimer("scc_time");
        for (int i = 0; i < graph.size(); i++) {
            if (disc[i] == -1) {
                dfs(i);
            }
        }
        metrics.stopTimer("scc_time");
        return components;
    }

    private void dfs(int u) {
        disc[u] = low[u] = ++time;
        stack.push(u);
        inStack[u] = true;

        metrics.inc("scc_dfs_calls");

        for (var e : graph.edgesFrom(u)) {
            int v = e.to();
            metrics.inc("scc_edges");
            if (disc[v] == -1) {
                dfs(v);
                low[u] = Math.min(low[u], low[v]);
            } else if (inStack[v]) {
                low[u] = Math.min(low[u], disc[v]);
            }
        }

        if (low[u] == disc[u]) {
            List<Integer> comp = new ArrayList<>();
            while (true) {
                int v = stack.pop();
                inStack[v] = false;
                comp.add(v);
                if (v == u) break;
            }
            components.add(comp);
        }
    }
}
