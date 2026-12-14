# Evolution Simulation — Technical Documentation

**Project:** Kodola\_PJV\_SEM  
**Platform:** Java 25 · JavaFX 23.0.1 · Maven  
**Author:** kodolmyk  
**Repository branch:** main

Migrated from gitlab.fel.cvut.cz (ČVUT FEL course B0B36PJV, semester project) with full history. An earlier prototype is on branch early-prototype.

## Build & Run

Requires JDK 25 and Maven.

```bash
mvn javafx:run          # run the application
mvn test                # run the JUnit 5 tests
mvn package             # build a runnable fat jar in target/
java -jar target/Kodola_PJV_SEM-1.0-SNAPSHOT.jar
```

A prebuilt `Evolution Simulator.jar` is also included in the repository root. User documentation: `user_manual.pdf`.

---

## 1. High-Level Architecture

The project follows a strict **four-layer component architecture** that enforces unidirectional data flow and full separation of concerns. No UI class holds simulation state, and no engine class imports JavaFX types.

```
┌─────────────────────────────────────────────────────────────────┐
│                         UI LAYER                                │
│  SimulationApp · UiController · SimulationRenderer              │
│  RightPanel · BottomPanel · StatsDisplay · GenerationDisplay    │
│  SurvivorsDisplay · LogLevelControl · WallModeControl           │
│  SpawnerControl · EngineResetControl · SimulationFileHandler    │
└───────────────────────────┬─────────────────────────────────────┘
                            │  reads state via getters
                            │  writes via callbacks (Consumer / Runnable / Supplier)
                            ▼
┌─────────────────────────────────────────────────────────────────┐
│                       ENGINE LAYER                              │
│  SimulationEngine · EvolutionManager · ActionHandler            │
│  SimulationPersistence · SimulationSnapshot                     │
└──────────────┬──────────────────────────────┬───────────────────┘
               │ queries / mutates            │ reads / places
               ▼                              ▼
┌──────────────────────────┐   ┌──────────────────────────────────┐
│      WORLD LAYER         │   │          ENTITY LAYER            │
│  WorldMap · CellType     │   │  Bio · Genome · Direction        │
│  Coordinates             │   │                                  │
└──────────────────────────┘   └──────────────────────────────────┘
```

**Data flow summary:**

- The **entity layer** holds pure domain state (bots, genomes, directions) with zero external dependencies.
- The **world layer** owns the grid state matrix, resource spawning, and out-of-bounds safety.
- The **engine layer** orchestrates tick execution, elitist selection, reproduction, and snapshot I/O. It imports from entity and world but never from ui.
- The **UI layer** reads engine state on each completed tick via `setOnSucceeded` and pushes updates to display components. It writes back only through narrow callback contracts (`Consumer<String>`, `Runnable`, `Supplier<SimulationEngine>`).

---

## 2. Technologies and Frameworks

| Technology | Version | Role in this application |
|---|---|---|
| **Java** | 25 (source/target) | Core language; records, enhanced switch expressions, pattern-compatible constructs |
| **JavaFX** | 23.0.1 | Rendering canvas, scene graph, UI controls, `ScheduledService` background threading |
| **Maven** | 3.x | Build lifecycle, dependency resolution, `javafx-maven-plugin` module-path wiring |
| **Jackson Databind** | 2.17.0 | JSON serialization and deserialization of `SimulationSnapshot` save files |
| **SLF4J / Logback Classic** | 1.5.32 | Structured logging; runtime log-level switching exposed through `LogLevelControl` |
| **JUnit Jupiter** | 5.10.2 | Unit testing for `Genome`, `Bio`, and `Direction` domain classes |
| **javafx-maven-plugin** | 0.0.8 | Sets `--module-path`, `--add-modules`, and `--enable-native-access=ALL-UNNAMED` for clean JavaFX startup |

---

## 3. Full Project Structural Hierarchy

