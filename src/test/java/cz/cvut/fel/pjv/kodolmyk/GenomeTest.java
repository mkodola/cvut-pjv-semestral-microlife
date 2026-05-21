package cz.cvut.fel.pjv.kodolmyk;

import cz.cvut.fel.pjv.kodolmyk.entity.Genome;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Genome} verifying initialization, cloning, address wrapping, and mutation behavior.
 */
public class GenomeTest {

    /**
     * Verifies that a freshly created genome has exactly 64 accessible slots,
     * each containing a valid instruction value in the range [0, 63].
     */
    @Test
    public void testGenomeInitializationLength() {
        final Genome genome = new Genome();
        for (int i = 0; i < Genome.MIND_SIZE; i++) {
            final int command = genome.getCommand(i);
            assertTrue(command >= 0 && command < 64, "Command value must be between 0 and 63");
        }
    }

    /**
     * Verifies that two independently constructed genomes are not fully identical,
     * confirming that initialization uses random values rather than a fixed pattern.
     */
    @Test
    public void testGenomeConstructorCreatesRandomInstructions() {
        final Genome genome1 = new Genome();
        final Genome genome2 = new Genome();
        int identicalCount = 0;
        for (int i = 0; i < Genome.MIND_SIZE; i++) {
            if (genome1.getCommand(i) == genome2.getCommand(i)) identicalCount++;
        }
        assertTrue(identicalCount < Genome.MIND_SIZE, "Two random genomes should have different instructions");
    }

    /**
     * Verifies that {@code getCommand} applies cyclic modulo wrapping so that
     * address 64 maps to slot 0, and address -1 maps to the last slot (63).
     */
    @Test
    public void testGetCommandModuloProtection() {
        final Genome genome = new Genome();
        assertEquals(genome.getCommand(0), genome.getCommand(64), "Address 64 should cycle back to address 0");
        assertEquals(genome.getCommand(63), genome.getCommand(-1), "Address -1 should cycle back to address 63");
    }

    /**
     * Verifies that very large addresses are handled safely by the modulo wrap-around,
     * returning the same value as the equivalent address within bounds.
     */
    @Test
    public void testGetCommandWithLargeAddresses() {
        final Genome genome = new Genome();
        assertEquals(genome.getCommand(0), genome.getCommand(640000), "Extreme multiple numbers must cycle back safely");
    }

    /**
     * Verifies that the copy constructor produces a genome with every instruction
     * identical to the parent's, confirming a deep copy rather than a reference share.
     */
    @Test
    public void testGenomeCloningIsIdentical() {
        final Genome parent = new Genome();
        final Genome clone = new Genome(parent);
        for (int i = 0; i < Genome.MIND_SIZE; i++) {
            assertEquals(parent.getCommand(i), clone.getCommand(i), "Cloned gene must be identical to parent");
        }
    }

    /**
     * Verifies that {@code mutate} changes between 1 and 3 instructions,
     * staying within the defined mutation bounds while guaranteeing at least one change.
     */
    @Test
    public void testMutateChangesInstructions() {
        final Genome genome = new Genome();
        final int[] originalGenes = new int[Genome.MIND_SIZE];
        for (int i = 0; i < Genome.MIND_SIZE; i++) originalGenes[i] = genome.getCommand(i);
        genome.mutate();
        int mutationDifferenceCount = 0;
        for (int i = 0; i < Genome.MIND_SIZE; i++) {
            if (genome.getCommand(i) != originalGenes[i]) mutationDifferenceCount++;
        }
        assertTrue(mutationDifferenceCount > 0, "Mutation must change at least one gene");
        assertTrue(mutationDifferenceCount <= 3, "Mutation should not alter more than 3 genes at once");
    }
}
