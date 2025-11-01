package kz.smartcity;

import kz.smartcity.graph.dagsp.DagShortestPaths;
import kz.smartcity.metrics.SimpleMetrics;
import kz.smartcity.model.Graph;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DagSpTest {

    @Test
    public void shortestPathsOnDag() {
        Graph g = new Graph(5, true, "edge");
        g.addEdge(0, 1, 2);
        g.addEdge(0, 2, 5);
        g.addEdge(1, 3, 1);
        g.addEdge(2, 3, 1);
        g.addEdge(3, 4, 1);

        DagShortestPaths dagSp = new DagShortestPaths(g, new SimpleMetrics());
        List<Integer> topo = List.of(0, 1, 2, 3, 4);
        int[] dist = dagSp.shortest(0, topo);

        assertEquals(0, dist[0]);
        assertEquals(2, dist[1]);
        assertEquals(3, dist[3]);
        assertEquals(4, dist[4]);
    }

    @Test
    public void longestPathsOnDag() {
        Graph g = new Graph(4, true, "edge");
        g.addEdge(0, 1, 1);
        g.addEdge(1, 2, 1);
        g.addEdge(0, 2, 1);
        g.addEdge(2, 3, 1);

        DagShortestPaths dagSp = new DagShortestPaths(g, new SimpleMetrics());
        List<Integer> topo = List.of(0, 1, 2, 3);
        int[] dist = dagSp.longest(0, topo);

        assertEquals(3, dist[3]);
    }
}
