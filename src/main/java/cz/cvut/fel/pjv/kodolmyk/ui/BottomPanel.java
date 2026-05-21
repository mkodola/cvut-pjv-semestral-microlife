package cz.cvut.fel.pjv.kodolmyk.ui;

import cz.cvut.fel.pjv.kodolmyk.engine.SimulationEngine;
import cz.cvut.fel.pjv.kodolmyk.world.WorldMap;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;

import java.util.function.Consumer;

public class BottomPanel {

    private final StatsDisplay statsDisplay = new StatsDisplay();
    private final SurvivorsDisplay survivorsDisplay = new SurvivorsDisplay();
    private final GenerationDisplay generationDisplay = new GenerationDisplay();
    private final WallModeControl wallModeControl;
    private final SpawnerControl spawnerControl;
    private final EngineResetControl resetControl;

    public BottomPanel(WorldMap worldMap, Consumer<String> onMouseModeChange, Runnable onRestart) {
        this.wallModeControl = new WallModeControl(onMouseModeChange);
        this.spawnerControl = new SpawnerControl(worldMap);
        this.resetControl = new EngineResetControl(onRestart);
    }

    public HBox build() {
        HBox panel = new HBox(30);
        panel.setPrefHeight(160);
        panel.setPadding(new Insets(15));
        panel.setAlignment(Pos.CENTER_LEFT);
        panel.setStyle("-fx-background-color: #141414; -fx-border-color: #2A2A2A; -fx-border-width: 1 0 0 0;");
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

    public void update(SimulationEngine engine, int speedLevel) {
        statsDisplay.update(engine, speedLevel);
        survivorsDisplay.update(engine.getLastSurvivors());
        generationDisplay.update(engine);
    }
}