```
src/
├── main/
│   └── java/
│       └── cz/cvut/fel/pjv/kodolmyk/
│           │
│           ├── Main.java                          ← application entry point (does not extend Application)
│           │
│           ├── entity/                            ← pure domain model (no framework dependencies)
│           │   ├── Bio.java                       ·  bot entity: position, health, genome, survival count
│           │   ├── Direction.java                 ·  enum: 8 compass vectors with dx/dy movement deltas
│           │   └── Genome.java                    ·  64-slot integer instruction array with cyclic addressing
│           │
│           ├── world/                             ← grid state management
│           │   ├── CellType.java                  ·  enum: EMPTY, FOOD, POISON, WALL
│           │   ├── Coordinates.java               ·  record: immutable (x, y) pair with add() helper
│           │   └── WorldMap.java                  ·  CellType[][] grid, resource spawning, bounds checks
│           │
│           ├── engine/                            ← simulation logic (no JavaFX imports)
│           │   ├── ActionHandler.java             ·  genome instruction decoder and per-bot executor
│           │   ├── EvolutionManager.java          ·  elitist selection, cloning, mutation, relocation
│           │   ├── SimulationEngine.java          ·  tick loop, generation lifecycle, snapshot API
│           │   ├── SimulationPersistence.java     ·  static DTO↔domain conversion utilities
│           │   └── SimulationSnapshot.java        ·  DTO root with BotData and CellData inner classes
│           │
│           └── ui/                                ← JavaFX presentation layer
│               ├── SimulationApp.java             ·  Application subclass: stage setup, game loop, input handlers
│               ├── UiController.java              ·  shared state hub: speed level, mouseMode, engine reference
│               ├── SimulationRenderer.java        ·  canvas painter: grid cells and living bot squares
│               ├── SimulationFileHandler.java     ·  Jackson save/load with FileChooser dialogs
│               ├── RightPanel.java                ·  iteration history labels, all-time record, save/load buttons
│               ├── BottomPanel.java               ·  thin assembler: delegates build() to 6 sub-components
│               ├── StatsDisplay.java              ·  current step count and speed level labels
│               ├── GenerationDisplay.java         ·  large-format generation number label
│               ├── SurvivorsDisplay.java          ·  8-slot survivor boxes with health, count, bot color tint
│               ├── LogLevelControl.java           ·  ComboBox for runtime Logback level switching
│               ├── WallModeControl.java           ·  3-button toggle: Cursor / Draw Walls / Erase Walls
│               ├── SpawnerControl.java            ·  +10 Food / +10 Poison / Clear Map buttons
│               └── EngineResetControl.java        ·  full simulation restart button
│
└── test/
    └── java/
        └── cz/cvut/fel/pjv/kodolmyk/
            ├── BioTest.java                       ·  survival count inheritance, mutation flag, health cap
            ├── DirectionTest.java                 ·  enum completeness and ordinal range validation
            └── GenomeTest.java                    ·  initialization, cloning, modulo wrapping, mutation bounds
```

---

## 4. Domain Layer & Core State Models

### 4.1 `WorldMap`

| Aspect | Detail |
|---|---|
| **Primary state** | `CellType[][] grid` — a 2D array of size `width × height` (default 64 × 36) |
| **Initialization** | Outer border permanently set to `WALL`; two internal wall segments (`x=16, y≤12` and `x=32, 12≤y≤24`) create path chokepoints that encourage diverse bot movement |
| **Cell operations** | `checkCell(Coordinates)` returns `WALL` for any out-of-bounds query, ensuring bots never need separate boundary guards; `setCell` is silently bounds-checked |
| **Resource management** | `spawnFood()` / `spawnPoison()` retry up to 100 random positions to find an `EMPTY` cell; `clearResources()` sweeps the full grid in a single pass |
| **Lifecycle role** | Shared singleton across all engine subsystems. Mutated by `ActionHandler` (food consumed, poison placed), `EvolutionManager` (bot relocation), and `SimulationEngine` (generation reset, snapshot restore) |

### 4.2 `Bio`

