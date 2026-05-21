package cz.cvut.fel.pjv.kodolmyk.world;

import java.util.Random;

/**
 * Manages the simulation grid, tracking the cell type at every position.
 * The outer border is permanently walled; two internal wall segments divide the space
 * to create chokepoints that encourage diverse bot movement paths.
 */
public class WorldMap {
    private static final int MAX_SPAWN_ATTEMPTS = 100;

    private final int width;
    private final int height;
    private final CellType[][] grid;
    private final Random random = new Random();

    /**
     * Creates a new world map of the specified dimensions and applies the default wall layout.
     *
     * @param width the number of columns
     * @param height the number of rows
     */
    public WorldMap(final int width, final int height) {
        this.width = width;
        this.height = height;
        this.grid = new CellType[width][height];
        initializeMap();
    }

    private void initializeMap() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (x == 0 || x == width - 1 || y == 0 || y == height - 1) {
                    grid[x][y] = CellType.WALL;
                // Two internal wall segments to introduce path variety
                } else if (x == 16 && y <= 12) {
                    grid[x][y] = CellType.WALL;
                } else if (x == 32 && y >= 12 && y <= 24) {
                    grid[x][y] = CellType.WALL;
                } else {
                    grid[x][y] = CellType.EMPTY;
                }
            }
        }
    }

    /**
     * Removes all food and poison from the grid, leaving walls and empty cells unchanged.
     */
    public void clearResources() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (grid[x][y] == CellType.FOOD || grid[x][y] == CellType.POISON) {
                    grid[x][y] = CellType.EMPTY;
                }
            }
        }
    }

    /**
     * Returns the cell type at the given coordinates.
     * Any position outside the grid boundaries is treated as a wall.
     *
     * @param coords the grid position to inspect
     * @return the CellType at that position, or WALL if out of bounds
     */
    public CellType checkCell(final Coordinates coords) {
        if (coords.x() < 0 || coords.x() >= width || coords.y() < 0 || coords.y() >= height) {
            return CellType.WALL;
        }
        return grid[coords.x()][coords.y()];
    }

    /**
     * Sets the cell at the given coordinates to the specified type.
     * Silently does nothing if the coordinates are out of bounds.
     *
     * @param coords the grid position to update
     * @param type the new cell type to assign
     */
    public void setCell(final Coordinates coords, final CellType type) {
        if (coords.x() >= 0 && coords.x() < width && coords.y() >= 0 && coords.y() < height) {
            grid[coords.x()][coords.y()] = type;
        }
    }

    /** Spawns one food unit on a randomly chosen empty cell. */
    public void spawnFood() { spawnResource(CellType.FOOD); }

    /** Spawns one poison unit on a randomly chosen empty cell. */
    public void spawnPoison() { spawnResource(CellType.POISON); }

    private void spawnResource(final CellType type) {
        int attempts = 0;
        // Cap retries to avoid an infinite loop when the grid is nearly full
        while (attempts < MAX_SPAWN_ATTEMPTS) {
            final int x = random.nextInt(width);
            final int y = random.nextInt(height);
            if (grid[x][y] == CellType.EMPTY) {
                grid[x][y] = type;
                break;
            }
            attempts++;
        }
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }
}
