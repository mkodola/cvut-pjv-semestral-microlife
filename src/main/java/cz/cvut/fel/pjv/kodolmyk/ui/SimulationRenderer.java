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

public class SimulationRenderer {

    private final WorldMap worldMap;
    private final int cellSize;

    public SimulationRenderer(WorldMap worldMap, int cellSize) {
        this.worldMap = worldMap;
        this.cellSize = cellSize;
    }

    public void render(GraphicsContext gc, SimulationEngine engine) {
        for (int x = 0; x < worldMap.getWidth(); x++) {
            for (int y = 0; y < worldMap.getHeight(); y++) {
                CellType type = worldMap.checkCell(new Coordinates(x, y));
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
                gc.setStroke(Color.web("#2A2A2A"));
                gc.setLineWidth(0.5);
                gc.strokeRect(x * cellSize, y * cellSize, cellSize, cellSize);
            }
        }

        gc.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);

        for (Bio bio : engine.getBots()) {
            if (bio.getHealth() > 0) {
                Coordinates pos = bio.getPosition();
                int x = pos.x();
                int y = pos.y();
                gc.setFill(bio.getColor());
                gc.fillRect(x * cellSize + 1, y * cellSize + 1, cellSize - 2, cellSize - 2);
                gc.setFill(Color.WHITE);
                gc.fillText(String.valueOf(bio.getHealth()),
                        x * cellSize + cellSize / 2.0, y * cellSize + cellSize / 2.0);
            }
        }
    }
}