| Aspect | Detail |
|---|---|
| **Primary state** | `Coordinates position`, `int health` (range 35–90), `Direction direction`, `int instructionPointer`, `final int survivalCount`, `Genome genome`, `boolean mutated` |
| **Health bounds** | `setHealth(int)` clamps the value via `Math.min(value, HEALTH_MAX)`. No lower bound guard — callers explicitly set 0 to signal death |
| **Two constructors** | First-generation constructor seeds a fresh random `Genome` and a random `Direction`; the parent-based constructor deep-copies the parent genome, optionally calls `genome.mutate()`, and either inherits or resets `survivalCount` |
| **Color coding** | `getColor()` returns `#6b22ab` (purple) for normal bots and `#d1328f` (pink) for mutants, consumed by `SimulationRenderer` |
| **survivalCount immutability** | Declared `final`; subclasses must override `getSurvivalCount()` to supply incremented or restored values (used by `EvolutionManager` and `SimulationPersistence`) |
| **Lifecycle role** | Passive data carrier. All state transitions are externally driven by `ActionHandler` during tick execution |

### 4.3 `Genome`

| Aspect | Detail |
|---|---|
| **Primary state** | `int[] instructions` — fixed-size array of `MIND_SIZE = 64` integers, each in range `[0, 63]` |
| **Address model** | All reads and writes apply `Math.floorMod(address, 64)`, making the instruction space a cyclic ring. Negative addresses and values above 63 wrap correctly without special casing |
| **Construction modes** | Default constructor fills all 64 slots with `Random.nextInt(64)`; copy constructor performs a `System.arraycopy` for a deep clone |
| **Mutation** | `mutate()` selects 1–3 random slots and replaces each with a new random value. The bounded count preserves genetic relatedness between offspring and parent |
| **Lifecycle role** | Owned exclusively by one `Bio` instance. `ActionHandler` reads instructions via `getCommand(ip)` each cycle. `SimulationPersistence` reads and writes individual slots during snapshot serialization and restoration |

---

## 5. Core Simulation Subsystems

### 5.1 Evolutionary Loop & Genetics Engine

#### Generation Bounding — `SimulationEngine.nextTick()`

Each invocation of `nextTick()` advances the simulation by one step. The evolution threshold check occurs **twice** per tick to guarantee precision:

1. **Pre-tick check:** Before any bot acts, if `aliveCount ≤ END_BIOS_LIVE` (8), evolution triggers immediately. This handles the case where the previous tick already reduced the population to the threshold.
2. **Mid-tick check:** After each individual bot executes, the alive count is recomputed. Evolution fires the moment the count drops to the threshold and exits with an immediate `return`. This stops further bots from acting after the selection window has closed, preserving exactly 8 survivors.

```
┌─────────────────────────────────────────────────────────────┐
│  nextTick()                                                 │
│                                                             │
│  count alive bots                                           │
│       │                                                     │
│       ├─ ≤ 8 ──► triggerEvolution() ──► return             │
│       │                                                     │
│       └─ > 8 ──► for each alive bot:                        │
│                    executeBotBehavior(bot)                  │
│                    re-count alive bots                      │
│                         │                                   │
│                         ├─ ≤ 8 ──► triggerEvolution() ──► return
│                         │                                   │
│                         └─ > 8 ──► continue loop           │
│                  totalSteps++                               │
└─────────────────────────────────────────────────────────────┘
```

#### Genome Instruction Execution — `ActionHandler.executeBotBehavior()`

Each call processes up to 10 instruction cycles for a single bot. Instructions are decoded by numeric range:

| Range | Type | Terminal? | Effect |
|---|---|---|---|
| 0 – 7 | **Move** | Yes | Step into target cell; eat food (+10 HP), die on poison, lose 1 HP otherwise |
| 8 – 15 | **Grab / Transform** | Yes | Interact with adjacent cell without moving; can transmute poison into food |
| 16 – 23 | **Look** | No | Read the cell type ahead; advance IP by `cellType.ordinal() + 1` |
| 24 – 31 | **Rotate** | No | Shift facing direction by `commandValue mod 8` |
| 32 – 63 | **Jump** | No | Advance IP by the command value itself |

After a terminal instruction fires, or after 10 non-terminal cycles exhaust the limit, the bot's turn ends. If 10 cycles complete with no terminal instruction reached, the bot loses 1 HP as an idle penalty.

The IP advancement formula `IP += cellType.ordinal() + 1` is the key behavioral branching mechanism. The ordinal values are `EMPTY=0, FOOD=1, POISON=2, WALL=3`, so the same genome instruction can encode different reactions to different cell types depending on what the bot just encountered.

