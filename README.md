# Assignment 4 - Smart City / Smart Campus Scheduling

This project implements:
- Strongly Connected Components (Tarjan)
- Condensation graph and Topological sort (Kahn)
- Shortest and Longest paths on a DAG (edge-weight model)

Weight model: edge weights represent task durations/weights (edge-weight model).

Build & run (requires Maven):

- Install Maven (macOS/Homebrew):

```bash
brew update
brew install maven
```

- Build and run tests:

```bash
mvn test
```

- Run the CLI on a dataset (example):

```bash
mvn org.codehaus.mojo:exec-maven-plugin:3.1.0:java -Dexec.mainClass=org.example.SchedulerApp -Dexec.args="data/tasks.json"
```

- Generate additional datasets (optional):

```bash
# builds and runs the generator main method
mvn -q compile exec:java -Dexec.mainClass=org.example.graph.io.GraphGenerator
```

Data files (under `data/`):
- `tasks.json` - sample dataset: n=8, edges include one SCC (1,2,3) and separate chain (4->5->6->7). Source=4.
- `small2.json` - small graph with one 3-cycle + chain (n=6).
- `small3.json` - small pure DAG chain (n=7).
- `medium1.json` - medium-sized with multiple small SCCs and chains (n=12).
- `medium2.json` - medium chain-like DAG (n=15).
- `medium3.json` - mixed with two cycles (n=10).
- `large1.json` - layered DAG (n=25).
- `large2.json` - large with a small cycle and long chain (n=30).
- `large3.json` - large mixed (n=22).

Each dataset uses edge-weight model; document sizes and whether cyclic/DAG in your report.

Metrics & instrumentation:
- `org.example.graph.metrics.Metrics` provides counters and nano-time measurement.
- Counters used:
  - SCC: `dfs_visits`, `dfs_edges`
  - Topo (Kahn): `kahn_edges_counted`, `kahn_pops`, `kahn_pushes`, `kahn_relax`
  - DAG-SP: `dagsp_relaxations`
- Timing via `System.nanoTime()` (see `Metrics.startTimer()` / `stopTimer()`).

Tests:
- Unit tests located under `src/test/java`. Run with `mvn test`.

Notes & next steps:
- If you run into compilation errors related to dependencies, ensure Maven is installed and run `mvn test` from project root.
- If any tests fail, paste the test output here and I will help debug failings (I'll update code or tests as needed).
