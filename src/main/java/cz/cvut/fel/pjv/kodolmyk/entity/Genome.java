package cz.cvut.fel.pjv.kodolmyk.entity;

import java.util.Random;

/**
 * Stores the genetic code of a bot as a fixed-size array of 64 integer instructions.
 */
public class Genome {
    public static final int MIND_SIZE = 64;
    private static final int MAX_MUTATIONS = 3;
    private final int[] instructions = new int[MIND_SIZE];
    private final Random random = new Random();

    /**
     * Creates a genome filled with random instructions, used for first-generation bots.
     */
    public Genome() {
        for (int i = 0; i < MIND_SIZE; i++) {
            instructions[i] = random.nextInt(MIND_SIZE);
        }
    }

    /**
     * Creates a genome as an exact copy of the given parent genome, used when cloning a bot.
     *
     * @param parentGenome the genome to copy
     */
    public Genome(final Genome parentGenome) {
        System.arraycopy(parentGenome.instructions, 0, this.instructions, 0, MIND_SIZE);
    }

    /**
     * Returns the instruction at the given address, wrapping out-of-bounds indices cyclically.
     *
     * @param address the instruction index; any integer value is accepted
     * @return the instruction value at the resolved address
     */
    public int getCommand(final int address) {
        // floorMod handles negative addresses correctly, unlike Java's % operator
        return instructions[Math.floorMod(address, MIND_SIZE)];
    }

    /**
     * Overwrites the instruction at the given address. Used when restoring a bot from a snapshot.
     *
     * @param address the instruction index; any integer value is accepted
     * @param value the new instruction value to store
     */
    public void setCommand(final int address, final int value) {
        instructions[Math.floorMod(address, MIND_SIZE)] = value;
    }

    /**
     * Randomly alters between 1 and 3 genes to introduce genetic variation in mutant offspring.
     */
    public void mutate() {
        // Limit the number of mutations so offspring remain related to their parent
        final int mutations = 1 + random.nextInt(MAX_MUTATIONS);
        for (int i = 0; i < mutations; i++) {
            instructions[random.nextInt(MIND_SIZE)] = random.nextInt(MIND_SIZE);
        }
    }
}
