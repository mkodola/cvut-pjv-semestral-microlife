package cz.cvut.fel.pjv.kodolmyk.ui;

import cz.cvut.fel.pjv.kodolmyk.engine.SimulationEngine;
import cz.cvut.fel.pjv.kodolmyk.world.CellType;
import cz.cvut.fel.pjv.kodolmyk.world.Coordinates;
import cz.cvut.fel.pjv.kodolmyk.world.WorldMap;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JavaFX Application class that wires together the canvas, game loop, UI panels, and input handling.
 */
public class SimulationApp extends Application {

    private static final Logger log = LoggerFactory.getLogger(SimulationApp.class);
    private static final int GRID_WIDTH = 64;
    private static final int GRID_HEIGHT = 36;
    private static final int CELL_SIZE = 18;
    private static final int RIGHT_PANEL_WIDTH = 260;
    private static final int BOTTOM_PANEL_HEIGHT = 160;
    private static final int INITIAL_RESOURCE_COUNT = 60;
    private static final int GAME_LOOP_PERIOD_MS = 50;

    private final WorldMap worldMap = new WorldMap(GRID_WIDTH, GRID_HEIGHT);
    private UiController uiController;
    private SimulationRenderer renderer;

    /**
     * JavaFX entry point. Builds the scene, sets up the canvas and input handlers,
     * starts the game loop, and displays the primary stage.
     *
     * @param primaryStage the top-level window provided by the JavaFX runtime
     */
    @Override
    public void start(final Stage primaryStage) {
        final int canvasWidth = GRID_WIDTH * CELL_SIZE;
        final int canvasHeight = GRID_HEIGHT * CELL_SIZE;

        for (int i = 0; i < INITIAL_RESOURCE_COUNT; i++) worldMap.spawnFood();
        for (int i = 0; i < INITIAL_RESOURCE_COUNT; i++) worldMap.spawnPoison();

        uiController = new UiController(worldMap, new SimulationEngine(worldMap));
        renderer = new SimulationRenderer(worldMap, CELL_SIZE);

        final Canvas canvas = new Canvas(canvasWidth, canvasHeight);
        final GraphicsContext gc = canvas.getGraphicsContext2D();

        // Wall drawing handler shared between press and drag so lines are drawn continuously
        final javafx.event.EventHandler<javafx.scene.input.MouseEvent> handleWallDrawing = event -> {
            final String mode = uiController.getMouseMode();
            if ("NONE".equals(mode)) return;
            final int cellX = (int) (event.getX() / CELL_SIZE);
            final int cellY = (int) (event.getY() / CELL_SIZE);
            // Ignore clicks on the outer border cells to prevent erasing permanent boundary walls
            if (cellX <= 0 || cellX >= GRID_WIDTH - 1 || cellY <= 0 || cellY >= GRID_HEIGHT - 1) return;
            final Coordinates targetPos = new Coordinates(cellX, cellY);
            if ("WALL".equals(mode)) {
                worldMap.setCell(targetPos, CellType.WALL);
            } else if ("ERASE".equals(mode) && worldMap.checkCell(targetPos) == CellType.WALL) {
                worldMap.setCell(targetPos, CellType.EMPTY);
            }
        };

        canvas.setOnMousePressed(handleWallDrawing);
        canvas.setOnMouseDragged(handleWallDrawing);

        initGameLoop(gc);

        final BorderPane root = uiController.buildLayout(canvas);
        final Scene scene = new Scene(root, canvasWidth + RIGHT_PANEL_WIDTH, canvasHeight + BOTTOM_PANEL_HEIGHT);

        // Use an EventFilter on the scene so speed keys fire regardless of which node has focus
        scene.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == javafx.scene.input.KeyCode.UP) {
                uiController.incrementSpeed();
                uiController.updatePanels();
                event.consume();
            } else if (event.getCode() == javafx.scene.input.KeyCode.DOWN) {
                uiController.decrementSpeed();
                uiController.updatePanels();
                event.consume();
            }
        });

        primaryStage.setTitle("Evolution Simulation");
        primaryStage.setScene(scene);
        try (java.io.InputStream iconStream = getClass().getResourceAsStream("/icon.png")) {
            if (iconStream != null) {
                primaryStage.getIcons().add(new javafx.scene.image.Image(iconStream));
            }
        } catch (Exception e) {
            log.warn("Could not load application icon stream data: {}", e.getMessage());
        }
        primaryStage.setMaximized(true);
        primaryStage.show();
    }

    /**
     * Starts the repeating scheduled service that drives the simulation.
     *
     * @param gc the graphics context used to paint the canvas after each tick batch
     */
    private void initGameLoop(final GraphicsContext gc) {
        final javafx.concurrent.ScheduledService<Void> simulationService = new javafx.concurrent.ScheduledService<>() {
            @Override
            protected javafx.concurrent.Task<Void> createTask() {
                return new javafx.concurrent.Task<>() {
                    @Override
                    protected Void call() {
                        final int level = uiController.getSpeedLevel();
                        if (level == 0) return null;
                        final SimulationEngine engine = uiController.getSimulationEngine();
                        // Higher speed levels batch multiple ticks per service interval
                        final int steps = switch (level) {
                            case 2 -> 10;
                            case 3 -> 100;
                            case 4 -> 1000;
                            case 5 -> 10000;
                            default -> 1;
                        };
                        for (int i = 0; i < steps; i++) engine.nextTick();
                        return null;
                    }
                };
            }
        };
        simulationService.setOnSucceeded(_ -> {
            renderer.render(gc, uiController.getSimulationEngine());
            uiController.updatePanels();
        });
        simulationService.setPeriod(javafx.util.Duration.millis(GAME_LOOP_PERIOD_MS));
        simulationService.start();
    }
}
