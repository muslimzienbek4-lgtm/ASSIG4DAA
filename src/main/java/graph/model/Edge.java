package graph.model;

public class Edge {
    private int u; // from
    private int v; // to
    private double w; // weight

    public Edge(int u, int v, double w) {
        this.u = u;
        this.v = v;
        this.w = w;
    }

    public int getU() {
        return u;
    }

    public int getV() {
        return v;
    }

    public double getW() {
        return w;
    }

    @Override
    public String toString() {
        return "(" + u + " -> " + v + ", w=" + w + ")";
    }
}
