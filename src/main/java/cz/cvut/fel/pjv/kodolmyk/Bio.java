package cz.cvut.fel.pjv.kodolmyk;

import javafx.scene.paint.Color;
import java.util.Random;

//represents entity (bot) in the simulation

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

    //constructor for the first generation of bots
    public Bio(Coordinates startPosition) {
        this.position = startPosition;
        this.health = HEALTH_START;
        this.instructionPointer = 0;
        this.survivalCount = 0;
        this.genome = new Genome();
        this.direction = Direction.values()[random.nextInt(8)];
    }

    //constructor for creating next generations (clones or mutants)
    public Bio(Coordinates startPosition, Bio parent, boolean isMutant) {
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

    //returns blue for normal bots and light blue for mutated
    public Color getColor() {
        return mutated ? Color.web("#d1328f") : Color.web("#6b22ab");
    }

    //getters and setters
    public Coordinates getPosition() { return position; }
    public void setPosition(Coordinates position) { this.position = position; }

    public int getHealth() { return health; }
    public void setHealth(int health) { this.health = Math.min(health, HEALTH_MAX); }

    public Direction getDirection() { return direction; }
    public void setDirection(Direction direction) { this.direction = direction; }

    public int getInstructionPointer() { return instructionPointer; }
    public void setInstructionPointer(int ip) { this.instructionPointer = ip; }

    public int getSurvivalCount() { return survivalCount; }
    public Genome getGenome() { return genome; }

    public boolean isMutated() { return mutated; }
    public void setMutated(boolean mutated) { this.mutated = mutated; }
}