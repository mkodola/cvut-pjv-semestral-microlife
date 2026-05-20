package cz.cvut.fel.pjv.kodolmyk;

import javafx.application.Application;
import javafx.geometry.VPos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Main extends Application {
    private static final int GRID_WIDTH = 64;
    private static final int GRID_HEIGHT = 36;
    private static final int CELL_SIZE = 18;
    private static final int RIGHT_PANEL_WIDTH = 240;
    private static final int BOTTOM_PANEL_HEIGHT = 240;

    private final WorldMap worldMap = new WorldMap(GRID_WIDTH, GRID_HEIGHT);// full grid
    private final List<Bio> bots = new ArrayList<>();
    private final Random random = new Random();

    @Override
    public void start(Stage primaryStage) {
        // size dependent on grid
        int canvasWidth = GRID_WIDTH * CELL_SIZE;
        int canvasHeight = GRID_HEIGHT * CELL_SIZE;

        //food and poison spawn
        for (int i = 0; i < 60; i++) worldMap.spawnFood();
        for (int i = 0; i < 60; i++) worldMap.spawnPoison();
        //64 bots spawn
        while (bots.size() < 64) {
            int x = random.nextInt(GRID_WIDTH);
            int y = random.nextInt(GRID_HEIGHT);
            Coordinates pos = new Coordinates(x, y);
            if (worldMap.checkCell(pos) == CellType.EMPTY) {
                bots.add(new Bio(pos));
            }
        }
        Canvas canvas = new Canvas(canvasWidth, canvasHeight);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        render(gc);

        VBox rightPanelPlaceholder = new VBox();
        rightPanelPlaceholder.setPrefWidth(RIGHT_PANEL_WIDTH);
        rightPanelPlaceholder.setStyle("-fx-background-color: #1A1A1A; -fx-border-color: #2A2A2A; -fx-border-width: 0 0 0 1;");

        HBox bottomPanelPlaceholder = new HBox();
        bottomPanelPlaceholder.setPrefHeight(BOTTOM_PANEL_HEIGHT);
        bottomPanelPlaceholder.setStyle("-fx-background-color: #1A1A1A; -fx-border-color: #2A2A2A; -fx-border-width: 1 0 0 0;");

        BorderPane root = new BorderPane(canvas);
        // dark background
        root.setStyle("-fx-background-color: #121212; -fx-padding: 20;");
        root.setCenter(canvas);
        root.setRight(rightPanelPlaceholder);
        root.setBottom(bottomPanelPlaceholder);

        int windowWidth = canvasWidth + RIGHT_PANEL_WIDTH;
        int windowHeight = canvasHeight + BOTTOM_PANEL_HEIGHT;

        Scene scene = new Scene(root, windowWidth, windowHeight);
        primaryStage.setTitle("Evolution Simulation");
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
        primaryStage.show();

    }

    //draws the background grid and walls
    private void render(GraphicsContext gc) {
        for (int x = 0; x < worldMap.getWidth(); x++) {
            for (int y = 0; y < worldMap.getHeight(); y++) {
                CellType type = worldMap.checkCell(new Coordinates(x, y));

                if (type == CellType.WALL) {
                    gc.setFill(Color.GRAY);
                    gc.fillRect(x * CELL_SIZE, y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                } else if (type == CellType.FOOD) {
                    gc.setFill(Color.web("#00aa00"));
                    gc.fillRect(x * CELL_SIZE, y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                } else if (type == CellType.POISON) {
                    gc.setFill(Color.web("#ff0000"));
                    gc.fillRect(x * CELL_SIZE, y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                } else {
                    gc.setFill(Color.BLACK);
                    gc.fillRect(x * CELL_SIZE, y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                }

                gc.setStroke(Color.web("#2A2A2A"));
                gc.setLineWidth(0.5);
                gc.strokeRect(x * CELL_SIZE, y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
            }
        }

        //bots adding to map
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 11)); // Slightly increased font size for 18px cells
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);

        for (Bio bio : bots) {
            Coordinates pos = bio.getPosition();
            int x = pos.x();
            int y = pos.y();

            gc.setFill(bio.getColor());
            gc.fillRect(x * CELL_SIZE + 1, y * CELL_SIZE + 1, CELL_SIZE - 2, CELL_SIZE - 2);

            gc.setFill(Color.WHITE);
            double centerX = x * CELL_SIZE + (CELL_SIZE / 2.0);
            double centerY = y * CELL_SIZE + (CELL_SIZE / 2.0);
            gc.fillText(String.valueOf(bio.getHealth()), centerX, centerY);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}