#### Elitist Selection & Repopulation — `EvolutionManager.breedNextGeneration()`

When `triggerEvolution()` fires, the alive bots at that exact moment become the parent pool. `EvolutionManager` applies elitist selection by taking the first `END_BIOS_LIVE` (8) alive bots, then refills the population to `MAX_BIOS_COUNT` (64):

```
For each of the 8 survivors:
  ├── 1× refreshed parent  (survivalCount + 1, identical genome)
  ├── 5× exact clones      (CHILDREN_PER_SURVIVOR = 64÷8 - 2 - 1 = 5)
  └── 2× mutants           (MUTANT_COUNT = 2, genome mutated, survivalCount reset to 0)

Total offspring: 8 × (1 + 5 + 2) = 64 bots ✓
```

Because `Bio.survivalCount` is `final`, `EvolutionManager` wraps each survivor in an anonymous subclass that overrides `getSurvivalCount()` to return `parent.getSurvivalCount() + 1`. This upgraded wrapper is passed as the `parent` argument to the clone constructors, which inherit the incremented value without requiring a public setter on `Bio`.

After breeding, every new bot is relocated to a random empty cell via rejection sampling so that starting position confers no survival advantage.

---

### 5.2 Real-Time Multithreading Subsystem

The JavaFX Application Thread must never be blocked by simulation computations. The project uses `ScheduledService<Void>` to decouple background simulation work from foreground rendering.

#### Thread Architecture

```
┌──────────────────────────────────────────────────────────────┐
│  JavaFX Application Thread                                   │
│  ┌─────────────────────────────────────────────────────┐    │
│  │  SimulationApp.start()                              │    │
│  │  ├── initGameLoop(gc)  — creates ScheduledService   │    │
│  │  └── scene / stage setup                            │    │
│  └─────────────────────────────────────────────────────┘    │
│  ┌─────────────────────────────────────────────────────┐    │
│  │  setOnSucceeded callback (always fires on FX thread)│    │
│  │  ├── renderer.render(gc, engine)                    │    │
│  │  └── uiController.updatePanels()                    │    │
│  └─────────────────────────────────────────────────────┘    │
└──────────────────────────────────────────────────────────────┘
              ▲  onSucceeded fires here
              │
┌─────────────┴────────────────────────────────────────────────┐
│  Background Worker Thread  (managed by ScheduledService)     │
│  Task.call() — invoked every 50 ms                           │
│                                                              │
│  int level = uiController.getSpeedLevel()                    │
│  switch (level):                                             │
│    case 0 → return null  (paused, no ticks)                  │
│    case 1 → engine.nextTick() × 1                            │
│    case 2 → engine.nextTick() × 10                           │
│    case 3 → engine.nextTick() × 100                          │
│    case 4 → engine.nextTick() × 1 000                        │
│    case 5 → engine.nextTick() × 10 000                       │
└──────────────────────────────────────────────────────────────┘
```

#### Thread-Safety Guarantee

The background `Task.call()` only invokes `engine.nextTick()` — it never touches the JavaFX scene graph. All reads of UI-bound state (`speedLevel`, `simulationEngine` reference) access fields on `UiController`, which are written exclusively on the FX thread (by the key event handler and by `setOnSucceeded`). This single-writer discipline eliminates the need for explicit synchronization primitives.

The `simulationEngine` reference inside `UiController` may be replaced by `restart()`. The game loop calls `uiController.getSimulationEngine()` on every tick batch rather than caching the reference, so a restart transparently routes all subsequent ticks to the new engine instance without any stale-reference risk.

---

## 6. Data Transfer & State Serialization Framework

### 6.1 DTO-Based Architecture

Direct Jackson serialization of `Bio` is not viable for three reasons:

- `Bio.survivalCount` is `final` and has no setter — Jackson cannot write to it during deserialization.
- `Genome` holds a raw `int[]` inside a class not annotated for Jackson.
- Live `Bio` instances carry behavioral state (instruction pointer, direction) that must be captured atomically at save time and fully restored on load.

`SimulationSnapshot` is a dedicated **Data Transfer Object** that flattens the entire simulation state into Jackson-compatible structures:

