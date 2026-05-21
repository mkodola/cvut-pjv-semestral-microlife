package cz.cvut.fel.pjv.kodolmyk.ui;

import cz.cvut.fel.pjv.kodolmyk.engine.SimulationEngine;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class StatsDisplay {

    private Label stepsValueLabel;
    private Label speedValueLabel;

    public VBox build() {
        VBox box = new VBox(8);
        box.setAlignment(Pos.CENTER_LEFT);
        Label stepsLabel = new Label("CURRENT STEP:");
        stepsLabel.setTextFill(Color.GRAY);
        stepsValueLabel = new Label("0");
        stepsValueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        stepsValueLabel.setTextFill(Color.WHITE);
        Label speedLabel = new Label("SPEED (arrows UP/DOWN):");
        speedLabel.setTextFill(Color.GRAY);
        speedValueLabel = new Label("1x");
        speedValueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        speedValueLabel.setTextFill(Color.web("b8c918"));
        box.getChildren().addAll(stepsLabel, stepsValueLabel, speedLabel, speedValueLabel);
        return box;
    }

    public void update(SimulationEngine engine, int speedLevel) {
        stepsValueLabel.setText(String.valueOf(engine.getTotalSteps()));
        speedValueLabel.setText(switch (speedLevel) {
            case 0 -> "PAUSED (Freeze)";
            case 1 -> "1x (Real-time)";
            case 2 -> "10x (Fast)";
            case 3 -> "100x (Very Fast)";
            case 4 -> "1000x (Ultra Speed)";
            case 5 -> "10000x (Hyper Speed)";
            default -> "1x";
        });
    }
}
