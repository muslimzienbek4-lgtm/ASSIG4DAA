import graph.io.CsvWriter;
import graph.io.GraphReader;
import graph.model.Graph;
import graph.scc.TarjanSCC;
import graph.scc.CondensationGraph;
import graph.topo.TopoSort;
import graph.dagsp.DAGShortestPath;
import graph.dagsp.DAGLongestPath;
import graph.common.SimpleMetrics;
import graph.common.Metrics;
import java.io.File;
import java.util.*;

public class Main {
    public static void main(String[] args) {

        // === Prepare CSV writer once ===
        CsvWriter csv = new CsvWriter("results_table.csv");
        String[] headers = {
                "Dataset","Nodes","Edges","SCCs",
                "Tarjan_ms","Topo_ms","Shortest_ms","Longest_ms",
                "DFS_visits","DFS_edges","Pushes","Pops","Relaxations"
        };
        csv.writeHeader(headers);

        // === Go through all .json files in /data ===
        File folder = new File("data");
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".json"));

        if (files == null || files.length == 0) {
            System.out.println("⚠️ No JSON datasets found in /data/");
            return;
        }

        // === Process each dataset ===
        for (File file : files) {
            String path = file.getPath();
            System.out.println("\n===============================");
            System.out.println("📘 Processing dataset: " + path);
            System.out.println("===============================");

            try {
                Graph graph = GraphReader.readFromJson(path);
                System.out.println("✅ Graph loaded successfully!");
                System.out.println("Nodes: " + graph.getN());
                System.out.println("Edges: " + graph.getEdges().size());

                Metrics metrics = new SimpleMetrics();

                // === Tarjan SCC ===
                TarjanSCC scc = new TarjanSCC(graph);
                scc.setMetrics(metrics);
                long t0 = System.nanoTime();
                scc.run();
                long t1 = System.nanoTime();

                System.out.printf("%n🔹 Strongly Connected Components:%n");
                scc.printComponents();
                System.out.printf("⏱ Tarjan time: %.3f ms%n", (t1 - t0) / 1e6);

                // === Condensation DAG ===
                CondensationGraph cg = new CondensationGraph(graph, scc.getComponents());
                cg.printDAG();

                // === Topological Sort ===
                metrics.reset();
                TopoSort topo = new TopoSort(cg.getDAG());
                topo.setMetrics(metrics);
                long t2 = System.nanoTime();
                var order = topo.kahnSort();
                long t3 = System.nanoTime();

                System.out.println("\n🔸 Topological Order of SCCs: " + order);
                System.out.printf("⏱ TopoSort time: %.3f ms%n", (t3 - t2) / 1e6);

                // === Shortest Paths in DAG ===
                metrics.reset();
                DAGShortestPath sp = new DAGShortestPath(cg.getDAG(), 0);
                sp.setMetrics(metrics);
                long t4 = System.nanoTime();
                sp.compute(order);
                long t5 = System.nanoTime();
                System.out.printf("⏱ ShortestPath time: %.3f ms%n", (t5 - t4) / 1e6);

                // === Longest Path ===
                long t6 = System.nanoTime();
                DAGLongestPath lp = new DAGLongestPath(cg.getDAG());
                lp.compute(order);
                long t7 = System.nanoTime();
                lp.printCriticalPath();
                System.out.printf("⏱ LongestPath time: %.3f ms%n", (t7 - t6) / 1e6);

                // === Append result to CSV ===
                int n = graph.getN();
                int e = graph.getEdges().size();
                int sccCount = scc.getComponents().size();

                String[] row = {
                        path,
                        String.valueOf(n),
                        String.valueOf(e),
                        String.valueOf(sccCount),
                        String.format("%.3f", (t1 - t0) / 1e6),
                        String.format("%.3f", (t3 - t2) / 1e6),
                        String.format("%.3f", (t5 - t4) / 1e6),
                        String.format("%.3f", (t7 - t6) / 1e6),
                        String.valueOf(metrics.get("tarjan.dfsVisits")),
                        String.valueOf(metrics.get("tarjan.dfsEdges")),
                        String.valueOf(metrics.get("topo.push")),
                        String.valueOf(metrics.get("topo.pop")),
                        String.valueOf(metrics.get("dagsp.relax"))
                };
                csv.appendRow(row);

            } catch (Exception e) {
                System.err.println("❌ Error processing file " + path + ": " + e.getMessage());
            }
        }

        csv.closeTable();
        System.out.println("\n📁 All results saved to results_table.csv");
        System.out.println("✅ Done!");
    }
}
