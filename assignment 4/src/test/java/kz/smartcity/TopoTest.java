package kz.smartcity;

import kz.smartcity.graph.topo.TopologicalSort;
import kz.smartcity.metrics.SimpleMetrics;
import kz.smartcity.model.CondensationGraph;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TopoTest {

    @Test
    public void topoOrderValid() {
        CondensationGraph dag = new CondensationGraph(4);
        dag.addEdge(0, 1);
        dag.addEdge(1, 2);
        dag.addEdge(0, 3);

        TopologicalSort topo = new TopologicalSort(dag, new SimpleMetrics());
        List<Integer> order = topo.sort();

        assertTrue(order.indexOf(0) < order.indexOf(1));
        assertTrue(order.indexOf(0) < order.indexOf(3));
    }
}
