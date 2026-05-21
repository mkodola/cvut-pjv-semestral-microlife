package cz.cvut.fel.pjv.kodolmyk.ui;

import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class LogLevelControl {

    public VBox build() {
        VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER_LEFT);
        Label label = new Label("LOG LEVEL:");
        label.setTextFill(Color.GRAY);
        ComboBox<String> selector = new ComboBox<>();
        selector.setFocusTraversable(false);
        selector.getItems().addAll("INFO", "DEBUG", "OFF");
        selector.setValue("INFO");
        selector.setStyle("-fx-background-color: #b8c918; -fx-text-color: white; -fx-border-color: #333333;");
        selector.setOnAction(_ -> applyLevel(selector.getValue()));
        box.getChildren().addAll(label, selector);
        return box;
    }

    private void applyLevel(String level) {
        ch.qos.logback.classic.LoggerContext ctx =
                (ch.qos.logback.classic.LoggerContext) org.slf4j.LoggerFactory.getILoggerFactory();
        ch.qos.logback.classic.Level logbackLevel = switch (level) {
            case "OFF" -> ch.qos.logback.classic.Level.OFF;
            case "DEBUG" -> ch.qos.logback.classic.Level.DEBUG;
            default -> ch.qos.logback.classic.Level.INFO;
        };
        ctx.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME).setLevel(logbackLevel);
    }
}
