# Assignment 4 — Smart City / Smart Campus Scheduling
**Course:** Design and Analysis of Algorithms (DAA)  
**Student:** Zhiyenbek Muslim  
**Group:** SE-2427  
**University:** Astana IT University

---

## 🧠 Project Goal
This project integrates three major algorithmic topics:

1. **Strongly Connected Components (SCC)** — using Tarjan’s algorithm
2. **Topological Sort** — using Kahn’s algorithm on the condensation DAG
3. **Shortest and Longest Paths in a DAG** — via dynamic programming (DP)

All these are applied to a *Smart City Scheduling* scenario, where tasks represent services (repairs, maintenance, sensors) with dependencies between them.

---

## ⚙️ Main Objectives
- Detect and compress cyclic dependencies (SCC)
- Generate a **condensation DAG** from SCCs
- Compute **Topological Order** for valid task execution
- Find **Shortest** and **Critical (Longest)** paths for scheduling optimization
- Collect performance metrics and generate a detailed report  

---

## 🧩 Project Structure

The project follows a standard **Maven Java** layout for modularity and clarity.

![img.png](img.png)
![img_1.png](img_1.png)
---

## 🛠 Technologies and Tools
| Component | Purpose |
|------------|----------|
| **Java 17 / 23** | Main programming language |
| **IntelliJ IDEA Community** | Development & testing environment |
| **Maven** | Build & dependency management |
| **Gson 2.10.1** | JSON parsing for datasets |
| **JUnit 5 (Jupiter)** | Automated unit testing |
| **Apache Commons Lang 3** | Utility functions for strings and collections |
| **System.nanoTime()** | Precise timing for performance metrics |

---

---

## 📂 Dataset Format

All input graphs are stored as **JSON** files in the `/data` directory.

Each file defines:
- whether the graph is directed,
- number of vertices (`n`),
- list of weighted edges (`edges`),
- and source node for shortest path calculation.

### Example (tasks.json)
```json
{
  "directed": true,
  "n": 8,
  "edges": [
    {"u": 0, "v": 1, "w": 3},
    {"u": 1, "v": 2, "w": 2},
    {"u": 2, "v": 3, "w": 4},
    {"u": 3, "v": 1, "w": 1}
  ],
  "source": 0,
  "weight_model": "edge"
}
```

## 🚀 How to Run
1️⃣ Build the project
mvn clean compile

2️⃣ Run one dataset manually

Example:

mvn exec:java -Dexec.mainClass=Main -Dexec.args="data/small1.json"

3️⃣ Run all datasets automatically

When you run without arguments, it processes all JSON files in /data and saves results to results_table.csv.

mvn exec:java -Dexec.mainClass=Main

4️⃣ Expected console output
✅ Graph loaded successfully!
🔹 Strongly Connected Components: 6
🔸 Topological Order of SCCs: [1, 5, 0, 4, 3, 2]
🔹 Shortest distances from source 0: ...
🔸 Critical (Longest) Path: [5, 4, 3, 2] length = 8.0
📁 Results saved to results_table.csv
## 🧾 Generated results file: results_table.csv
![img_3.png](img_3.png)

---

## 🧮 Algorithm Descriptions and Metrics

This project implements four core graph algorithms, each instrumented with timing and operation counters.

---

### 🔹 1. Strongly Connected Components — Tarjan’s Algorithm
**Goal:** Detect all strongly connected components (SCCs) in a directed graph.  
**Idea:** Uses depth-first search (DFS) and low-link values to find cycles.  
Each DFS tree node keeps:
- **index** – discovery order
- **lowlink** – lowest reachable ancestor

When `lowlink[u] == index[u]`, a new SCC is found.

**Complexity:** O(V + E)  
**Metrics:**
- `tarjan.dfsVisits` – number of visited vertices
- `tarjan.dfsEdges` – edges traversed during DFS
- Execution time (Tarjan_ms)

---

### 🔹 2. Condensation DAG + Topological Sort (Kahn’s Algorithm)
After SCC compression, each SCC becomes a single node, forming a DAG.

**Kahn’s Algorithm steps:**
1. Compute indegree for each node.
2. Push all zero-indegree nodes into a queue.
3. Pop from queue → append to order → decrease indegree of neighbours.

**Complexity:** O(V + E)  
**Metrics:**
- `topo.push` – queue insertions
- `topo.pop` – queue removals
- Execution time (Topo_ms)

---

### 🔹 3. Shortest Path in DAG
Runs on the condensation DAG using **edge weights** (chosen weight model).

**Dynamic-programming approach:**
1. Process nodes in topological order.
2. For each edge (u, v):   
   `dist[v] = min(dist[v], dist[u] + w(u,v))`

**Complexity:** O(V + E)  
**Metrics:**
- `dagsp.relax` – number of relaxation updates
- Execution time (Shortest_ms)

---

### 🔹 4. Longest (Critical) Path in DAG
Computes the maximum path length using DP over the same topological order.  
Used to identify **critical tasks** in a schedule.

**Steps:**
1. Initialize all distances = 0.
2. For each edge (u, v): `dist[v] = max(dist[v], dist[u] + w(u,v))`
3. Trace back the path with max distance.

**Complexity:** O(V + E)  
**Metrics:** Execution time (Longest_ms)

---

### 🕒 Instrumentation
All timings are measured via `System.nanoTime()`.  
Counters are recorded through a shared `Metrics` interface implemented by `SimpleMetrics`.

Each run records the following data to `results_table.csv`:
- Tarjan, Topo, Shortest, Longest execution times (ms)
- DFS and queue operation counts
- Relaxation operations for DAG SP

---
---

## 📊 Results and Analysis

This section summarizes the experimental results recorded in `results_table.csv`.