```
SimulationSnapshot
├── int currentGeneration
├── int totalSteps
├── int mapWidth, mapHeight
├── List<Integer> generationHistory   (last up-to-10 generation step counts)
├── int allTimeRecord
├── List<BotData>              ← one record per Bio instance
│   ├── int x, y              (position)
│   ├── int health
│   ├── Direction direction
│   ├── int instructionPointer
│   ├── int survivalCount
│   ├── boolean mutated
│   └── int[] instructions    (full 64-slot genome copy)
└── List<CellData>             ← sparse: only non-EMPTY cells stored
    ├── int x, y
    └── CellType type
```

`BotData` stores a flat copy of every `Bio` field, including a direct `int[]` copy of the genome extracted via `getCommand(i)` for all 64 addresses. This fully decouples the JSON schema from the `Bio` class hierarchy and its final-field constraints.

### 6.2 Jackson-Based Persistence — `SimulationFileHandler`

The file handler receives a `Supplier<SimulationEngine>` rather than a direct engine reference. This ensures that a `restart()` event replacing the engine inside `UiController` does not leave the handler pointing at a stale object — the supplier resolves the current engine at the exact moment the user clicks Save or Load.

#### Save path (`saveToFile`):

```
User clicks "Save State"
  → FileChooser.showSaveDialog()
  → engineSupplier.get().createSnapshot()
      → SimulationPersistence.createSnapshot(bots, worldMap, generation, steps,
                                              generationHistory, allTimeRecord)
          → stream bots to BotData::new    (copies all fields + full 64-slot genome)
          → scan grid: store cells where type != EMPTY only
             (skipping empty cells compresses the JSON output significantly)
          → return SimulationSnapshot(...)
  → mapper.writerWithDefaultPrettyPrinter().writeValue(file, snapshot)
```

#### Load path (`loadFromFile`):

```
User clicks "Load State"
  → FileChooser.showOpenDialog()
  → mapper.readValue(file, SimulationSnapshot.class)
  → engineSupplier.get().loadSnapshot(snapshot)
      → restore currentGeneration, totalSteps, generationHistory, allTimeRecord
      → wipe entire grid to EMPTY, then replay snapshot.modifiedCells
          (walls, food and poison are all restored from the snapshot)
      → SimulationPersistence.deserializeBots(snapshot.getBots())
          → for each BotData:
              construct Bio at recorded position
              set health, direction, instructionPointer, mutated
              restore all 64 genome instructions via setCommand(i, value)
              construct finalizedBot as anonymous Bio subclass
                  overriding getSurvivalCount() → savedSurvivalCount
                  (workaround: survivalCount is final, unreachable after construction)
              copy all mutable state into finalizedBot
              add to result list
  → onStateLoaded.run()   →  UiController.updatePanels()
```

The grid restoration replays only the non-empty cells from the snapshot onto a fully wiped grid. Every cell — including the outer and inner walls — is first set to `EMPTY`; since walls are non-empty they are stored in the snapshot and come back with food, poison and user-drawn walls. `WorldMap.initializeMap()` is not called during load.

---

## 7. Decoupled UI & Graphical Rendering System

### 7.1 Rendering Isolation — `SimulationRenderer`

`SimulationRenderer` has zero coupling to the UI control hierarchy. Its constructor accepts only `WorldMap` and `cellSize`; its single public method `render(GraphicsContext gc, SimulationEngine engine)` is a pure drawing function with no side effects on application state.

#### Render pass sequence (two-pass per frame):

**Pass 1 — Grid:**  
Iterates every `(x, y)` cell in row-major order. Each cell is filled with a type-specific solid color (`WALL=gray`, `FOOD=#00aa00`, `POISON=#ff0000`, `EMPTY=black`). A `#2A2A2A` 0.5 px grid line is drawn over each cell to separate them visually without dominating the scene.

**Pass 2 — Bots:**  
Iterates `engine.getBots()`, skipping any bot with `health ≤ 0`. For each living bot, a colored rectangle is drawn inset by 1 px (so the bot square does not overlap grid lines). The bot's current health value is rendered as centered white bold text inside the rectangle.

