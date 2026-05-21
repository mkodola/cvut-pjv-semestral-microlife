package cz.cvut.fel.pjv.kodolmyk.ui;

import cz.cvut.fel.pjv.kodolmyk.engine.SimulationEngine;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class GenerationDisplay {

    private Label generationValueLabel;

    public VBox build() {
        VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER);
        Label label = new Label("GENERATION NUMBER:");
        label.setTextFill(Color.GRAY);
        generationValueLabel = new Label("1");
        generationValueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        generationValueLabel.setTextFill(Color.web("#b8c918"));
        box.getChildren().addAll(label, generationValueLabel);
        return box;
    }

    public void update(SimulationEngine engine) {
        generationValueLabel.setText(String.valueOf(engine.getCurrentGeneration()));
    }
}
