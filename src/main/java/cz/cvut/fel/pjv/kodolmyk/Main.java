package cz.cvut.fel.pjv.kodolmyk;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class Main extends Application {
    private static final int GRID_WIDTH = 64;
    private static final int GRID_HEIGHT = 36;
    private static final int CELL_SIZE = 16;
    private static final int RIGHT_PANEL_WIDTH = 240;
    private static final int BOTTOM_PANEL_HEIGHT = 240;

    private final WorldMap worldMap = new WorldMap(GRID_WIDTH, GRID_HEIGHT); // full grid

    @Override
    public void start(Stage primaryStage) {
        // size dependent on grid
        int canvasWidth = GRID_WIDTH * CELL_SIZE;
        int canvasHeight = GRID_HEIGHT * CELL_SIZE;

        Canvas canvas = new Canvas(canvasWidth, canvasHeight);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        // basic render
        render(gc);

        // Пустой контейнер под правую панель (ширина 240px)
        VBox rightPanelPlaceholder = new VBox();
        rightPanelPlaceholder.setPrefWidth(RIGHT_PANEL_WIDTH);
        rightPanelPlaceholder.setStyle("-fx-background-color: #1A1A1A; -fx-border-color: #2A2A2A; -fx-border-width: 0 0 0 1;");

        // Пустой контейнер под нижнюю панель (высота 100px)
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
        primaryStage.show();
    }

    //draws the background grid and walls
    private void render(GraphicsContext gc) {
        for (int x = 0; x < worldMap.getWidth(); x++) {
            for (int y = 0; y < worldMap.getHeight(); y++) {
                CellType type = worldMap.checkCell(new Coordinates(x, y));

                //draw cell by type
                if (type == CellType.WALL) {
                    gc.setFill(Color.GRAY); //walls
                } else {
                    gc.setFill(Color.BLACK); //empty
                }
                gc.fillRect(x * CELL_SIZE, y * CELL_SIZE, CELL_SIZE, CELL_SIZE);

                //grid between cells
                gc.setStroke(Color.web("#2A2A2A")); //dark-grey
                gc.setLineWidth(0.5);
                gc.strokeRect(x * CELL_SIZE, y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}