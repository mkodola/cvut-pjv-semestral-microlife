package cz.cvut.fel.pjv.kodolmyk.entity;

import cz.cvut.fel.pjv.kodolmyk.world.Coordinates;
import javafx.scene.paint.Color;
import java.util.Random;

/**
 * Represents a single bot entity in the simulation.
 */
public class Bio {
    public static final int HEALTH_MAX = 90;
    public static final int HEALTH_START = 35;

    private Coordinates position;
    private int health;
    private Direction direction;
    private int instructionPointer;
    private final int survivalCount;
    private final Genome genome;
    private boolean mutated = false;
    private final Random random = new Random();

    /**
     * Creates a first-generation bot at the given position with a random genome and random facing direction.
     *
     * @param startPosition the grid cell where this bot is placed
     */
    public Bio(final Coordinates startPosition) {
        this.position = startPosition;
        this.health = HEALTH_START;
        this.instructionPointer = 0;
        this.survivalCount = 0;
        this.genome = new Genome();
        this.direction = Direction.values()[random.nextInt(8)];
    }

    /**
     * Creates a clone or mutant derived from a parent bot.
     * Clones inherit the parent's survival count; mutants have their genome mutated and their count reset to zero.
     *
     * @param startPosition the grid cell where this bot is placed
     * @param parent the bot whose genome is copied
     * @param isMutant if true, the genome is mutated and the survival count is reset to zero
     */
    public Bio(final Coordinates startPosition, final Bio parent, final boolean isMutant) {
        this.position = startPosition;
        this.health = HEALTH_START;
        this.instructionPointer = 0;
        this.genome = new Genome(parent.getGenome());
        this.direction = Direction.values()[random.nextInt(8)];
        this.mutated = isMutant;
        if (isMutant) {
            this.genome.mutate();
            this.survivalCount = 0;
        } else {
            this.survivalCount = parent.getSurvivalCount();
        }
    }

    /**
     * Returns the render color for this bot.
     * Mutants are rendered in pink; normal bots are rendered in purple.
     *
     * @return the JavaFX Color used when drawing this bot on the canvas
     */
    public Color getColor() {
        return mutated ? Color.web("#d1328f") : Color.web("#6b22ab");
    }

    public Coordinates getPosition() { return position; }
    public void setPosition(final Coordinates position) { this.position = position; }

    public int getHealth() { return health; }

    /**
     * Sets the bot's health, automatically capping the value at HEALTH_MAX.
     *
     * @param health the desired health value
     */
    public void setHealth(final int health) { this.health = Math.min(health, HEALTH_MAX); }

    public Direction getDirection() { return direction; }
    public void setDirection(final Direction direction) { this.direction = direction; }

    public int getInstructionPointer() { return instructionPointer; }
    public void setInstructionPointer(final int ip) { this.instructionPointer = ip; }

    public int getSurvivalCount() { return survivalCount; }
    public Genome getGenome() { return genome; }

    public boolean isMutated() { return mutated; }
    public void setMutated(final boolean mutated) { this.mutated = mutated; }
}
