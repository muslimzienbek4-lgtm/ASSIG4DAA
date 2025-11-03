package graph.model;

import java.util.*;

public class Graph {
    private int n; // number of nodes
    private boolean directed;
    private List<Edge> edges;
    private Map<Integer, List<Edge>> adj;

    public Graph(int n, boolean directed) {
        this.n = n;
        this.directed = directed;
        this.edges = new ArrayList<>();
        this.adj = new HashMap<>();
        for (int i = 0; i < n; i++) adj.put(i, new ArrayList<>());
    }

    public void addEdge(int u, int v, double w) {
        Edge e = new Edge(u, v, w);
        edges.add(e);
        adj.get(u).add(e);
        if (!directed) adj.get(v).add(new Edge(v, u, w));
    }

    public int getN() {
        return n;
    }

    public List<Edge> getEdges() {
        return edges;
    }

    public Map<Integer, List<Edge>> getAdj() {
        return adj;
    }

    public boolean isDirected() {
        return directed;
    }

    public List<Edge> getNeighbors(int node) {
        return adj.get(node);
    }
}
