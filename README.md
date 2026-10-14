# MicroLife — Evolutionary Simulator

An object-oriented 2D grid simulation where autonomous agents (bots) evolve through genetic code instructions, navigate their environment, consume food, avoid hazards, and reproduce across generations.

Developed as a semester project for **CTU in Prague (FEL ČVUT)**.

---

## Features

- **Genetic-Driven Behavior:** Each bot contains an internal genome consisting of 64 modular instructions governing movement, direction changes, and environmental interactions.
- **Natural Selection & Evolution:** When population thresholds drop, surviving bots replicate their genetic material with potential mutations.
- **Custom JavaFX Visualization:** High-performance direct grid rendering via a dedicated `SimulationCanvas`.
- **State Persistence:** Export and import simulation snapshots using JSON serialization.
- **Clean Architecture:** Strict package segregation (`logic`, `gui`, `util`) following object-oriented design patterns.

---

## Architecture & Class Design

The project uses modular separation of concerns:

src/main/java/
└── microlife/
├── gui/       # Visual interface and application loop
├── logic/     # Domain entities, world state, and genetics
└── util/      # Configuration constants and JSON serialization


### Class Responsibilities

| Package | Class | Description |
| :--- | :--- | :--- |
| `logic` | `AbstractEntity` | Abstract base class managing 2D coordinates `(x, y)` for all objects on the map. |
| `logic` | `Bot` | Entity extending `AbstractEntity`. Tracks `health`, `direction`, and executes genome steps. |
| `logic` | `Genome` | Data structure holding 64 instructions and address pointer logic for program execution. |
| `logic` | `World` | Holds the 45×24 grid, manages the active bot list, and controls per-tick state progression. |
| `gui` | `SimulationApp` | JavaFX entry point; manages the window lifecycle and main scene setup. |
| `gui` | `SimulationCanvas` | Dedicated canvas rendering the grid cells, bots, food, and environmental hazards. |
| `util` | `Config` | Central configuration values (`GRID_WIDTH`, `GRID_HEIGHT`, `MAX_BOTS`, logging toggles). |
| `util` | `StorageManager` | Handles JSON file persistence using Jackson to save and restore simulation states. |

### Relationships & OOP Principles

- **Inheritance:** `Bot` $\rightarrow$ `AbstractEntity` (shared spatial attributes).
- **Composition:** `Bot` holds exactly one `Genome` (`1:1`). A bot cannot function without its genetic program.
- **Aggregation:** `World` contains a dynamic collection `List<Bot>` (`1:*`). The world directs life cycles, but bots operate as distinct agents.
- **Association:** `SimulationApp` and `SimulationCanvas` interface with `World` to render frames and manage controls.

---

## Simulation Lifecycle

[ INITIALIZATION ] ──> [ RUNNING ] <───> [ PAUSED ]
│                  │
(low pop)          (save / load)
│                  │
v                  v
[ EVOLUTION ]       [ JSON FILE ]
│
(repopulate)
│
v
[ RUNNING ] ───> [ SHUTDOWN ]


1. **`INITIALIZATION`**: Loads configuration, sets up `World`, and spawns the initial generation with randomized genomes.
2. **`RUNNING`**: Main game loop processing entity ticks (actions, energy drain, collisions, death).
3. **`PAUSED`**: Halts ticks to inspect entities, tweak runtime settings, or persist state.
4. **`EVOLUTION`**: Triggers reproduction of top-performing genomes with mutations to seed the next generation.
5. **`SHUTDOWN`**: Flushes state and releases graphical and runtime resources.

---

## Tech Stack

- **Language:** Java 25
- **Build System:** Apache Maven
- **GUI:** JavaFX
- **Serialization:** Jackson (JSON)
- **Testing:** JUnit 5

---

## Getting Started

### Prerequisites

- **JDK 25** or compatible modern OpenJDK
- **Maven 3.9+**

### Build & Run

```bash
# Clone the repository
git clone [https://github.com/mkodola/microlife.git](https://github.com/mkodola/microlife.git)
cd microlife

# Build the project
mvn clean package

# Execute the simulation
mvn javafx:run

Running Tests
Bash

mvn test
```
Author

Mykhailo Kodola

Faculty of Electrical Engineering, Czech Technical University in Prague (FEL ČVUT)
