# MicroLife – evolutionary simulation (Java / JavaFX)

Semester project for Programming in Java (PJV) at ČVUT FEL. The goal is a 2D grid world where bots driven by a small genetic program look for food, avoid poison and evolve over generations.

**Status: early stage.** What the code does today:

- `WorldMap` – a 64×36 grid of `CellType` cells (`EMPTY`, `FOOD`, `POISON`, `WALL`) with outer walls and two inner walls; out-of-bounds lookups count as walls
- `Genome` – a program of 64 instructions (values 0–63); can be created at random, copied from a parent and mutated (1–3 random genes replaced)
- `Direction` – 8 directions with dx/dy offsets and relative rotation (`getTargetDirection`)
- `Coordinates` – an immutable `record` for grid positions
- `Main` – a JavaFX window that draws the grid on a `Canvas` (16 px cells) with empty side and bottom panels reserved for the info panels
- `Launcher` – entry point that starts `Main`

Bots, the simulation loop, saving state to JSON (Jackson) and unit tests (JUnit 5) are planned; the dependencies are already in `pom.xml`. The design for the finished app is in [MicroLife_TechDoc.pdf](MicroLife_TechDoc.pdf) (in Czech).

## Tech stack

Java 25, Maven, JavaFX 21, Logback.

## Build and run

Requires JDK 25 and Maven.

```bash
git clone https://github.com/mkodola/cvut-pjv-semestral-microlife.git
cd cvut-pjv-semestral-microlife
mvn javafx:run
```

Migrated from gitlab.fel.cvut.cz/kodolmyk/pjv-2026-microlife-kodolmyk with full history.
