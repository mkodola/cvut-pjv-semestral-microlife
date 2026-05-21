package cz.cvut.fel.pjv.kodolmyk.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class EngineResetControl {

    private final Runnable onRestart;

    public EngineResetControl(Runnable onRestart) {
        this.onRestart = onRestart;
    }

    public VBox build() {
        VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER_LEFT);
        Label label = new Label("RESET SYSTEM:");
        label.setTextFill(Color.GRAY);
        Button btnRestart = new Button("Restart");
        btnRestart.setFocusTraversable(false);
        btnRestart.setStyle("-fx-background-color: #b8c918; -fx-text-fill: black; -fx-font-weight: bold; -fx-pref-height: 60; -fx-pref-width: 90;");
        btnRestart.setOnAction(_ -> onRestart.run());
        box.getChildren().addAll(label, btnRestart);
        return box;
    }
}
