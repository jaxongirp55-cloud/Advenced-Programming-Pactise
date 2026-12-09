# ADR-001 — Provisional Runtime Choice for the Enrollment Helper

- **Status:** Provisional; confirm with the lecturer and actual team environment.
- **Context:** The future fictional enrollment project is developed across mixed laptops. The P02 experiment uses Python only to expose process behaviour; it is not the production-language decision for the enrollment application.
- **Options:** C#/.NET or lecturer-agreed Java.

## Decision
Prefer Java, provided the lecturer confirms it is an accepted course choice and the team can standardise on a supported JDK. Java 21 is available in the shared development environment and Java runs on Windows, Linux and macOS with the agreed JDK/tooling.

## Evidence to verify
- Confirm the lecturer's permitted language and required JDK version.
- Check that every team member can use the agreed JDK and IDE.
- Build and run the same small starter program on each supported operating system.
- Agree one build tool and document its version.

## Consequences
- The team can share one language, JDK baseline and build instructions.
- A compatible JVM provides a consistent runtime model across supported operating systems.
- The P02 Python parent/child demonstration remains a separate standard-library OS lab; it does not prove Java runtime behaviour.

## Trade-offs
- JDK and IDE setup can be heavier than a small script, especially on lower-specification laptops.
- JDK version or local environment differences can still cause setup problems.
- If the lecturer mandates C#/.NET, or team support is significantly better there, revisit this provisional decision.

## Supporting decision — parent waits for child
This lab's parent waits because it needs the child's final exit status before reporting whether the helper completed as expected. The trade-off is that the parent is blocked while the child waits; a real service might use asynchronous completion to keep processing other requests.
