package graph.topo;
/**
 * Performs Topological Sorting on a DAG using Kahn's algorithm (BFS-based).
 * Counts push/pop operations for instrumentation.
 * Time complexity: O(V + E)
 */

import graph.model.Graph;
import graph.model.Edge;
import graph.common.Metrics;

import java.util.*;

public class TopoSort {
    private final Graph dag;
    private Metrics metrics; // добавлено поле

    public TopoSort(Graph dag) {
        this.dag = dag;
    }

    /** Установить метрики */
    public void setMetrics(Metrics m) {
        this.metrics = m;
    }

    public List<Integer> kahnSort() {
        int n = dag.getN();
        int[] indeg = new int[n];

        for (Edge e : dag.getEdges()) {
            indeg[e.getV()]++;
        }

        Queue<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            if (indeg[i] == 0) {
                q.add(i);
                if (metrics != null) metrics.inc("topo.push", 1);
            }
        }

        List<Integer> order = new ArrayList<>();
        while (!q.isEmpty()) {
            int u = q.poll();
            order.add(u);
            if (metrics != null) metrics.inc("topo.pop", 1);

            for (Edge e : dag.getNeighbors(u)) {
                indeg[e.getV()]--;
                if (indeg[e.getV()] == 0) {
                    q.add(e.getV());
                    if (metrics != null) metrics.inc("topo.push", 1);
                }
            }
        }

        return order;
    }
}
