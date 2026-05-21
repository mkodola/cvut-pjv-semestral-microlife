package cz.cvut.fel.pjv.kodolmyk;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

//coordinates ticks and lifecycle phases
public class SimulationEngine {
    private final WorldMap worldMap;
    private final ActionHandler actionHandler;
    private final EvolutionManager evolutionManager;
    private List<Bio> bots;
    private int currentGeneration;
    private int totalSteps;
    private final Random random = new Random();

    public SimulationEngine(WorldMap worldMap) {
        this.worldMap = worldMap;
        this.actionHandler = new ActionHandler(worldMap);
        this.evolutionManager = new EvolutionManager(worldMap);
        this.bots = new ArrayList<>();
        this.currentGeneration = 1;
        this.totalSteps = 0;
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
            List<Bio> nextGen = evolutionManager.breedNextGeneration(bots);

            worldMap.clearResources();
            for (int i = 0; i < 60; i++) worldMap.spawnFood();
            for (int i = 0; i < 60; i++) worldMap.spawnPoison();

            if (nextGen.isEmpty()) {
                initializeFirstGeneration();
                currentGeneration = 1;
            } else {
                bots = nextGen;
                currentGeneration++;
            }
            return;
        }

        totalSteps++;

        for (Bio bot : bots) {
            if (bot.getHealth() > 0) {
                actionHandler.executeBotBehavior(bot);
            }
        }
    }

    public List<Bio> getBots() { return bots; }
    public int getCurrentGeneration() { return currentGeneration; }
    public int getTotalSteps() { return totalSteps; }
}