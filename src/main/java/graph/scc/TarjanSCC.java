package graph.scc;
/**
 * Tarjan's algorithm for finding Strongly Connected Components (SCC) in a directed graph.
 * Uses a single DFS traversal with low-link values.
 * Time complexity: O(V + E)
 */

import graph.model.Graph;
import graph.model.Edge;
import graph.common.Metrics;

import java.util.*;

public class TarjanSCC {
    private final Graph graph;
    private int time;
    private int sccCount;
    private int[] disc;
    private int[] low;
    private boolean[] inStack;
    private Deque<Integer> stack;
    private List<List<Integer>> components;
    private Metrics metrics; // добавлено поле для метрик

    public TarjanSCC(Graph graph) {
        this.graph = graph;
        int n = graph.getN();
        this.time = 0;
        this.sccCount = 0;
        this.disc = new int[n];
        this.low = new int[n];
        this.inStack = new boolean[n];
        this.stack = new ArrayDeque<>();
        this.components = new ArrayList<>();
        Arrays.fill(disc, -1);
        Arrays.fill(low, -1);
    }

    /** Установить объект метрик */
    public void setMetrics(Metrics m) {
        this.metrics = m;
    }

    public void run() {
        for (int i = 0; i < graph.getN(); i++) {
            if (disc[i] == -1) dfs(i);
        }
    }

    private void dfs(int u) {
        if (metrics != null) metrics.inc("tarjan.dfsVisits", 1); // считаем вызовы DFS

        disc[u] = low[u] = ++time;
        stack.push(u);
        inStack[u] = true;

        for (Edge e : graph.getNeighbors(u)) {
            if (metrics != null) metrics.inc("tarjan.dfsEdges", 1); // считаем просмотр ребра

            int v = e.getV();
            if (disc[v] == -1) {
                dfs(v);
                low[u] = Math.min(low[u], low[v]);
            } else if (inStack[v]) {
                low[u] = Math.min(low[u], disc[v]);
            }
        }

        if (low[u] == disc[u]) {
            List<Integer> comp = new ArrayList<>();
            int v;
            do {
                v = stack.pop();
                inStack[v] = false;
                comp.add(v);
            } while (v != u);
            components.add(comp);
            sccCount++;
        }
    }

    public List<List<Integer>> getComponents() {
        return components;
    }

    public void printComponents() {
        System.out.println("Total SCCs: " + sccCount);
        for (int i = 0; i < components.size(); i++) {
            List<Integer> comp = components.get(i);
            System.out.println("SCC " + (i + 1) + " → " + comp + " (size=" + comp.size() + ")");
        }
    }
}
