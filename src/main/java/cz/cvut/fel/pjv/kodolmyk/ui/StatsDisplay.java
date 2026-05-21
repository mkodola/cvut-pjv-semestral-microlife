package cz.cvut.fel.pjv.kodolmyk.ui;

import cz.cvut.fel.pjv.kodolmyk.engine.SimulationEngine;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Displays the current simulation step count and active speed level as live-updating labels.
 */
public class StatsDisplay {

    private static final int STEP_FONT_SIZE = 20;
    private static final int SPEED_FONT_SIZE = 14;

    private Label stepsValueLabel;
    private Label speedValueLabel;

    /**
     * Constructs the stats VBox and initializes the label references used during updates.
     *
     * @return the built VBox containing step count and speed labels
     */
    public VBox build() {
        final VBox box = new VBox(8);
        box.setAlignment(Pos.CENTER_LEFT);
        final Label stepsLabel = new Label("CURRENT STEP:");
        stepsLabel.setTextFill(Color.GRAY);
        stepsValueLabel = new Label("0");
        stepsValueLabel.setFont(Font.font("Arial", FontWeight.BOLD, STEP_FONT_SIZE));
        stepsValueLabel.setTextFill(Color.WHITE);
        final Label speedLabel = new Label("SPEED (arrows UP/DOWN):");
        speedLabel.setTextFill(Color.GRAY);
        speedValueLabel = new Label("1x");
        speedValueLabel.setFont(Font.font("Arial", FontWeight.BOLD, SPEED_FONT_SIZE));
        speedValueLabel.setTextFill(Color.web("b8c918"));
        box.getChildren().addAll(stepsLabel, stepsValueLabel, speedLabel, speedValueLabel);
        return box;
    }

    /**
     * Updates the step count and speed labels to reflect the current simulation state.
     *
     * @param engine the current engine used to read the total step count
     * @param speedLevel the active speed level (0 = paused, 1-5 = increasing multipliers)
     */
    public void update(final SimulationEngine engine, final int speedLevel) {
        stepsValueLabel.setText(String.valueOf(engine.getTotalSteps()));
        // Map integer speed levels to human-readable strings shown in the UI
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
