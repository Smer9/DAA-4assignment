package kz.smartcity.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CondensationGraph {
    private final int componentCount;
    private final List<Set<Integer>> adj;

    public CondensationGraph(int componentCount) {
        this.componentCount = componentCount;
        this.adj = new ArrayList<>();
        for (int i = 0; i < componentCount; i++) {
            adj.add(new HashSet<>());
        }
    }

    public void addEdge(int from, int to) {
        if (from != to) {
            adj.get(from).add(to);
        }
    }

    public int size() {
        return componentCount;
    }

    public List<Integer> edgesFrom(int u) {
        return new ArrayList<>(adj.get(u));
    }
}
