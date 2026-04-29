# PathFinding

An A\* pathfinding visualizer written in Java with Swing. Originally built as a high‑school project (2019) and kept here as an archive — the code is preserved as it was, with this README added for context.

The project contains four progressive iterations (`R1` → `R4`), each adding features on top of the previous one.

## The four versions

| Package | What it does |
|---------|--------------|
| **R1** | Baseline A\* on a 120×120 grid with random walls. Single agent runs from top‑left to bottom‑right. |
| **R2** | Three agents searching the same grid in parallel, each with a different `g`‑weight (`1`, `0.001`, `100`) so you can compare greedy vs. uniform‑cost vs. balanced behavior. |
| **R3** | Interactive single‑agent version. Draw walls with the mouse, move start/end points, run the search on demand. |
| **R4** | Combines R2 and R3: interactive grid with three weighted agents racing on the same map. |

![PathFinding R4 running](docs/Screenshot.png)

### Controls (R3 / R4)

- **Left‑click / drag** — paint walls
- **Right‑click / drag** — erase walls
- **I** then click — place the start point
- **F** then click — place the end point
- **Enter** — run the search

## Running it

The repo is an Eclipse project targeting Java 8.

**From Eclipse:** import as an existing project, then run `PathFinding.java` in whichever package (`R1`–`R4`) you want to try.

**From the command line:**

```bash
# compile
javac -d bin src/R1/*.java
# run
java -cp bin R1.PathFinding
```

Replace `R1` with `R2`, `R3`, or `R4` to try the other versions.

## Notes

- Identifiers are in Italian — `Punto` (point), `inizio` (start), `fine` (end), `muro` (wall), `vicini` (neighbors), `precedente` (previous), `corrente` (current).
- The heuristic uses Euclidean distance; diagonal moves are blocked when both adjacent orthogonal cells are walls.
- This is preserved as a learning artifact — there are rough edges (e.g. `Thread.run()` instead of `start()`) that I'd write differently today, but I've left them as they were.
