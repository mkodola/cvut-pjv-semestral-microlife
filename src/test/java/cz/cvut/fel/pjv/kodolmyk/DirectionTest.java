package cz.cvut.fel.pjv.kodolmyk;

import cz.cvut.fel.pjv.kodolmyk.entity.Direction;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DirectionTest {

    @Test
    public void testAllDirectionsCoverage() {
        assertEquals(8, Direction.values().length, "Direction enum must contain exactly 8 vectors");
    }

    @Test
    public void testDirectionsAreNotNull() {
        for (Direction dir : Direction.values()) {
            assertNotNull(dir, "Direction vector elements must not be null");
        }
    }

    @Test
    public void testDirectionOrdinalBounds() {
        for (Direction dir : Direction.values()) {
            int ordinal = dir.ordinal();
            assertTrue(ordinal >= 0 && ordinal < 8, "Direction ordinal must be between 0 and 7");
        }
    }
}
