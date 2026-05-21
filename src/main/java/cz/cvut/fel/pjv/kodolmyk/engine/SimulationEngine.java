package cz.cvut.fel.pjv.kodolmyk.engine;

import cz.cvut.fel.pjv.kodolmyk.entity.Bio;
import cz.cvut.fel.pjv.kodolmyk.world.CellType;
import cz.cvut.fel.pjv.kodolmyk.world.Coordinates;
import cz.cvut.fel.pjv.kodolmyk.world.WorldMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Core simulation loop controller.
 */
public class SimulationEngine {
    private static final Logger log = LoggerFactory.getLogger(SimulationEngine.class);

    private final WorldMap worldMap;
    private final ActionHandler actionHandler;
    private final EvolutionManager evolutionManager;
    private List<Bio> bots;
    private int currentGeneration;
    private int totalSteps;
    private final Random random = new Random();
    private final List<Integer> generationHistory = new ArrayList<>();
    private List<Bio> lastSurvivors = new ArrayList<>();
    private int allTimeRecord = 0;

    private static final int RESOURCE_SPAWN_COUNT = 60;
    private static final int MAX_GENERATION_HISTORY = 10;

    /**
     * Initializes the engine and spawns the first generation of bots on the given world map.
     *
     * @param worldMap the grid used throughout the entire simulation lifetime
     */
    public SimulationEngine(final WorldMap worldMap) {
        this.worldMap = worldMap;
        this.actionHandler = new ActionHandler(worldMap);
        this.evolutionManager = new EvolutionManager(worldMap);
        this.bots = new ArrayList<>();
        this.currentGeneration = 1;
        this.totalSteps = 0;
        log.info("Simulation initialized. First generation spawning.");
        initializeFirstGeneration();
    }

    private void initializeFirstGeneration() {
        bots.clear();
        // Retry random positions until enough bots are placed on empty cells
        while (bots.size() < EvolutionManager.MAX_BIOS_COUNT) {
            final int x = random.nextInt(worldMap.getWidth());
            final int y = random.nextInt(worldMap.getHeight());
            final Coordinates pos = new Coordinates(x, y);
            if (worldMap.checkCell(pos) == CellType.EMPTY) {
                bots.add(new Bio(pos));
            }
        }
    }

    /**
     * Advances the simulation by one tick.
     */
    public void nextTick() {
        final long aliveCount = bots.stream().filter(b -> b.getHealth() > 0).count();
        if (aliveCount <= EvolutionManager.END_BIOS_LIVE) {
            triggerEvolution();
            return;
        }
        for (final Bio bot : bots) {
            if (bot.getHealth() > 0) {
                actionHandler.executeBotBehavior(bot);
                // Check after each individual bot so we stop as soon as the threshold is reached
                final long currentAlive = bots.stream().filter(b -> b.getHealth() > 0).count();
                if (currentAlive <= EvolutionManager.END_BIOS_LIVE) {
                    triggerEvolution();
                    return;
                }
            }
        }
        totalSteps++;
    }

    private void triggerEvolution() {
        final List<Bio> survivors = bots.stream().filter(b -> b.getHealth() > 0).toList();
        this.lastSurvivors = new ArrayList<>(survivors);
        log.info("Generation {} completed.", currentGeneration);

        // Record totalSteps before resetting so history reflects this generation's duration
        generationHistory.add(0, totalSteps);
        if (generationHistory.size() > MAX_GENERATION_HISTORY) generationHistory.remove(MAX_GENERATION_HISTORY);

        final List<Bio> nextGen = evolutionManager.breedNextGeneration(bots);
        worldMap.clearResources();
        for (int i = 0; i < RESOURCE_SPAWN_COUNT; i++) worldMap.spawnFood();
        for (int i = 0; i < RESOURCE_SPAWN_COUNT; i++) worldMap.spawnPoison();

        if (nextGen.isEmpty()) {
            log.warn("Extinction detected. Resetting to Generation 1.");
            initializeFirstGeneration();
            currentGeneration = 1;
        } else {
            bots = nextGen;
            currentGeneration++;
            log.debug("Advanced to Generation {}", currentGeneration);
        }
        // Update record before resetting so the just-completed generation is considered
        if (totalSteps > allTimeRecord) allTimeRecord = totalSteps;
        totalSteps = 0;
    }

    /**
     * Creates a serializable snapshot of the current simulation state for saving to disk.
     *
     * @return a SimulationSnapshot capturing all bots, grid cells, and counters
     */
    public SimulationSnapshot createSnapshot() {
        return SimulationPersistence.createSnapshot(bots, worldMap, currentGeneration, totalSteps,
                new ArrayList<>(generationHistory), allTimeRecord);
    }

    /**
     * Restores the simulation state from a previously saved snapshot.
     *
     * @param snapshot the snapshot to load
     */
    public void loadSnapshot(final SimulationSnapshot snapshot) {
        this.currentGeneration = snapshot.getCurrentGeneration();
        this.totalSteps = snapshot.getTotalSteps();
        this.generationHistory.clear();
        if (snapshot.getGenerationHistory() != null) {
            this.generationHistory.addAll(snapshot.getGenerationHistory());
        }
        this.allTimeRecord = snapshot.getAllTimeRecord();

        // Wipe the entire grid first, then restore only the cells stored in the snapshot
        worldMap.clearResources();
        for (int x = 0; x < worldMap.getWidth(); x++) {
            for (int y = 0; y < worldMap.getHeight(); y++) {
                worldMap.setCell(new Coordinates(x, y), CellType.EMPTY);
            }
        }
        for (final SimulationSnapshot.CellData cell : snapshot.getModifiedCells()) {
            worldMap.setCell(new Coordinates(cell.getX(), cell.getY()), cell.getType());
        }
        this.bots = SimulationPersistence.deserializeBots(snapshot.getBots());
    }

    public List<Bio> getBots() { return bots; }
    public int getCurrentGeneration() { return currentGeneration; }
    public int getTotalSteps() { return totalSteps; }
    public List<Integer> getGenerationHistory() { return generationHistory; }
    public List<Bio> getLastSurvivors() { return lastSurvivors; }

    /**
     * Returns the all-time best step count, including the current in-progress generation.
     * Delegates record tracking to the engine so saved/loaded values survive across sessions.
     *
     * @return the maximum step count observed across all completed and ongoing generations
     */
    public int getAllTimeRecord() { return Math.max(allTimeRecord, totalSteps); }
}
