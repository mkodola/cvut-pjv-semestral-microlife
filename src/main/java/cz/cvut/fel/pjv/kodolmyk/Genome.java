package cz.cvut.fel.pjv.kodolmyk;

import java.util.Random;

//genetic code of an entity - an array of 64 instructions of behavior

public class Genome {
    public static final int MIND_SIZE = 64;
    private final int[] instructions = new int[MIND_SIZE];
    private final Random random = new Random();

    //starting random genome for the 1st generation
    public Genome() {
        for (int i = 0; i < MIND_SIZE; i++) {
            instructions[i] = random.nextInt(64); //instruction 0-63
        }
    }

    //clones an existing parent genome
    public Genome(Genome parentGenome) {
        System.arraycopy(parentGenome.instructions, 0, this.instructions, 0, MIND_SIZE);
    }

    //returns the instruction at address
    public int getCommand(int address) {
        int safeAddress = Math.floorMod(address, MIND_SIZE);
        return instructions[safeAddress];
    }

    //mutates the genome by replacing random genes with new random instructions
    public void mutate() {
        int mutations = 1 + random.nextInt(3); // 1-3 mutations
        for (int i = 0; i < mutations; i++) {
            int randomAddress = random.nextInt(MIND_SIZE);
            int newGeneValue = random.nextInt(64);
            instructions[randomAddress] = newGeneValue;
        }
    }

    //sets the instruction value at a specific address
    public void setCommand(int address, int value) {
        int safeAddress = Math.floorMod(address, MIND_SIZE);
        this.instructions[safeAddress] = value;
    }
}
