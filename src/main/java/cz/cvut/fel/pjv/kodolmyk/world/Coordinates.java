package cz.cvut.fel.pjv.kodolmyk.world;

/**
 * Immutable record representing a 2D integer grid position.
 */
public record Coordinates(int x, int y) {

    /**
     * Returns a new Coordinates shifted by the given deltas.
     *
     * @param dx horizontal offset
     * @param dy vertical offset
     * @return a new Coordinates at (x + dx, y + dy)
     */
    public Coordinates add(final int dx, final int dy) {
        return new Coordinates(this.x + dx, this.y + dy);
    }
}
