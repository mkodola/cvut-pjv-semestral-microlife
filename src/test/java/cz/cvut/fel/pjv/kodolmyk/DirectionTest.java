package cz.cvut.fel.pjv.kodolmyk;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DirectionTest {

    @Test
    public void testAllDirectionsCoverage() {
        //ensure the simulation engine covers exactly 8 standard compass vectors
        assertEquals(8, Direction.values().length, "Direction enum must contain exactly 8 vectors");
    }

    @Test
    public void testDirectionsAreNotNull() {
        //verify that every single enum element is properly initialized
        for (Direction dir : Direction.values()) {
            assertNotNull(dir, "Direction vector elements must not be null");
        }
    }

    @Test
    public void testDirectionOrdinalBounds() {
        //verify that all direction ordinals fall within the expected index range (0..7)
        for (Direction dir : Direction.values()) {
            int ordinal = dir.ordinal();
            assertTrue(ordinal >= 0 && ordinal < 8, "Direction ordinal must be between 0 and 7");
        }
    }
}