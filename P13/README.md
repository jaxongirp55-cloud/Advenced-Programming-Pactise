# P13 — Service-boundary design studio

This practice is the design-only extension of the integrated P12c hotel-booking application. It does not introduce production-code changes. The evidence and deliverables are kept at repository level so P14 can continue from the same project:

- `../docs/service-boundaries.md` — runtime inventory, boundary ownership and failure checklist.
- `../docs/scorecard.md` — S1–S7 scorecard with a stated operational cost plan.
- `../docs/adr-009-stay-one-app.md` — architecture decision and reversal conditions.
- `../docs/quality-scenarios.md` — S7 release-independence scenario.
- `../diagrams/architecture.drawio` — new Service boundaries page.
- `../docs/design-notes.md` — P13 design note.

**Important:** the source-derived failure expectations are not claimed as observed runtime evidence. Complete the Docker experiments and record actual event/reservation IDs and output before self-assessing P13 as fully verified.

Run the integrated build from this folder with:

```bash
mvn clean test
```

This POM compiles the canonical source and test suite in `../src`, matching the portfolio's P06–P12c build convention.
