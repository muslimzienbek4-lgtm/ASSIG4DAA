package graph.dagsp;
/**
 * Finds the longest (critical) path in a DAG using maximum dynamic programming (max-DP).
 * Used for critical path analysis and scheduling optimization.
 * Time complexity: O(V + E)
 */

import graph.model.Edge;
import graph.model.Graph;

import java.util.*;

public class DAGLongestPath {
    private final Graph dag;
    private double[] dist;
    private int[] parent;

    public DAGLongestPath(Graph dag) {
        this.dag = dag;
    }

    public void compute(List<Integer> topoOrder) {
        int n = dag.getN();
        dist = new double[n];
        parent = new int[n];
        Arrays.fill(dist, Double.NEGATIVE_INFINITY);
        Arrays.fill(parent, -1);

        // стартуем с любой вершины без входящих рёбер
        for (int u : topoOrder) {
            if (dist[u] == Double.NEGATIVE_INFINITY)
                dist[u] = 0;
            for (Edge e : dag.getNeighbors(u)) {
                int v = e.getV();
                double w = e.getW();
                if (dist[v] < dist[u] + w) {
                    dist[v] = dist[u] + w;
                    parent[v] = u;
                }
            }
        }
    }

    public void printCriticalPath() {
        double max = Double.NEGATIVE_INFINITY;
        int end = -1;
        for (int i = 0; i < dist.length; i++) {
            if (dist[i] > max) {
                max = dist[i];
                end = i;
            }
        }
        List<Integer> path = new ArrayList<>();
        while (end != -1) {
            path.add(end);
            end = parent[end];
        }
        Collections.reverse(path);
        System.out.println("\n🔸 Critical (Longest) Path: " + path + " length = " + max);
    }
}
