package cz.cvut.fel.pjv.kodolmyk.ui;

import cz.cvut.fel.pjv.kodolmyk.engine.SimulationEngine;
import cz.cvut.fel.pjv.kodolmyk.world.WorldMap;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.BorderPane;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Central UI orchestrator that owns shared UI state and coordinates between the simulation engine
 * and the display panels. Manages speed level, mouse mode, and the active engine reference.
 */
public class UiController {

    private static final Logger log = LoggerFactory.getLogger(UiController.class);
    private static final String ROOT_STYLE = "-fx-background-color: #121212; -fx-padding: 20;";
    private static final int RESOURCE_SPAWN_COUNT = 60;
    private static final int MAX_SPEED_LEVEL = 5;

    private final WorldMap worldMap;
    private SimulationEngine simulationEngine;
    private int speedLevel = 1;
    private String mouseMode = "NONE";

    private RightPanel rightPanel;
    private BottomPanel bottomPanel;

    /**
     * Creates a UiController bound to the given world map and initial simulation engine.
     *
     * @param worldMap the shared grid used by the simulation and UI controls
     * @param simulationEngine the initial engine instance; may be replaced on restart
     */
    public UiController(final WorldMap worldMap, final SimulationEngine simulationEngine) {
        this.worldMap = worldMap;
        this.simulationEngine = simulationEngine;
    }

    public SimulationEngine getSimulationEngine() { return simulationEngine; }
    public String getMouseMode() { return mouseMode; }
    public int getSpeedLevel() { return speedLevel; }

    /** Increases simulation speed by one level, up to the maximum of 5. */
    public void incrementSpeed() { if (speedLevel < MAX_SPEED_LEVEL) speedLevel++; }

    /** Decreases simulation speed by one level, down to 0 (paused). */
    public void decrementSpeed() { if (speedLevel > 0) speedLevel--; }

    /**
     * Assembles the full window layout by creating both panels and placing them in a BorderPane.
     * @param canvas the rendering canvas placed at the center of the layout
     * @return the root BorderPane ready to be set as the scene root
     */
    public BorderPane buildLayout(final Canvas canvas) {
        rightPanel = new RightPanel(canvas, this::getSimulationEngine, this::updatePanels);
        bottomPanel = new BottomPanel(worldMap, mode -> mouseMode = mode, this::restart);

        final BorderPane root = new BorderPane(canvas);
        root.setStyle(ROOT_STYLE);
        root.setCenter(canvas);
        root.setRight(rightPanel.build());
        root.setBottom(bottomPanel.build());
        return root;
    }

    /**
     * Pushes the current engine state to all display panels so labels and boxes are refreshed.
     */
    public void updatePanels() {
        rightPanel.update(simulationEngine);
        bottomPanel.update(simulationEngine, speedLevel);
    }

    private void restart() {
        speedLevel = 1;
        log.warn("Executing FULL RESET of the simulation environment.");
        worldMap.clearResources();
        for (int i = 0; i < RESOURCE_SPAWN_COUNT; i++) worldMap.spawnFood();
        for (int i = 0; i < RESOURCE_SPAWN_COUNT; i++) worldMap.spawnPoison();
        // Replace the engine instance; the game loop reads it via getSimulationEngine() each tick
        simulationEngine = new SimulationEngine(worldMap);
        rightPanel.resetRecord();
        log.info("Full reset complete. Generation 1 initialized.");
        updatePanels();
    }
}
