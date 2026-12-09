# P12b — Two-phase commit cost worksheet

Run identical reservation/payment transactions with the same local data and machine conditions. Compare a single-database local transaction with the two-database 2PC path. Use enough repetitions to reduce timer noise and report median and p95, not a single observation.

| Scenario | Iterations | Median ms | p95 ms | Failures | Notes |
|---|---:|---:|---:|---:|---|
| Local single-DB transaction | — | — | — | — | Measure locally |
| Two participants, 2PC | — | — | — | — | Measure locally |
| 2PC with coordinator crash | — | — | — | — | Recovery duration |

The project does not invent benchmark numbers. Record actual machine, database version, network and iteration count when executing the experiment.
