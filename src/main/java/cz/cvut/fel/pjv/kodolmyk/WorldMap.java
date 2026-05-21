package cz.cvut.fel.pjv.kodolmyk;
import java.util.Random;

//manages the simulation grid state
public class WorldMap {
    private final int width;
    private final int height;
    private final CellType[][] grid;
    private final Random random = new Random();

    public WorldMap(int width, int height) {
        this.width = width;
        this.height = height;
        this.grid = new CellType[width][height];
        initializeMap();
    }

    private void initializeMap() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                //outer walls building
                if (x == 0 || x == width - 1 || y == 0 || y == height - 1) {
                    grid[x][y] = CellType.WALL;

                }
                //inside walls (2)
                else if (x == 16 && y <= 12) {
                    grid[x][y] = CellType.WALL;
                }

                else if (x == 32 && y >= 12 && y <= 24) {
                    grid[x][y] = CellType.WALL;
                }

                else {
                    grid[x][y] = CellType.EMPTY;
                }
            }
        }
    }

    //clears all food and poison from the map
    public void clearResources() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (grid[x][y] == CellType.FOOD || grid[x][y] == CellType.POISON) {
                    grid[x][y] = CellType.EMPTY;
                }
            }
        }
    }

    //finding what type of cell is by coordinates
    public CellType checkCell(Coordinates coords) {
        if (coords.x() < 0 || coords.x() >= width || coords.y() < 0 || coords.y() >= height) {
            return CellType.WALL;
        }
        return grid[coords.x()][coords.y()];
    }

    public void setCell(Coordinates coords, CellType type) {
        if (coords.x() >= 0 && coords.x() < width && coords.y() >= 0 && coords.y() < height) {
            grid[coords.x()][coords.y()] = type;
        }
    }

    public void spawnFood() {
        spawnResource(CellType.FOOD);
    }

    public void spawnPoison() {
        spawnResource(CellType.POISON);
    }

    private void spawnResource(CellType type) {
        int attempts = 0;
        while (attempts < 100) {
            int x = random.nextInt(width);
            int y = random.nextInt(height);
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