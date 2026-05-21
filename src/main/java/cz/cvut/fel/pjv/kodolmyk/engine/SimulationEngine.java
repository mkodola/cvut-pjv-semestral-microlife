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

    public SimulationEngine(WorldMap worldMap) {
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
        while (bots.size() < EvolutionManager.MAX_BIOS_COUNT) {
            int x = random.nextInt(worldMap.getWidth());
            int y = random.nextInt(worldMap.getHeight());
            Coordinates pos = new Coordinates(x, y);
            if (worldMap.checkCell(pos) == CellType.EMPTY) {
                bots.add(new Bio(pos));
            }
        }
    }

    public void nextTick() {
        long aliveCount = bots.stream().filter(b -> b.getHealth() > 0).count();
        if (aliveCount <= EvolutionManager.END_BIOS_LIVE) {
            triggerEvolution();
            return;
        }
        for (Bio bot : bots) {
            if (bot.getHealth() > 0) {
                actionHandler.executeBotBehavior(bot);
                long currentAlive = bots.stream().filter(b -> b.getHealth() > 0).count();
                if (currentAlive <= EvolutionManager.END_BIOS_LIVE) {
                    triggerEvolution();
                    return;
                }
            }
        }
        totalSteps++;
    }

    private void triggerEvolution() {
        List<Bio> survivors = bots.stream().filter(b -> b.getHealth() > 0).toList();
        this.lastSurvivors = new ArrayList<>(survivors);
        log.info("Generation {} completed.", currentGeneration);
        generationHistory.add(0, totalSteps);
        if (generationHistory.size() > 10) generationHistory.remove(10);

        List<Bio> nextGen = evolutionManager.breedNextGeneration(bots);
        worldMap.clearResources();
        for (int i = 0; i < 60; i++) worldMap.spawnFood();
        for (int i = 0; i < 60; i++) worldMap.spawnPoison();

        if (nextGen.isEmpty()) {
            log.warn("Extinction detected. Resetting to Generation 1.");
            initializeFirstGeneration();
            currentGeneration = 1;
        } else {
            bots = nextGen;
            currentGeneration++;
            log.debug("Advanced to Generation {}", currentGeneration);
        }
        totalSteps = 0;
    }

    public SimulationSnapshot createSnapshot() {
        return SimulationPersistence.createSnapshot(bots, worldMap, currentGeneration, totalSteps);
    }

    public void loadSnapshot(SimulationSnapshot snapshot) {
        this.currentGeneration = snapshot.getCurrentGeneration();
        this.totalSteps = snapshot.getTotalSteps();
        this.generationHistory.clear();

        worldMap.clearResources();
        for (int x = 0; x < worldMap.getWidth(); x++) {
            for (int y = 0; y < worldMap.getHeight(); y++) {
                worldMap.setCell(new Coordinates(x, y), CellType.EMPTY);
            }
        }
        for (SimulationSnapshot.CellData cell : snapshot.getModifiedCells()) {
            worldMap.setCell(new Coordinates(cell.getX(), cell.getY()), cell.getType());
        }
        this.bots = SimulationPersistence.deserializeBots(snapshot.getBots());
    }

    public List<Bio> getBots() { return bots; }
    public int getCurrentGeneration() { return currentGeneration; }
    public int getTotalSteps() { return totalSteps; }
    public List<Integer> getGenerationHistory() { return generationHistory; }
    public List<Bio> getLastSurvivors() { return lastSurvivors; }
}