`SimulationRenderer.render()` is called exclusively from within the `setOnSucceeded` callback, which the JavaFX platform always fires on the Application Thread. Writing to a `GraphicsContext` is therefore inherently thread-safe by framework contract, requiring no additional synchronization.

### 7.2 UI Component Hierarchy

The UI layer is built from composable, single-responsibility components rather than a single monolithic controller. Each component owns its label and node references and exposes a narrow `build() → Node` interface and an optional `update(...)` method for live data refresh.

```
UiController
├── RightPanel
│   ├── buildHistorySection()   — 10 × Label showing last 10 generation step counts
│   ├── buildRecordSection()    — all-time maximum step count label
│   ├── buildSaveButton()       — delegates click to SimulationFileHandler.saveToFile()
│   └── buildLoadButton()       — delegates click to SimulationFileHandler.loadFromFile()
│
└── BottomPanel  (thin assembler, delegates to 6 sub-components)
    ├── StatsDisplay             — current step count + active speed level text
    ├── SurvivorsDisplay         — 8 survivor boxes: health, survival count, bot color
    ├── GenerationDisplay        — large-format current generation number
    ├── LogLevelControl          — ComboBox wired to Logback root logger at runtime
    ├── WallModeControl          — 3-button toggle: Cursor / Draw Walls / Erase Walls
    ├── SpawnerControl           — +10 Food / +10 Poison / Clear Map grid
    └── EngineResetControl       — Restart button
```

`UiController.updatePanels()` is the single contact point between the game loop and all display components. It calls `rightPanel.update(engine)` and `bottomPanel.update(engine, speedLevel)`, each of which delegates to its sub-components. No display component holds a reference to the engine — they receive only the data their `update()` method signature requires, making each component independently testable and replaceable.

`WallModeControl`, `SpawnerControl`, and `EngineResetControl` are **pure control widgets** with no `update()` method. They produce actions through callbacks rather than displaying simulation state, fully satisfying the Single Responsibility Principle.

---

## 8. Applied Software Design Patterns

### 8.1 MVC-Style Separation

| Role | Classes |
|---|---|
| **Model** | `WorldMap`, `Bio`, `Genome`, `Direction`, `Coordinates`, `CellType` |
| **Controller** | `SimulationEngine`, `ActionHandler`, `EvolutionManager`, `UiController` |
| **View** | `SimulationRenderer`, `RightPanel`, `BottomPanel` and all six sub-display / control classes |

The engine layer never imports JavaFX; the UI layer never directly mutates simulation state. `UiController` mediates between the two by exposing speed and mouseMode state and maintaining an always-current `getSimulationEngine()` reference that survives restarts.

### 8.2 Component-Based UI Decomposition

Each bottom-panel element is extracted into its own class with a single visual responsibility. `BottomPanel` is a thin assembler that calls `build()` on each component and adds the result to the HBox. Individual controls are independently replaceable, independently testable, and keep `BottomPanel` itself under 50 lines.

### 8.3 Callback / Consumer Pattern

Interaction state flows from child UI components to `UiController` through functional interfaces, never through direct reverse references:

| Component | Callback type | Purpose |
|---|---|---|
| `WallModeControl` | `Consumer<String>` | Reports mode changes (`"WALL"`, `"ERASE"`, `"NONE"`) to `UiController` |
| `EngineResetControl` | `Runnable` | Triggers `UiController.restart()` without the button knowing anything about the engine |
| `SpawnerControl` | Direct `WorldMap` reference | Mutates the world directly (no controller needed — single clear responsibility) |
| `BottomPanel` | Passes through from `UiController` | Forwards callbacks to `WallModeControl` and `EngineResetControl` without owning them |

### 8.4 Supplier Pattern (Deferred Reference Resolution)

`RightPanel` and `SimulationFileHandler` accept a `Supplier<SimulationEngine>` instead of a direct engine reference. This is required because `UiController.restart()` replaces the `simulationEngine` field with a fresh instance. Any component holding a captured reference would silently point to the discarded engine after a restart. The supplier resolves the reference at call time, transparently picking up replacements with no additional wiring.

### 8.5 Data Transfer Object (DTO) Pattern