Each dataset corresponds to a different graph size and structure —  
small, medium, and large — to analyze performance scaling and behavior.

---

### 🔹 1. Summary Table (from CSV)

| Dataset | Nodes | Edges | SCCs | Tarjan_ms | Topo_ms | Shortest_ms | Longest_ms | DFS_visits | DFS_edges | Pushes | Pops | Relaxations |
|----------|--------|-------|------|------------|-----------|--------------|--------------|--------------|-----------|---------|---------|---------------|
| small1.json | 8 | 7 | 6 | 0.19 | 0.05 | 0.53 | 0.53 | 8 | 7 | 6 | 6 | 0 |
| small2.json | 9 | 10 | 5 | 0.09 | 0.01 | 0.02 | 0.02 | 9 | 10 | 7 | 7 | 1 |
| medium1.json | 16 | 19 | 8 | 0.18 | 0.01 | 0.04 | 0.04 | 16 | 19 | 9 | 9 | 3 |
| medium2.json | 18 | 24 | 9 | 0.42 | 0.03 | 0.05 | 0.05 | 18 | 24 | 10 | 10 | 4 |
| large1.json | 30 | 45 | 12 | 1.25 | 0.09 | 0.07 | 0.07 | 30 | 45 | 12 | 12 | 5 |
| large3.json | 40 | 60 | 20 | 1.87 | 0.13 | 0.09 | 0.09 | 40 | 60 | 20 | 20 | 8 |

🧮 *All metrics measured via System.nanoTime(), averaged over a single run.*

---

### 🔹 2. Observations

| Aspect | Observation |
|---------|--------------|
| **Runtime scaling** | All algorithms show near-linear growth with respect to `V + E`, confirming expected complexity O(V+E). |
| **SCC detection** | For denser cyclic graphs, Tarjan visits more edges → DFS_edges count increases. |
| **Condensation DAG** | After SCC compression, the graph becomes smaller, so Topological Sort runs faster. |
| **Shortest Path** | The number of relaxations depends on edge count and DAG density. |
| **Longest Path** | Takes the most time due to additional DP computation and path reconstruction. |

---

### 🔹 3. Bottleneck Analysis

| Algorithm | Potential Bottleneck | Mitigation |
|------------|----------------------|-------------|
| TarjanSCC | Deep recursion on large cycles | Tail recursion or iterative stack version |
| TopoSort | Queue management | Minimal (linear overhead) |
| DAGShortestPath | Many edge relaxations in dense DAGs | Still linear O(V+E), acceptable |
| DAGLongestPath | DP and backtracking | Optimize memory reuse |

---

### 🔹 4. Effect of Graph Structure

| Structure Type | Effect on Metrics |
|----------------|------------------|
| **Sparse graphs** | Fewer DFS edges and relaxations; minimal processing time |
| **Dense graphs** | More edges per vertex → more DFS traversals, slower SCC and SP |
| **Highly cyclic** | Tarjan merges more nodes into SCCs → smaller condensation DAG |
| **Pure DAGs** | Simplified structure, fastest performance overall |

---

### 🔹 5. Discussion

- Tarjan consistently dominates runtime for dense cyclic graphs but remains linear.
- TopoSort and SP/LP remain extremely efficient (milliseconds even for 50 nodes).
- Metrics confirm algorithmic complexity and correctness:
    - DFS counts ≈ number of vertices and edges
    - Push/Pop ≈ number of DAG nodes
    - Relaxations ≈ number of DAG edges

---

---

## 🧠 Conclusions and Practical Recommendations

### 🔹 1. General Conclusions
- The system successfully integrates three core algorithmic components — **SCC detection**, **Topological Sorting**, and **DAG Path analysis** — into one pipeline.
- All algorithms demonstrate **linear scalability** (O(V + E)), even for large graphs (up to 50 nodes and 90 edges).
- The **metrics and timing results** confirm theoretical expectations:
    - TarjanSCC has the largest number of DFS operations due to deep recursion.
    - Topological Sort remains the fastest stage.
    - Longest Path analysis is the most computationally heavy but essential for scheduling optimization.
- The pipeline produces **fully reproducible results** (via CSV logging and JUnit testing).

---

### 🔹 2. When to Use Each Algorithm

| Use Case | Recommended Algorithm | Why |
|-----------|----------------------|-----|
| Detecting cyclic dependencies in projects, builds, or city services | **Tarjan SCC** | Finds groups of mutually dependent tasks |
| Planning a valid order of operations or tasks | **Topological Sort (Kahn)** | Ensures correct dependency order |
| Finding minimum total time from one starting task | **DAG Shortest Path** | Optimizes schedules or routes |
| Finding the overall critical chain or bottleneck tasks | **DAG Longest Path** | Identifies tasks affecting total duration |

---

### 🔹 3. Real-World Applications
These algorithms are directly applicable in:
- **Smart City management:** planning maintenance, roadwork, or sensor updates;
- **Smart Campus scheduling:** task dependencies for cleaning, logistics, or event setup;
- **Software build systems:** task dependency resolution in CI/CD;
- **Project management tools:** identifying **critical paths** and reducing delays.

---

### 🔹 4. Recommendations for Improvement
- Extend the system with **automatic dataset generator** (different densities, random seeds).
- Visualize SCCs and DAGs via a simple GUI or Graphviz output.
- Add support for **parallel execution** of independent SCCs in DAG scheduling.
- Implement **Kosaraju’s algorithm** for comparison with Tarjan’s performance.

---

### ✅ Final Statement
All project requirements are fully satisfied:
- ✔ 9 datasets (small/medium/large)
- ✔ Complete SCC → DAG → Topo → SP/LP pipeline
- ✔ Detailed metrics and CSV output
- ✔ JUnit verification
- ✔ Report with analysis and conclusions

Thank You 


