package cz.cvut.fel.pjv.kodolmyk.ui;

import cz.cvut.fel.pjv.kodolmyk.engine.SimulationEngine;
import cz.cvut.fel.pjv.kodolmyk.entity.Bio;
import cz.cvut.fel.pjv.kodolmyk.world.CellType;
import cz.cvut.fel.pjv.kodolmyk.world.Coordinates;
import cz.cvut.fel.pjv.kodolmyk.world.WorldMap;
import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * Handles all JavaFX canvas rendering for the simulation.
 * Draws the grid cells and living bots on every frame produced by the game loop.
 */
public class SimulationRenderer {

    private static final double GRID_LINE_WIDTH = 0.5;
    private static final int BOT_HEALTH_FONT_SIZE = 11;

    private final WorldMap worldMap;
    private final int cellSize;

    /**
     * Creates a renderer for the given world map using the specified cell pixel size.
     *
     * @param worldMap the grid whose cells are drawn each frame
     * @param cellSize the pixel width and height of each grid cell
     */
    public SimulationRenderer(final WorldMap worldMap, final int cellSize) {
        this.worldMap = worldMap;
        this.cellSize = cellSize;
    }

    /**
     * Draws a complete frame: first the grid cells, then living bots on top.
     *
     * @param gc the graphics context to paint into
     * @param engine the engine providing the current bot list
     */
    public void render(final GraphicsContext gc, final SimulationEngine engine) {
        for (int x = 0; x < worldMap.getWidth(); x++) {
            for (int y = 0; y < worldMap.getHeight(); y++) {
                final CellType type = worldMap.checkCell(new Coordinates(x, y));
                if (type == CellType.WALL) {
                    gc.setFill(Color.GRAY);
                } else if (type == CellType.FOOD) {
                    gc.setFill(Color.web("#00aa00"));
                } else if (type == CellType.POISON) {
                    gc.setFill(Color.web("#ff0000"));
                } else {
                    gc.setFill(Color.BLACK);
                }
                gc.fillRect(x * cellSize, y * cellSize, cellSize, cellSize);
                // Subtle grid lines to make individual cells visible without distracting from bots
                gc.setStroke(Color.web("#2A2A2A"));
                gc.setLineWidth(GRID_LINE_WIDTH);
                gc.strokeRect(x * cellSize, y * cellSize, cellSize, cellSize);
            }
        }

        gc.setFont(Font.font("Arial", FontWeight.BOLD, BOT_HEALTH_FONT_SIZE));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);

        for (final Bio bio : engine.getBots()) {
            if (bio.getHealth() > 0) {
                final Coordinates pos = bio.getPosition();
                final int x = pos.x();
                final int y = pos.y();
                gc.setFill(bio.getColor());
                // Inset by 1px so the bot square doesn't overlap the grid line
                gc.fillRect(x * cellSize + 1, y * cellSize + 1, cellSize - 2, cellSize - 2);
                gc.setFill(Color.WHITE);
                gc.fillText(String.valueOf(bio.getHealth()),
                        x * cellSize + cellSize / 2.0, y * cellSize + cellSize / 2.0);
            }
        }
    }
}
