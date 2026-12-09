# P12c — Version-vector clash report

Version vectors compare causal histories across front-desk nodes.

| Relation | Meaning | Action |
|---|---|---|
| `BEFORE` | Incoming vector is older | Keep newer stored state or merge counters |
| `AFTER` | Incoming vector includes newer causal history | Accept incoming update after merge |
| `EQUAL` | Same causal history | Treat as duplicate/equivalent update |
| `CONCURRENT` | Neither update causally contains the other | Flag conflict and require explicit resolution |

The `VersionVectorTest` unit tests cover equality, before/after, independent concurrent updates, max-counter merge and node-local increment. For a manual run, send updates from two distinct `X-Front-Desk-Node` values to the same entity, include each client's last-seen `observedVector` in the JSON body, then inspect `front_desk_edits.version_vector` and `edit_status`.
