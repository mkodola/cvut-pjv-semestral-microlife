package cz.cvut.fel.pjv.kodolmyk;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BioTest {

    @Test
    public void testFirstGenerationSurvivalCountZero() {
        Coordinates pos = new Coordinates(10, 10);
        Bio bot = new Bio(pos);

        //first generation bots must start with a survival counter of 0
        assertEquals(0, bot.getSurvivalCount(), "Initial survival count must be 0");
    }

    @Test
    public void testCloneInheritsSurvivalCount() {
        Coordinates pos = new Coordinates(10, 10);

        //create first generation (count = 0)
        Bio firstGen = new Bio(pos);

        //simulate evolution step by manually passing it into the constructor as a parent
        //in EvolutionManager, you pass the parent. A clone inherits that value.
        Bio clone = new Bio(pos, firstGen, false);

        //since firstGen had 0, the clone will have 0 before it wins a round itself
        assertEquals(0, clone.getSurvivalCount(), "Clone must inherit parent's base survival count");
        assertFalse(clone.isMutated(), "Clone must not be marked as mutated");
    }

    @Test
    public void testMutantResetsSurvivalCount() {
        Coordinates pos = new Coordinates(10, 10);
        Bio parent = new Bio(pos);

        //mutant must reset its continuous survival counter to 0 regardless of parent state
        Bio mutant = new Bio(pos, parent, true);
        assertEquals(0, mutant.getSurvivalCount(), "Mutant must reset survival count to 0");
        assertTrue(mutant.isMutated(), "Mutant must be marked as mutated");
    }

    @Test
    public void testInstructionPointerBoundary() {
        Coordinates pos = new Coordinates(10, 10);
        Bio bot = new Bio(pos);

        //verify instruction pointer state modifications retain expected custom values
        bot.setInstructionPointer(63);
        assertEquals(63, bot.getInstructionPointer());

        bot.setInstructionPointer(0);
        assertEquals(0, bot.getInstructionPointer());
    }

    @Test
    public void testHealthCapsAtMax() {
        Coordinates pos = new Coordinates(10, 10);
        Bio bot = new Bio(pos);
        //setting health above maximum should automatically cap it at HEALTH_MAX
        bot.setHealth(120);
        assertEquals(Bio.HEALTH_MAX, bot.getHealth(), "Health must be capped at HEALTH_MAX");
    }
}