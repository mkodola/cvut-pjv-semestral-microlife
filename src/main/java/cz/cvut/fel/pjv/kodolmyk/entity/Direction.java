package cz.cvut.fel.pjv.kodolmyk.entity;

/**
 * Represents the 8 compass directions a bot can face or move toward.
 * Each constant stores integer deltas (dx, dy) used to compute target cell coordinates,
 * and a numeric value used for rotation arithmetic.
 */
public enum Direction {
    NORTH_WEST(0, -1, -1),
    NORTH(1, 0, -1),
    NORTH_EAST(2, 1, -1),
    EAST(3, 1, 0),
    SOUTH_EAST(4, 1, 1),
    SOUTH(5, 0, 1),
    SOUTH_WEST(6, -1, 1),
    WEST(7, -1, 0);

    private final int value;
    private final int dx;
    private final int dy;

    Direction(final int value, final int dx, final int dy) {
        this.value = value;
        this.dx = dx;
        this.dy = dy;
    }

    public int getValue() { return value; }
    public int getDx() { return dx; }
    public int getDy() { return dy; }

    /**
     * Resolves the absolute direction after rotating from a current facing by a relative genome offset.
     *
     * @param currentRotation the ordinal index of the bot's current facing direction
     * @param commandValue the relative rotation offset extracted from a genome instruction
     * @return the Direction that results from applying the rotation
     */
    public static Direction getTargetDirection(final int currentRotation, final int commandValue) {
        // floorMod wraps correctly across the 8-direction circle for negative values too
        final int absoluteValue = Math.floorMod(commandValue + currentRotation, 8);
        for (final Direction dir : values()) {
            if (dir.value == absoluteValue) return dir;
        }
        return NORTH;
    }
}
