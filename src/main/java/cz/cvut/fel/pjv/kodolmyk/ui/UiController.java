package cz.cvut.fel.pjv.kodolmyk.ui;

import cz.cvut.fel.pjv.kodolmyk.engine.SimulationEngine;
import cz.cvut.fel.pjv.kodolmyk.world.WorldMap;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.BorderPane;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UiController {

    private static final Logger log = LoggerFactory.getLogger(UiController.class);

    private final WorldMap worldMap;
    private SimulationEngine simulationEngine;
    private int speedLevel = 1;
    private String mouseMode = "NONE";

    private RightPanel rightPanel;
    private BottomPanel bottomPanel;

    public UiController(WorldMap worldMap, SimulationEngine simulationEngine) {
        this.worldMap = worldMap;
        this.simulationEngine = simulationEngine;
    }

    public SimulationEngine getSimulationEngine() { return simulationEngine; }
    public String getMouseMode() { return mouseMode; }
    public int getSpeedLevel() { return speedLevel; }
    public void incrementSpeed() { if (speedLevel < 5) speedLevel++; }
    public void decrementSpeed() { if (speedLevel > 0) speedLevel--; }

    public BorderPane buildLayout(Canvas canvas) {
        rightPanel = new RightPanel(canvas, this::getSimulationEngine, this::updatePanels);
        bottomPanel = new BottomPanel(worldMap, mode -> mouseMode = mode, this::restart);

        BorderPane root = new BorderPane(canvas);
        root.setStyle("-fx-background-color: #121212; -fx-padding: 20;");
        root.setCenter(canvas);
        root.setRight(rightPanel.build());
        root.setBottom(bottomPanel.build());
        return root;
    }

    public void updatePanels() {
        rightPanel.update(simulationEngine);
        bottomPanel.update(simulationEngine, speedLevel);
    }

    private void restart() {
        speedLevel = 1;
        log.warn("Executing FULL RESET of the simulation environment.");
        worldMap.clearResources();
        for (int i = 0; i < 60; i++) worldMap.spawnFood();
        for (int i = 0; i < 60; i++) worldMap.spawnPoison();
        simulationEngine = new SimulationEngine(worldMap);
        rightPanel.resetRecord();
        log.info("Full reset complete. Generation 1 initialized.");
        updatePanels();
    }
}
