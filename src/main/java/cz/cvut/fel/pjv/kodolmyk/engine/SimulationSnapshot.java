package cz.cvut.fel.pjv.kodolmyk.engine;

import cz.cvut.fel.pjv.kodolmyk.entity.Bio;
import cz.cvut.fel.pjv.kodolmyk.entity.Direction;
import cz.cvut.fel.pjv.kodolmyk.entity.Genome;
import cz.cvut.fel.pjv.kodolmyk.world.CellType;

import java.util.List;

/**
 * Data transfer object that captures a complete, serializable snapshot of the simulation state.
 * Designed for Jackson JSON serialization; all fields have matching getters and setters.
 */
public class SimulationSnapshot {
    private int currentGeneration;
    private int totalSteps;
    private int mapWidth;
    private int mapHeight;
    private List<BotData> bots;
    private List<CellData> modifiedCells;
    private List<Integer> generationHistory;
    private int allTimeRecord;

    /** Required by Jackson for JSON deserialization. */
    public SimulationSnapshot() {}

    /**
     * Creates a fully populated snapshot.
     *
     * @param currentGeneration the active generation number at the time of saving
     * @param totalSteps the step count within the current generation
     * @param mapWidth grid width in cells
     * @param mapHeight grid height in cells
     * @param bots flat representations of every bot in the simulation
     * @param modifiedCells all non-empty cells that deviate from the default empty grid
     * @param generationHistory the last up-to-10 completed generation step counts
     * @param allTimeRecord the best completed-generation step count across all generations
     */
    public SimulationSnapshot(final int currentGeneration, final int totalSteps, final int mapWidth, final int mapHeight,
                               final List<BotData> bots, final List<CellData> modifiedCells,
                               final List<Integer> generationHistory, final int allTimeRecord) {
        this.currentGeneration = currentGeneration;
        this.totalSteps = totalSteps;
        this.mapWidth = mapWidth;
        this.mapHeight = mapHeight;
        this.bots = bots;
        this.modifiedCells = modifiedCells;
        this.generationHistory = generationHistory;
        this.allTimeRecord = allTimeRecord;
    }

    public int getCurrentGeneration() { return currentGeneration; }
    public int getTotalSteps() { return totalSteps; }
    public List<BotData> getBots() { return bots; }
    public void setBots(final List<BotData> bots) { this.bots = bots; }
    public List<CellData> getModifiedCells() { return modifiedCells; }
    public List<Integer> getGenerationHistory() { return generationHistory; }
    public void setGenerationHistory(final List<Integer> generationHistory) { this.generationHistory = generationHistory; }
    public int getAllTimeRecord() { return allTimeRecord; }
    public void setAllTimeRecord(final int allTimeRecord) { this.allTimeRecord = allTimeRecord; }

    /**
     * Flat, serializable representation of a single bot's complete runtime state.
     * The genome is stored as a plain int array since Genome itself is not JSON-serializable.
     */
    public static class BotData {
        private int x, y, health, instructionPointer, survivalCount;
        private Direction direction;
        private boolean mutated;
        private int[] instructions;

        /** Required by Jackson for JSON deserialization. */
        public BotData() {}

        /**
         * Extracts and stores all relevant state from a live bot.
         *
         * @param bot the bot to serialize into this record
         */
        public BotData(final Bio bot) {
            this.x = bot.getPosition().x();
            this.y = bot.getPosition().y();
            this.health = bot.getHealth();
            this.direction = bot.getDirection();
            this.instructionPointer = bot.getInstructionPointer();
            this.survivalCount = bot.getSurvivalCount();
            this.mutated = bot.isMutated();
            // Copy each instruction individually; getCommand applies modulo so this is always safe
            this.instructions = new int[Genome.MIND_SIZE];
            for (int i = 0; i < Genome.MIND_SIZE; i++) {
                this.instructions[i] = bot.getGenome().getCommand(i);
            }
        }

        public int getX() { return x; }
        public void setX(final int x) { this.x = x; }
        public int getY() { return y; }
        public void setY(final int y) { this.y = y; }
        public int getHealth() { return health; }
        public void setHealth(final int health) { this.health = health; }
        public Direction getDirection() { return direction; }
        public void setDirection(final Direction direction) { this.direction = direction; }
        public int getInstructionPointer() { return instructionPointer; }
        public void setInstructionPointer(final int ip) { this.instructionPointer = ip; }
        public int getSurvivalCount() { return survivalCount; }
        public void setSurvivalCount(final int count) { this.survivalCount = count; }
        public boolean isMutated() { return mutated; }
        public void setMutated(final boolean mutated) { this.mutated = mutated; }
        public int[] getInstructions() { return instructions; }
        public void setInstructions(final int[] inst) { this.instructions = inst; }
    }

    /**
     * Flat representation of a single non-empty grid cell.
     * Only cells that differ from the default EMPTY state are stored to keep save files compact.
     */
    public static class CellData {
        private int x, y;
        private CellType type;

        /** Required by Jackson for JSON deserialization. */
        public CellData() {}

        /**
         * Creates a cell record for the given position and type.
         *
         * @param x the column index
         * @param y the row index
         * @param type the cell type at this position
         */
        public CellData(final int x, final int y, final CellType type) {
            this.x = x;
            this.y = y;
            this.type = type;
        }

        public int getX() { return x; }
        public int getY() { return y; }
        public CellType getType() { return type; }
    }
}
