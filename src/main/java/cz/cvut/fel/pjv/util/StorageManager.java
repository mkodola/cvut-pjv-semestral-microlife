package cz.cvut.fel.pjv.util;

import cz.cvut.fel.pjv.logic.World;

/**
 * Handles saving and loading simulation state via JSON.
 */
public class StorageManager {

    /**
     * Saves the current world to a JSON file.
     */
    public void saveSimulation(World world, String fileName) {
        // Jackson implementation
    }

    /**
     * Loads a world state from a JSON file.
     */
    public World loadSimulation(String fileName) {
        return null; // Stub
    }
}