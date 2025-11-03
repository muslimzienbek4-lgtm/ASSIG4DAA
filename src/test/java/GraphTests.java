import graph.model.Graph;
import graph.scc.TarjanSCC;
import graph.topo.TopoSort;
import graph.dagsp.DAGShortestPath;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

public class GraphTests {

    @Test
    public void testSimpleSCC() {
        // Graph with 3 nodes and one cycle 0->1->2->0
        Graph g = new Graph(3, true);
        g.addEdge(0, 1, 1);
        g.addEdge(1, 2, 1);
        g.addEdge(2, 0, 1);

        TarjanSCC scc = new TarjanSCC(g);
        scc.run();
        assertEquals(1, scc.getComponents().size(), "Cycle must form 1 SCC");
        assertEquals(3, scc.getComponents().get(0).size(), "SCC should contain 3 nodes");
    }

    @Test
    public void testTopoSortOrder() {
        // Simple DAG: 0 -> 1 -> 2
        Graph g = new Graph(3, true);
        g.addEdge(0, 1, 1);
        g.addEdge(1, 2, 1);

        TopoSort topo = new TopoSort(g);
        List<Integer> order = topo.kahnSort();
        assertEquals(List.of(0, 1, 2), order, "Topological order must be [0,1,2]");
    }

    @Test
    public void testShortestPathDAG() {
        // DAG: 0 -> 1 (2), 0 -> 2 (5), 1 -> 2 (1)
        Graph g = new Graph(3, true);
        g.addEdge(0, 1, 2);
        g.addEdge(0, 2, 5);
        g.addEdge(1, 2, 1);

        DAGShortestPath sp = new DAGShortestPath(g, 0);
        List<Integer> order = List.of(0, 1, 2);
        sp.compute(order);

        assertEquals(3.0, sp.getDist()[2], 0.001, "Shortest path 0->1->2 should have length 3.0");
    }
}
