# P04 · Hotel booking app (Java)

This is the completed P04 Java project, based on the supplied P03 project and P04 Java reference.

## Requirements
- Java 17 or newer
- Maven 3.8+
- Internet access on the first Maven test run to download JUnit

## Run from this folder

```bash
mvn test
mvn compile
java -cp target/classes hotelbooking.Main
java -cp target/classes hotelbooking.Main --race
```

## Project structure

- `src/main/java/hotelbooking/` — domain classes, interfaces, implementations, booking service and demo.
- `src/test/java/hotelbooking/BookingServiceTests.java` — eight JUnit tests, including notification failure and SMS substitution.
- `docs/requirements.md` — P03 requirements plus P04 rule R6.
- `docs/design-notes.md` — P03 notes plus P04 refactoring, SOLID and proof notes.
- `docs/diagrams.drawio` — original P03 diagrams plus `Classes - after`.

P04 preserves the P03 demo behaviour. The race demo still demonstrates the known double-booking race; fixing it is outside this refactoring.
