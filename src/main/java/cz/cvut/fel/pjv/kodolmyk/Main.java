package cz.cvut.fel.pjv.kodolmyk;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class Main extends Application {
    private static final int CELL_SIZE = 12; // 1 cell size
    private final WorldMap worldMap = new WorldMap(64, 36); // full grid

    @Override
    public void start(Stage primaryStage) {
        // size dependent on grid
        int canvasWidth = worldMap.getWidth() * CELL_SIZE;
        int canvasHeight = worldMap.getHeight() * CELL_SIZE;

        Canvas canvas = new Canvas(canvasWidth, canvasHeight);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // basic render
        render(gc);

        BorderPane root = new BorderPane(canvas);
        // dark background
        root.setStyle("-fx-background-color: #121212; -fx-padding: 20;");

        Scene scene = new Scene(root, 820, 500);
        primaryStage.setTitle("Evolution Simulation - Grid View");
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