package cz.cvut.fel.pjv.kodolmyk.ui;

import cz.cvut.fel.pjv.kodolmyk.engine.SimulationEngine;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Displays the current generation number as a large, prominently styled label.
 */
public class GenerationDisplay {

    private static final int GENERATION_FONT_SIZE = 36;

    private Label generationValueLabel;

    /**
     * Constructs the generation VBox and initializes the label reference used during updates.
     *
     * @return the built VBox containing the generation number label
     */
    public VBox build() {
        final VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER);
        final Label label = new Label("GENERATION NUMBER:");
        label.setTextFill(Color.GRAY);
        generationValueLabel = new Label("1");
        generationValueLabel.setFont(Font.font("Arial", FontWeight.BOLD, GENERATION_FONT_SIZE));
        generationValueLabel.setTextFill(Color.web("#b8c918"));
        box.getChildren().addAll(label, generationValueLabel);
        return box;
    }

    /**
     * Updates the generation label to the current generation reported by the engine.
     *
     * @param engine the current simulation engine
     */
    public void update(final SimulationEngine engine) {
        generationValueLabel.setText(String.valueOf(engine.getCurrentGeneration()));
    }
}
