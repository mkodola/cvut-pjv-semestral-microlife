package cz.cvut.fel.pjv.logic;

/**
 * Base class for all objects on the simulation grid.
 */
public abstract class AbstractEntity {
    protected int x;
    protected int y;

    public AbstractEntity(int x, int y) {
        this.x = x;
        this.y = y;
    }
}