`SimulationSnapshot` and its inner classes `BotData` and `CellData` are pure DTOs. They contain only flat, Jackson-serializable fields with standard getters and setters. The domain classes `Bio`, `Genome`, and `WorldMap` are never passed to Jackson directly; `SimulationPersistence` handles the full bidirectional translation as a dedicated conversion layer.

### 8.6 Template Method — JavaFX `ScheduledService`

`SimulationApp.initGameLoop()` provides concrete implementations of `createTask()` inside an anonymous `ScheduledService` subclass. The JavaFX framework owns the scheduling lifecycle (interval management, thread dispatch, success callback delivery) while the application supplies only the computation body. This is a direct application of the Template Method pattern: the invariant part (lifecycle management) lives in the framework superclass; the variant part (what to compute) lives in the overriding subclass.

### 8.7 Anonymous Subclass Override (`survivalCount` Restoration)

`Bio.survivalCount` is `final` to prevent casual modification. Two locations need to produce a `Bio` with a specific value differing from what the constructor would normally calculate:

- **`EvolutionManager`** — needs `parent.getSurvivalCount() + 1` for the refreshed parent.
- **`SimulationPersistence`** — needs to restore an arbitrary saved integer.

Both use the same technique: construct an anonymous subclass overriding `getSurvivalCount()` to return the desired value, then pass that instance as the `parent` argument to a cloning constructor. The cloning constructor calls `parent.getSurvivalCount()`, which resolves to the overridden method. This preserves the `final` invariant while supplying the correct value without adding a setter to `Bio`.

### 8.8 Utility Class (Static Facade, Private Constructor)

`SimulationPersistence` is a stateless utility class with a private constructor and exclusively `public static` methods. It has no instance state, no dependencies injected through construction, and no lifecycle. This makes it trivially testable in isolation and prevents misuse as a stateful collaborator.

### 8.9 Observer via `setOnSucceeded`

The game loop uses `setOnSucceeded` as a lightweight observer hook. The background `Task` is the observable subject; `setOnSucceeded` is the observer registration. When the task completes, the JavaFX platform delivers the event on the Application Thread, where rendering and panel refresh execute safely. This eliminates any need for `Platform.runLater()` calls scattered through the codebase and keeps the threading contract implicit in the framework.

---

## Appendix — Key Simulation Constants

| Constant | Value | Location | Meaning |
|---|---|---|---|
| `GRID_WIDTH` | 64 | `SimulationApp` | Grid columns |
| `GRID_HEIGHT` | 36 | `SimulationApp` | Grid rows |
| `CELL_SIZE` | 18 px | `SimulationApp` | Pixel width and height of each cell |
| `RIGHT_PANEL_WIDTH` | 260 px | `SimulationApp` | Width of the right status sidebar |
| `BOTTOM_PANEL_HEIGHT` | 160 px | `SimulationApp` | Height of the bottom control bar |
| `MAX_BIOS_COUNT` | 64 | `EvolutionManager` | Total bot population per generation |
| `END_BIOS_LIVE` | 8 | `EvolutionManager` | Alive-bot count that triggers evolution |
| `MUTANT_COUNT` | 2 | `EvolutionManager` | Mutant offspring produced per survivor |
| `CHILDREN_PER_SURVIVOR` | 5 | `EvolutionManager` | Identical clone offspring per survivor |
| `MIND_SIZE` | 64 | `Genome` | Instruction slots per genome |
| `HEALTH_MAX` | 90 | `Bio` | Maximum bot health |
| `HEALTH_START` | 35 | `Bio` | Starting health for every new bot |
| `HEALTH_PLUS` | 10 | `ActionHandler` | Health gained from consuming food |
| Service interval | 50 ms | `SimulationApp` | ScheduledService repeat period |
| Speed level range | 0 – 5 | `UiController` | 0 = paused, 5 = 10 000 ticks per interval |
| Initial food units | 60 | `SimulationApp` | Spawned at startup and after each evolution |
| Initial poison units | 60 | `SimulationApp` | Spawned at startup and after each evolution |
| Max instruction cycles | 10 | `ActionHandler` | Per-bot non-terminal instruction limit per tick |
| Spawn retry limit | 100 | `WorldMap` | Max attempts to find an empty cell for a resource |
