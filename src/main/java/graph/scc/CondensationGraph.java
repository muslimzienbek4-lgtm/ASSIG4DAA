package graph.scc;

import graph.model.Graph;
import graph.model.Edge;

import java.util.*;

public class CondensationGraph {
    private final Graph original;
    private final List<List<Integer>> components;
    private final Graph dag;              // DAG из SCC
    private final int[] compId;           // compId[v] = индекс компоненты SCC
    private final List<List<Integer>> compsImmutable;

    public CondensationGraph(Graph original, List<List<Integer>> components) {
        this.original = original;
        this.components = components;
        this.compId = new int[original.getN()];
        // заполним compId
        for (int i = 0; i < components.size(); i++) {
            for (int v : components.get(i)) compId[v] = i;
        }
        this.dag = buildCondensedGraph();
        // заморозим копию для безопасного доступа
        this.compsImmutable = new ArrayList<>();
        for (var c : components) this.compsImmutable.add(List.copyOf(c));
    }

    private Graph buildCondensedGraph() {
        int compCount = components.size();
        Graph dag = new Graph(compCount, true);

        Set<Long> added = new HashSet<>();
        for (Edge e : original.getEdges()) {
            int a = compId[e.getU()], b = compId[e.getV()];
            if (a != b) {
                long key = (((long)a) << 32) ^ b;
                if (added.add(key)) dag.addEdge(a, b, e.getW());
            }
        }
        return dag;
    }

    public Graph getDAG() { return dag; }

    public int[] getCompId() { return compId; }

    public List<List<Integer>> getComponents() { return compsImmutable; }

    public void printDAG() {
        System.out.println("\nCondensation DAG:");
        for (Edge e : dag.getEdges()) System.out.println("  (" + e.getU() + " -> " + e.getV() + ")");
    }
}
