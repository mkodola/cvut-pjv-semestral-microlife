package cz.cvut.fel.pjv.kodolmyk;

import cz.cvut.fel.pjv.kodolmyk.entity.Direction;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for verifying the completeness and validity of the direction enum.
 */
public class DirectionTest {

    /**
     * Verifies that the Direction enum contains exactly 8 values, covering all compass directions
     * used by the movement and rotation instruction logic.
     */
    @Test
    public void testAllDirectionsCoverage() {
        assertEquals(8, Direction.values().length, "Direction enum must contain exactly 8 vectors");
    }

    /**
     * Verifies that every Direction constant is non-null to ensure the enum is fully initialized.
     */
    @Test
    public void testDirectionsAreNotNull() {
        for (final Direction dir : Direction.values()) {
            assertNotNull(dir, "Direction vector elements must not be null");
        }
    }

    /**
     * Verifies that all direction ordinals fall within the range [0, 7],
     * which is required for correct modulo arithmetic in rotation and movement calculations.
     */
    @Test
    public void testDirectionOrdinalBounds() {
        for (final Direction dir : Direction.values()) {
            final int ordinal = dir.ordinal();
            assertTrue(ordinal >= 0 && ordinal < 8, "Direction ordinal must be between 0 and 7");
        }
    }
}
