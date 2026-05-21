package cz.cvut.fel.pjv.kodolmyk;

import cz.cvut.fel.pjv.kodolmyk.entity.Bio;
import cz.cvut.fel.pjv.kodolmyk.world.Coordinates;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for verifying survival count inheritance, mutation flags,
 * instruction pointer boundaries, and health capping behavior.
 */
public class BioTest {

    /**
     * Verifies that a first-generation bot starts with a survival count of zero,
     * since it has not yet survived any generation.
     */
    @Test
    public void testFirstGenerationSurvivalCountZero() {
        final Bio bot = new Bio(new Coordinates(10, 10));
        assertEquals(0, bot.getSurvivalCount(), "Initial survival count must be 0");
    }

    /**
     * Verifies that a cloned bot inherits its parent's survival count and is not marked as mutated.
     */
    @Test
    public void testCloneInheritsSurvivalCount() {
        final Coordinates pos = new Coordinates(10, 10);
        final Bio firstGen = new Bio(pos);
        final Bio clone = new Bio(pos, firstGen, false);
        assertEquals(0, clone.getSurvivalCount(), "Clone must inherit parent's base survival count");
        assertFalse(clone.isMutated(), "Clone must not be marked as mutated");
    }

    /**
     * Verifies that a mutant bot resets its survival count to zero regardless of the parent's count,
     * and is correctly flagged as mutated.
     */
    @Test
    public void testMutantResetsSurvivalCount() {
        final Coordinates pos = new Coordinates(10, 10);
        final Bio parent = new Bio(pos);
        final Bio mutant = new Bio(pos, parent, true);
        assertEquals(0, mutant.getSurvivalCount(), "Mutant must reset survival count to 0");
        assertTrue(mutant.isMutated(), "Mutant must be marked as mutated");
    }

    /**
     * Verifies that the instruction pointer can be set to extreme valid values (0 and 63)
     * and is read back correctly without any side effects.
     */
    @Test
    public void testInstructionPointerBoundary() {
        final Bio bot = new Bio(new Coordinates(10, 10));
        bot.setInstructionPointer(63);
        assertEquals(63, bot.getInstructionPointer());
        bot.setInstructionPointer(0);
        assertEquals(0, bot.getInstructionPointer());
    }

    /**
     * Verifies that setting health is silently capped at the maximum,
     * preventing bots from exceeding the defined health ceiling.
     */
    @Test
    public void testHealthCapsAtMax() {
        final Bio bot = new Bio(new Coordinates(10, 10));
        bot.setHealth(120);
        assertEquals(Bio.HEALTH_MAX, bot.getHealth(), "Health must be capped at HEALTH_MAX");
    }
}
