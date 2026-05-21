package cz.cvut.fel.pjv.kodolmyk;

import cz.cvut.fel.pjv.kodolmyk.entity.Bio;
import cz.cvut.fel.pjv.kodolmyk.world.Coordinates;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BioTest {

    @Test
    public void testFirstGenerationSurvivalCountZero() {
        Bio bot = new Bio(new Coordinates(10, 10));
        assertEquals(0, bot.getSurvivalCount(), "Initial survival count must be 0");
    }

    @Test
    public void testCloneInheritsSurvivalCount() {
        Coordinates pos = new Coordinates(10, 10);
        Bio firstGen = new Bio(pos);
        Bio clone = new Bio(pos, firstGen, false);
        assertEquals(0, clone.getSurvivalCount(), "Clone must inherit parent's base survival count");
        assertFalse(clone.isMutated(), "Clone must not be marked as mutated");
    }

    @Test
    public void testMutantResetsSurvivalCount() {
        Coordinates pos = new Coordinates(10, 10);
        Bio parent = new Bio(pos);
        Bio mutant = new Bio(pos, parent, true);
        assertEquals(0, mutant.getSurvivalCount(), "Mutant must reset survival count to 0");
        assertTrue(mutant.isMutated(), "Mutant must be marked as mutated");
    }

    @Test
    public void testInstructionPointerBoundary() {
        Bio bot = new Bio(new Coordinates(10, 10));
        bot.setInstructionPointer(63);
        assertEquals(63, bot.getInstructionPointer());
        bot.setInstructionPointer(0);
        assertEquals(0, bot.getInstructionPointer());
    }

    @Test
    public void testHealthCapsAtMax() {
        Bio bot = new Bio(new Coordinates(10, 10));
        bot.setHealth(120);
        assertEquals(Bio.HEALTH_MAX, bot.getHealth(), "Health must be capped at HEALTH_MAX");
    }
}
