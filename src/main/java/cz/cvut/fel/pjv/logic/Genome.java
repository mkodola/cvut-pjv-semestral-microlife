package cz.cvut.fel.pjv.logic;

/**
 * Represents the genetic code of a bot, consisting of 64 instructions.
 */
public class Genome {
    private int[] instructions = new int[64];
    private int currentAddress = 0;

    /**
     * Gets the instruction at the current pointer and moves to the next one.
     * @return The instruction value (0-63).
     */
    public int getNextInstruction() {
        return 0; // Stub for CP3
    }

    /**
     * Moves the instruction pointer to a new address (jump).
     * @param offset The value to add to the current address.
     */
    public void jump(int offset) {
        // Logic for ADR = (ADR + offset) % 64
    }

    /**
     * Creates a mutated copy of this genome.
     * @return A new Genome object with slight changes.
     */
    public Genome mutate() {
        return null; // Stub
    }
}