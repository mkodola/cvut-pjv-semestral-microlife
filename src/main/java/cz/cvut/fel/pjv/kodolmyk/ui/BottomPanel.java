package cz.cvut.fel.pjv.kodolmyk.ui;

import cz.cvut.fel.pjv.kodolmyk.engine.SimulationEngine;
import cz.cvut.fel.pjv.kodolmyk.world.WorldMap;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;

import java.util.function.Consumer;

/**
 * Assembles the bottom status and control bar by composing six focused sub-components.
 */
public class BottomPanel {

    private final StatsDisplay statsDisplay = new StatsDisplay();
    private final SurvivorsDisplay survivorsDisplay = new SurvivorsDisplay();
    private final GenerationDisplay generationDisplay = new GenerationDisplay();
    private final WallModeControl wallModeControl;
    private final SpawnerControl spawnerControl;
    private final EngineResetControl resetControl;

    private static final String PANEL_STYLE =
            "-fx-background-color: #141414; -fx-border-color: #2A2A2A; -fx-border-width: 1 0 0 0;";
    private static final int PANEL_HEIGHT = 160;

    /**
     * Creates the bottom panel and wires callbacks into the interactive control components.
     *
     * @param worldMap the grid modified by spawner and wall controls
     * @param onMouseModeChange callback invoked when the user switches wall-drawing mode
     * @param onRestart callback invoked when the user clicks the Restart button
     */
    public BottomPanel(final WorldMap worldMap, final Consumer<String> onMouseModeChange, final Runnable onRestart) {
        this.wallModeControl = new WallModeControl(onMouseModeChange);
        this.spawnerControl = new SpawnerControl(worldMap);
        this.resetControl = new EngineResetControl(onRestart);
    }

    /**
     * Builds and returns the bottom HBox by calling each sub-component's {@code build()} method.
     *
     * @return the fully assembled bottom panel ready to be added to the scene
     */
    public HBox build() {
        final HBox panel = new HBox(30);
        panel.setPrefHeight(PANEL_HEIGHT);
        panel.setPadding(new Insets(15));
        panel.setAlignment(Pos.CENTER_LEFT);
        panel.setStyle(PANEL_STYLE);
        panel.getChildren().addAll(
                statsDisplay.build(),
                survivorsDisplay.build(),
                generationDisplay.build(),
                new LogLevelControl().build(),
                wallModeControl.build(),
                spawnerControl.build(),
                resetControl.build()
        );
        return panel;
    }

    /**
     * Forwards the current engine state to each display component so all labels are refreshed.
     *
     * @param engine the current simulation engine
     * @param speedLevel the current speed level used by the stats display
     */
    public void update(final SimulationEngine engine, final int speedLevel) {
        statsDisplay.update(engine, speedLevel);
        survivorsDisplay.update(engine.getLastSurvivors());
        generationDisplay.update(engine);
    }
}
