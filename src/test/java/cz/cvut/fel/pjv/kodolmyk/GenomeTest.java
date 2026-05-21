package cz.cvut.fel.pjv.kodolmyk;

import cz.cvut.fel.pjv.kodolmyk.entity.Genome;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GenomeTest {

    @Test
    public void testGenomeInitializationLength() {
        Genome genome = new Genome();
        for (int i = 0; i < Genome.MIND_SIZE; i++) {
            int command = genome.getCommand(i);
            assertTrue(command >= 0 && command < 64, "Command value must be between 0 and 63");
        }
    }

    @Test
    public void testGenomeConstructorCreatesRandomInstructions() {
        Genome genome1 = new Genome();
        Genome genome2 = new Genome();
        int identicalCount = 0;
        for (int i = 0; i < Genome.MIND_SIZE; i++) {
            if (genome1.getCommand(i) == genome2.getCommand(i)) identicalCount++;
        }
        assertTrue(identicalCount < Genome.MIND_SIZE, "Two random genomes should have different instructions");
    }

    @Test
    public void testGetCommandModuloProtection() {
        Genome genome = new Genome();
        assertEquals(genome.getCommand(0), genome.getCommand(64), "Address 64 should cycle back to address 0");
        assertEquals(genome.getCommand(63), genome.getCommand(-1), "Address -1 should cycle back to address 63");
    }

    @Test
    public void testGetCommandWithLargeAddresses() {
        Genome genome = new Genome();
        assertEquals(genome.getCommand(0), genome.getCommand(640000), "Extreme multiple numbers must cycle back safely");
    }

    @Test
    public void testGenomeCloningIsIdentical() {
        Genome parent = new Genome();
        Genome clone = new Genome(parent);
        for (int i = 0; i < Genome.MIND_SIZE; i++) {
            assertEquals(parent.getCommand(i), clone.getCommand(i), "Cloned gene must be identical to parent");
        }
    }

    @Test
    public void testMutateChangesInstructions() {
        Genome genome = new Genome();
        int[] originalGenes = new int[Genome.MIND_SIZE];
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
