package cz.cvut.fel.pjv.kodolmyk.ui;

import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/**
 * Provides a ComboBox that lets the user switch the application log level at runtime
 * between INFO, DEBUG, and OFF without restarting.
 */
public class LogLevelControl {

    private static final String SELECTOR_STYLE =
            "-fx-background-color: #b8c918; -fx-text-color: white; -fx-border-color: #333333;";

    /**
     * Constructs and returns the log level VBox, wiring the ComboBox selection to Logback.
     *
     * @return the built VBox containing the label and selector
     */
    public VBox build() {
        final VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER_LEFT);
        final Label label = new Label("LOG LEVEL:");
        label.setTextFill(Color.GRAY);
        final ComboBox<String> selector = new ComboBox<>();
        selector.setFocusTraversable(false);
        selector.getItems().addAll("INFO", "DEBUG", "OFF");
        selector.setValue("INFO");
        selector.setStyle(SELECTOR_STYLE);
        selector.setOnAction(_ -> applyLevel(selector.getValue()));
        box.getChildren().addAll(label, selector);
        return box;
    }

    /**
     * Applies the selected log level to the root Logback logger context.
     *
     * @param level the selected level string: "INFO", "DEBUG", or "OFF"
     */
    private void applyLevel(final String level) {
        // Cast to Logback's concrete type to access the runtime level-change API
        final ch.qos.logback.classic.LoggerContext ctx =
                (ch.qos.logback.classic.LoggerContext) org.slf4j.LoggerFactory.getILoggerFactory();
        final ch.qos.logback.classic.Level logbackLevel = switch (level) {
            case "OFF" -> ch.qos.logback.classic.Level.OFF;
            case "DEBUG" -> ch.qos.logback.classic.Level.DEBUG;
            default -> ch.qos.logback.classic.Level.INFO;
        };
        ctx.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME).setLevel(logbackLevel);
    }
}
