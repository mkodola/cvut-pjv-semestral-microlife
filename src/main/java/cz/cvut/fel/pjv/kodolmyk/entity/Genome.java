package cz.cvut.fel.pjv.kodolmyk.entity;

import java.util.Random;

public class Genome {
    public static final int MIND_SIZE = 64;
    private final int[] instructions = new int[MIND_SIZE];
    private final Random random = new Random();

    public Genome() {
        for (int i = 0; i < MIND_SIZE; i++) {
            instructions[i] = random.nextInt(64);
        }
    }

    public Genome(Genome parentGenome) {
        System.arraycopy(parentGenome.instructions, 0, this.instructions, 0, MIND_SIZE);
    }

    public int getCommand(int address) {
        return instructions[Math.floorMod(address, MIND_SIZE)];
    }

    public void setCommand(int address, int value) {
        instructions[Math.floorMod(address, MIND_SIZE)] = value;
    }

    public void mutate() {
        int mutations = 1 + random.nextInt(3);
        for (int i = 0; i < mutations; i++) {
            instructions[random.nextInt(MIND_SIZE)] = random.nextInt(64);
        }
    }
}
