package cz.cvut.fel.pjv.kodolmyk;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GenomeTest {

    @Test
    public void testGenomeInitializationLength() {
        Genome genome = new Genome();

        // Verify all 64 memory cells are accessible and return valid commands
        for (int i = 0; i < Genome.MIND_SIZE; i++) {
            int command = genome.getCommand(i);
            // Verify command values are within simulation bounds (0..63)
            assertTrue(command >= 0 && command < 64, "Command value must be between 0 and 63");
        }
    }

    @Test
    public void testGenomeConstructorCreatesRandomInstructions() {
        Genome genome1 = new Genome();
        Genome genome2 = new Genome();

        int identicalCount = 0;
        for (int i = 0; i < Genome.MIND_SIZE; i++) {
            if (genome1.getCommand(i) == genome2.getCommand(i)) {
                identicalCount++;
            }
        }

        // Two independently generated random genomes should not be completely identical
        assertTrue(identicalCount < Genome.MIND_SIZE, "Two random genomes should have different instructions");
    }

    @Test
    public void testGetCommandModuloProtection() {
        Genome genome = new Genome();

        // Verify out-of-bounds protection via cyclic Math.floorMod reading
        int commandAtZero = genome.getCommand(0);
        int commandAt64 = genome.getCommand(64); // 64 % 64 = 0
        int commandAtMinus1 = genome.getCommand(-1); // -1 % 64 = 63
        int commandAt63 = genome.getCommand(63);

        assertEquals(commandAtZero, commandAt64, "Address 64 should cycle back to address 0");
        assertEquals(commandAt63, commandAtMinus1, "Address -1 should cycle back to address 63");
    }

    @Test
    public void testGetCommandWithLargeAddresses() {
        Genome genome = new Genome();

        // Verify that extreme values are handled safely by modulo wrap-around
        int commandAtZero = genome.getCommand(0);
        int commandAtLargeValue = genome.getCommand(640000); // 640000 % 64 = 0

        assertEquals(commandAtZero, commandAtLargeValue, "Extreme multiple numbers must cycle back safely");
    }

    @Test
    public void testGenomeCloningIsIdentical() {
        Genome parent = new Genome();
        // Create an exact copy of the parent genome
        Genome clone = new Genome(parent);

        // Verify all cloned genes perfectly match the parent
        for (int i = 0; i < Genome.MIND_SIZE; i++) {
            assertEquals(parent.getCommand(i), clone.getCommand(i), "Cloned gene must be identical to parent");
        }
    }

    @Test
    public void testMutateChangesInstructions() {
        Genome genome = new Genome();

        // Save original genome snapshot before mutation
        int[] originalGenes = new int[Genome.MIND_SIZE];
        for (int i = 0; i < Genome.MIND_SIZE; i++) {
            originalGenes[i] = genome.getCommand(i);
        }

        // Trigger mutation (should modify 1 to 3 genes)
        genome.mutate();

        int mutationDifferenceCount = 0;
        for (int i = 0; i < Genome.MIND_SIZE; i++) {
            if (genome.getCommand(i) != originalGenes[i]) {
                mutationDifferenceCount++;
            }
        }

        // Verify mutation occurred within expected boundaries (1-3 genes altered)
        assertTrue(mutationDifferenceCount > 0, "Mutation must change at least one gene");
        assertTrue(mutationDifferenceCount <= 3, "Mutation should not alter more than 3 genes at once");
    }
}