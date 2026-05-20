package cz.cvut.fel.pjv.kodolmyk;

//coordinates of cells
public record Coordinates(int x, int y) {
    public Coordinates add(int dx, int dy) {
        return new Coordinates(this.x + dx, this.y + dy);
    }
}