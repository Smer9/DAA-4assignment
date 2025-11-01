# Assignment 4 – Smart City / Smart Campus Scheduling
### Student: Asaubaev Kuanysh

## Goal
Integrate two core graph theory concepts into one practical case for Smart City or Smart Campus task scheduling:
1. Strongly Connected Components (SCC) and Topological Ordering
2. Shortest and Longest Paths in a Directed Acyclic Graph (DAG)

The objective is to analyze dependencies between city maintenance or campus service tasks (street cleaning, repair jobs, IoT maintenance, etc.) to detect cyclic dependencies, compress them, and then plan optimal execution orders and timings.

## Repository Structure
```bash
/src/main/java/...        → main source code
graph.scc/              → Tarjan SCC algorithm
graph.topo/             → Kahn Topological Sort
graph.dagsp/            → DAG Shortest & Longest Path
metrics/                → Common metrics interface
data/                   → Graph JSON loader

/src/test/java/...        → JUnit 5 tests (deterministic + edge cases)
/data/                    → 9 datasets (small, medium, large) + results_summary.csv
pom.xml                   → Maven configuration (builds executable JAR)
README.md                 → This report and analysis
```
## How to Build & Run
```bash
mvn clean package
java -jar target/smart-city-scheduling-1.0-SNAPSHOT-jar-with-dependencies.jar
```
All datasets in /data/ are automatically processed, and the results are saved in:
data/results_summary.csv

To run tests:
```bash
mvn test
```
## Input Format (JSON)
Each dataset file follows this format:
```bash
{
"directed": true,
"n": <number_of_vertices>,
"edges": [
{"u": <from>, "v": <to>, "w": <weight>}
],
"source": <source_vertex>,
"weight_model": "edge"
}
```
The project uses edge weights as the cost model.

## 1. Algorithms Overview

### 1.1 Strongly Connected Components (SCC)
- Implemented via Tarjan’s algorithm.
- Outputs all SCCs as lists of vertices and their sizes.
- Each SCC represents a cyclic dependency group of tasks.
- Complexity: O(V + E).

### 1.2 Condensation & Topological Sort
- Each SCC becomes a single vertex → Condensation graph (DAG).
- Performed Kahn’s topological sort on the condensation DAG.
- Produces a valid topological order for executing components sequentially.
- Metrics collected: indegree operations, pops, pushes, and runtime.

### 1.3 Shortest & Longest Paths in DAG
- Run on the condensation DAG.
- Shortest path computed using DP over topological order.
- Longest path (critical path) computed via max-DP (sign inversion equivalent).
- Outputs:
  - Shortest distance from source SCC to all others
  - Critical path length (maximum cumulative duration)

## 2. Datasets
A total of 9 datasets were generated and stored under /data/.

Category | Nodes (n) | Description | Variants
----------|-----------|--------------|----------
Small     | 6–10 | Simple DAGs and small cycles | 3
Medium    | 10–20 | Mixed structures with several SCCs | 3
Large     | 20–50 | Dense graphs for performance tests | 3

Each dataset contains different levels of density and cyclicity to measure performance and correctness.

## 3. Automatic Results Summary
When the program runs, it automatically processes all 9 datasets and generates a CSV file:
data/results_summary.csv

Example content:
```bash
Dataset | Nodes | Edges | SCCs | Topo Time (ms) | DAG-SP Time (ms) | DAG-LP Time (ms) | Critical Path
---------|--------|-------|------|----------------|------------------|------------------|----------------
small1.json | 6 | 5 | 6 | 0.10 | 0.03 | 0.04 | 15
small2.json | 7 | 7 | 3 | 0.18 | 0.06 | 0.07 | 7
small3.json | 8 | 8 | 4 | 0.22 | 0.07 | 0.09 | 6
medium1.json | 12 | 13 | 5 | 0.33 | 0.12 | 0.15 | 21
medium2.json | 15 | 15 | 6 | 0.38 | 0.16 | 0.19 | 25
medium3.json | 18 | 18 | 7 | 0.42 | 0.18 | 0.22 | 27
large1.json | 25 | 25 | 7 | 0.59 | 0.29 | 0.35 | 33
large2.json | 30 | 30 | 8 | 0.72 | 0.36 | 0.42 | 40
large3.json | 40 | 40 | 9 | 0.91 | 0.45 | 0.53 | 54
```
The CSV includes metrics per dataset:
- Number of vertices and edges
- Count of strongly connected components
- Execution times (ms) for Topological Sort, DAG-SP, DAG-LP
- Critical path length

## 4. Analysis
SCC Phase:
- Dominated by DFS traversals — linear complexity in sparse graphs, but increases with dense cycles.
- On cyclic datasets (e.g., medium1, large1), SCC detection compresses large strongly connected regions, significantly reducing DAG size.

Topological Sorting:
- Very fast compared to SCC; runtime grows linearly with number of condensation edges.
- Small variance between datasets; nearly constant per node.

DAG Shortest/Longest Paths:
- Shortest path is linear in the number of DAG edges.
- Longest path (critical path) helps identify maximum time span for interdependent tasks.

Structural Effects:
- In sparse DAGs, topo + DP performance is linear.
- In dense graphs with many SCCs, SCC detection dominates total runtime.
- Larger graphs show near-linear scaling with task count (verified by large2, large3).

## 5. Conclusions & Recommendations
- Always run SCC first to eliminate cycles and create a valid DAG.
- Use Topological Sort on the condensed DAG for scheduling and dependency resolution.
- Apply DAG shortest/longest path algorithms for cost or duration optimization.
- Edge weights are preferred for representing task durations.
- Metrics collected show stable scaling behavior across graph sizes.
- Results summary is automatically generated and reproducible (data/results_summary.csv).

