package cz.cvut.fel.pjv.kodolmyk.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.function.Consumer;

/**
 * Provides three toggle buttons — Cursor, Draw Walls, and Erase Walls
 */
public class WallModeControl {

    private static final String INACTIVE = "-fx-background-color: #222222; -fx-text-fill: white; -fx-border-color: #333333;";
    private static final String ACTIVE = "-fx-background-color: #b8c918; -fx-text-fill: black;";

    private final Consumer<String> onModeChange;

    /**
     * Creates the wall mode control with the given mode-change callback.
     * @param onModeChange callback invoked with the new mode string ("NONE", "WALL", or "ERASE")
     *                     when the user clicks a button
     */
    public WallModeControl(final Consumer<String> onModeChange) {
        this.onModeChange = onModeChange;
    }

    /**
     * Constructs and returns the wall mode VBox with all three toggle buttons wired up.
     */
    public VBox build() {
        final VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER_LEFT);
        final Label label = new Label("MOUSE MODE:");
        label.setTextFill(Color.GRAY);
        final Button btnNone = new Button("Cursor");
        final Button btnWall = new Button("Draw Walls");
        final Button btnErase = new Button("Erase Walls");
        btnNone.setFocusTraversable(false);
        btnWall.setFocusTraversable(false);
        btnErase.setFocusTraversable(false);
        btnNone.setStyle(ACTIVE);
        btnWall.setStyle(INACTIVE);
        btnErase.setStyle(INACTIVE);
        // Each button highlights itself and dims the others to show the current active mode
        btnNone.setOnAction(_ -> { onModeChange.accept("NONE"); btnNone.setStyle(ACTIVE); btnWall.setStyle(INACTIVE); btnErase.setStyle(INACTIVE); });
        btnWall.setOnAction(_ -> { onModeChange.accept("WALL"); btnWall.setStyle(ACTIVE); btnNone.setStyle(INACTIVE); btnErase.setStyle(INACTIVE); });
        btnErase.setOnAction(_ -> { onModeChange.accept("ERASE"); btnErase.setStyle(ACTIVE); btnNone.setStyle(INACTIVE); btnWall.setStyle(INACTIVE); });
        final HBox controls = new HBox(10);
        controls.setAlignment(Pos.CENTER_LEFT);
        controls.getChildren().addAll(btnNone, btnWall, btnErase);
        box.getChildren().addAll(label, controls);
        return box;
    }
}
