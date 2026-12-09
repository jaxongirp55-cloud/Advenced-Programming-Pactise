# P03 — Hotel Booking, First Version

P03 is a standalone Maven project. It deliberately keeps the first-version design simple: one application class file, in-memory storage, and no Spring Boot or database.

## Build and test

Requirements: JDK 17+ and Maven 3.9+.

From this folder:

```powershell
mvn clean test
mvn package
java -cp target/classes p03.HotelBooking
java -cp target/classes p03.HotelBooking --race
```

The Maven suite checks search, booking, date clashes, half-open checkout boundaries, cancellation, lookup by reservation ID, and the intentional race demonstration.

## P03 requirements

- **R1 — Search:** list rooms available for a date range.
- **R2 — Book:** reserve a room and return its booking ID.
- **R3 — No clash:** reject overlapping confirmed stays and invalid dates.
- **R4 — Cancel:** mark a reservation cancelled so it no longer blocks dates.
- **R5 — View:** retrieve reservation details by ID.

A stay is half-open: check-in is included and check-out is excluded. 12–14 November and 14–16 November therefore do not overlap.

## Intentional race demonstration

`--race` deliberately shows two concurrent requests being accepted for the same room and dates. This is the P03 check-then-act race exercise. It is intentionally not fixed here; database-level protection is introduced later in P09.

## Diagrams and design evidence

See `docs/diagrams.drawio` (editable UML pages), `docs/requirements.md`, and `docs/design-notes.md`.

## Original one-file package

`P03-Java-Project.zip` is retained as the original standalone version supplied for the practice. The Maven project under `src/` is the independently buildable version.
