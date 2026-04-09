package cz.cvut.fel.pjv.logic;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages the 2D grid and the population of bots.
 */
public class World {
    private int width;
    private int height;
    private AbstractEntity[][] grid;
    private List<Bot> bots = new ArrayList<>();

    public World(int width, int height) {
        this.width = width;
        this.height = height;
        this.grid = new AbstractEntity[width][height];
    }

    /**
     * Updates all entities in the world for the next frame.
     */
    public void update() {
        // Core simulation loop
    }

    /**
     * Places food or poison in a random empty cell.
     */
    public void spawnResource() {
        // Logic for food/poison placement
    }
}