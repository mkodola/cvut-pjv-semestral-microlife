package cz.cvut.fel.pjv.kodolmyk.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/**
 * Provides the Restart button that triggers a full simulation reset back to Generation 1.
 */
public class EngineResetControl {

    private static final String RESTART_BTN_STYLE =
            "-fx-background-color: #b8c918; -fx-text-fill: black; -fx-font-weight: bold; -fx-pref-height: 60; -fx-pref-width: 90;";

    private final Runnable onRestart;

    /**
     * Creates the reset control with the given restart callback.
     *
     * @param onRestart the action executed when the user clicks the Restart button
     */
    public EngineResetControl(final Runnable onRestart) {
        this.onRestart = onRestart;
    }

    /**
     * Constructs and returns the reset VBox containing the labeled Restart button.
     *
     * @return the built VBox ready to be added to the bottom panel
     */
    public VBox build() {
        final VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER_LEFT);
        final Label label = new Label("RESET SYSTEM:");
        label.setTextFill(Color.GRAY);
        final Button btnRestart = new Button("Restart");
        btnRestart.setFocusTraversable(false);
        btnRestart.setStyle(RESTART_BTN_STYLE);
        btnRestart.setOnAction(_ -> onRestart.run());
        box.getChildren().addAll(label, btnRestart);
        return box;
    }
}
