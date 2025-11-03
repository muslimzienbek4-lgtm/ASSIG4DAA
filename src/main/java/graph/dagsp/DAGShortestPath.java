package graph.dagsp;
/**
 * Computes single-source shortest paths on a Directed Acyclic Graph (DAG)
 * using dynamic programming over topological order.
 * Supports instrumentation of relaxation operations.
 * Time complexity: O(V + E)
 */

import graph.model.Edge;
import graph.model.Graph;
import graph.common.Metrics;

import java.util.*;

public class DAGShortestPath {
    private final Graph dag;
    private final int source;
    private double[] dist;
    private int[] parent;
    private Metrics metrics; // поле для метрик

    public DAGShortestPath(Graph dag, int source) {
        this.dag = dag;
        this.source = source;
    }

    /** Установить метрики */
    public void setMetrics(Metrics m) {
        this.metrics = m;
    }

    public void compute(List<Integer> topoOrder) {
        int n = dag.getN();
        dist = new double[n];
        parent = new int[n];
        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Arrays.fill(parent, -1);
        dist[source] = 0;

        for (int u : topoOrder) {
            if (dist[u] == Double.POSITIVE_INFINITY) continue;
            for (Edge e : dag.getNeighbors(u)) {
                int v = e.getV();
                double w = e.getW();
                if (dist[v] > dist[u] + w) {
                    dist[v] = dist[u] + w;
                    parent[v] = u;
                    if (metrics != null) metrics.inc("dagsp.relax", 1); // считаем количество релаксаций
                }
            }
        }
    }

    public double[] getDist() { return dist; }

    public int[] getParent() { return parent; }

    public int getSource() { return source; }

    public List<Integer> reconstructPathTo(int target) {
        List<Integer> path = new ArrayList<>();
        if (dist == null || target < 0 || target >= dist.length || Double.isInfinite(dist[target])) return path;
        for (int cur = target; cur != -1; cur = parent[cur]) path.add(cur);
        Collections.reverse(path);
        return path;
    }

    public void printResults() {
        System.out.println("\n🔹 Shortest distances from source " + source + ":");
        for (int i = 0; i < dist.length; i++) {
            System.out.printf("Node %d → %s%n", i,
                    Double.isInfinite(dist[i]) ? "Infinity" : String.format("%.2f", dist[i]));
        }
    }
}
