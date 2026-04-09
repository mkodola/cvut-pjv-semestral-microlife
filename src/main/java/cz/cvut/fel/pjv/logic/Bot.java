package cz.cvut.fel.pjv.logic;

/**
 * Represents an autonomous bot with a genome and energy (health).
 */
public class Bot extends AbstractEntity {
    private int health;
    private int direction;
    private Genome genome;
    public Bot(int x, int y, Genome genome) {
        super(x, y);
        this.genome = genome;
    }

    /**
     * Executes logic based on the genome instructions.
     */
    public void step(World world) {
        // To be implemented: genome.getNextInstruction()
    }
}