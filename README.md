# PROG2004 Assessment 2 — Theme Park Attraction and Visitor Management System

Individual Java project modelling a theme park's attractions, visitors, staff,
waiting lines, visit history, backup/restore and concurrent operation.

## Requirements

- JDK 21 (or a compatible Java version)
- No external libraries; only standard Java SE classes used in the unit

## How to compile and run

From the project root (the folder containing `src`):

```bash
# Compile
javac -d bin -encoding UTF-8 src/*.java

# Run the demonstration (Part 1 - Part 8 in sequence)
java -cp bin AssignmentTwo
```

The program prints a console log for every action: visitors joining the line,
cycles running or being refused, history lookups, backup/restore results, and the
final concurrent park total.

## Project structure

| Class | Responsibility |
|---|---|
| `Person` | Abstract base: numeric-only ID, name, age, validation, read-only access |
| `Staff` | Park staff; role and experience; performs inspections on any `Inspectable` |
| `Visitor` | Park visitor; `Comparable` by age; equality/hashCode based on ID |
| `VisitorNameComparator` | Secondary ordering: name, then age for ties |
| `Inspectable` | Interface for anything that can be closed, inspected and reopened |
| `Attraction` | Abstract attraction: operator, waiting line, history, batch size, cycle count; shared `runCycle()` template |
| `Ride` | Runs only when someone is waiting; inspectable |
| `Show` | Runs even to an empty house; not inspectable |
| `Toilet` | Standalone facility that implements `Inspectable` |
| `Park` | Holds attractions in a `HashMap`; counts distinct visitors in a `HashSet` |
| `ParkBackup` | Saves/loads park state to a text file; tolerates missing or malformed records |
| `AssignmentTwo` | `main` method split into the eight assessment parts |

## Design decisions

### Object-oriented pillars

- **Encapsulation** — identity fields are `private` with read-only getters;
  invalid values are rejected in the constructors.
- **Inheritance** — `Staff`/`Visitor` extend `Person`; `Ride`/`Show` extend
  `Attraction`.
- **Polymorphism** — an `Attraction` reference may hold a `Ride` or `Show`;
  an `Inspectable` reference may hold a `Ride` or a `Toilet`.
- **Abstraction** — shared machinery lives in the abstract `Attraction` class;
  the inspectable contract lives in the `Inspectable` interface.

### Collections

- `Queue` (`LinkedList`) — FIFO waiting line, no fixed capacity.
- `ArrayList` — visit history; ordered and allows repeated visits.
- `HashMap` — direct lookup of an attraction by its identifier.
- `HashSet` — park-wide distinct visitor count; relies on visitor ID equality.
- `Comparable` — age ordering; `Comparator` — name-then-age ordering.

### Input / output

- Park state is written to one comma-separated text file, one record per line.
- Missing files and malformed lines are reported and skipped; resources are
  closed automatically with try-with-resources.

### Concurrency

- Attractions run on a fixed thread pool; `Future` collects each task's result;
  `awaitTermination` waits for all tasks to finish.
- The shared park-wide total uses an `AtomicInteger` to avoid lost updates.

## Submission checklist

- [ ] Rename project folder to `A2-<MySCU username>` and zip as `A2-<username>.zip`
- [ ] GitHub repository link added to `AssignmentTwo.java` comments
- [ ] WakaTime report attached (`A2-<username>-WakaTime.[png/jpg/pdf]`)
- [ ] Short explanation video uploaded to OneDrive; link added in comments
- [ ] GenAI declaration completed in `AssignmentTwo.java` comments
