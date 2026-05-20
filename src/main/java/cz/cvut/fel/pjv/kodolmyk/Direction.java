package cz.cvut.fel.pjv.kodolmyk;

// possible directions of movement and sight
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

    Direction(int value, int dx, int dy) {
        this.value = value;
        this.dx = dx;
        this.dy = dy;
    }

    public int getValue() {
        return value;
    }

    public int getDx() {
        return dx;
    }

    public int getDy() {
        return dy;
    }

    //rotation direction
    public static Direction getTargetDirection(int currentRotation, int commandValue) {
        int absoluteValue = Math.floorMod(commandValue + currentRotation, 8);
        for (Direction dir : values()) {
            if (dir.value == absoluteValue) {
                return dir;
            }
        }
        return NORTH;
    }
}