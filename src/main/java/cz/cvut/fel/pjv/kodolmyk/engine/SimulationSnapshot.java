package cz.cvut.fel.pjv.kodolmyk.engine;

import cz.cvut.fel.pjv.kodolmyk.entity.Bio;
import cz.cvut.fel.pjv.kodolmyk.entity.Direction;
import cz.cvut.fel.pjv.kodolmyk.entity.Genome;
import cz.cvut.fel.pjv.kodolmyk.world.CellType;

import java.util.List;

public class SimulationSnapshot {
    private int currentGeneration;
    private int totalSteps;
    private int mapWidth;
    private int mapHeight;
    private List<BotData> bots;
    private List<CellData> modifiedCells;

    public SimulationSnapshot() {}

    public SimulationSnapshot(int currentGeneration, int totalSteps, int mapWidth, int mapHeight,
                               List<BotData> bots, List<CellData> modifiedCells) {
        this.currentGeneration = currentGeneration;
        this.totalSteps = totalSteps;
        this.mapWidth = mapWidth;
        this.mapHeight = mapHeight;
        this.bots = bots;
        this.modifiedCells = modifiedCells;
    }

    public int getCurrentGeneration() { return currentGeneration; }
    public void setCurrentGeneration(int v) { this.currentGeneration = v; }
    public int getTotalSteps() { return totalSteps; }
    public void setTotalSteps(int v) { this.totalSteps = v; }
    public int getMapWidth() { return mapWidth; }
    public void setMapWidth(int v) { this.mapWidth = v; }
    public int getMapHeight() { return mapHeight; }
    public void setMapHeight(int v) { this.mapHeight = v; }
    public List<BotData> getBots() { return bots; }
    public void setBots(List<BotData> bots) { this.bots = bots; }
    public List<CellData> getModifiedCells() { return modifiedCells; }
    public void setModifiedCells(List<CellData> cells) { this.modifiedCells = cells; }

    public static class BotData {
        private int x, y, health, instructionPointer, survivalCount;
        private Direction direction;
        private boolean mutated;
        private int[] instructions;

        public BotData() {}

        public BotData(Bio bot) {
            this.x = bot.getPosition().x();
            this.y = bot.getPosition().y();
            this.health = bot.getHealth();
            this.direction = bot.getDirection();
            this.instructionPointer = bot.getInstructionPointer();
            this.survivalCount = bot.getSurvivalCount();
            this.mutated = bot.isMutated();
            this.instructions = new int[Genome.MIND_SIZE];
            for (int i = 0; i < Genome.MIND_SIZE; i++) {
                this.instructions[i] = bot.getGenome().getCommand(i);
            }
        }

        public int getX() { return x; }
        public void setX(int x) { this.x = x; }
        public int getY() { return y; }
        public void setY(int y) { this.y = y; }
        public int getHealth() { return health; }
        public void setHealth(int health) { this.health = health; }
        public Direction getDirection() { return direction; }
        public void setDirection(Direction direction) { this.direction = direction; }
        public int getInstructionPointer() { return instructionPointer; }
        public void setInstructionPointer(int ip) { this.instructionPointer = ip; }
        public int getSurvivalCount() { return survivalCount; }
        public void setSurvivalCount(int count) { this.survivalCount = count; }
        public boolean isMutated() { return mutated; }
        public void setMutated(boolean mutated) { this.mutated = mutated; }
        public int[] getInstructions() { return instructions; }
        public void setInstructions(int[] inst) { this.instructions = inst; }
    }

    public static class CellData {
        private int x, y;
        private CellType type;

        public CellData() {}

        public CellData(int x, int y, CellType type) {
            this.x = x;
            this.y = y;
            this.type = type;
        }

        public int getX() { return x; }
        public void setX(int x) { this.x = x; }
        public int getY() { return y; }
        public void setY(int y) { this.y = y; }
        public CellType getType() { return type; }
        public void setType(CellType type) { this.type = type; }
    }
}
