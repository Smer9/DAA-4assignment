package kz.smartcity;

import kz.smartcity.graph.scc.TarjanSCC;
import kz.smartcity.metrics.SimpleMetrics;
import kz.smartcity.model.Graph;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SCCTest {

    @Test
    public void simpleCycleDetected() {
        Graph g = new Graph(3, true, "edge");
        g.addEdge(0, 1, 1);
        g.addEdge(1, 2, 1);
        g.addEdge(2, 0, 1);

        TarjanSCC scc = new TarjanSCC(g, new SimpleMetrics());
        List<List<Integer>> comps = scc.run();
        assertEquals(1, comps.size());
        assertEquals(3, comps.get(0).size());
    }

    @Test
    public void twoComponents() {
        Graph g = new Graph(4, true, "edge");
        g.addEdge(0, 1, 1);
        g.addEdge(1, 0, 1);
        g.addEdge(2, 3, 1);

        TarjanSCC scc = new TarjanSCC(g, new SimpleMetrics());
        List<List<Integer>> comps = scc.run();
        assertEquals(3, comps.size());
    }
}
