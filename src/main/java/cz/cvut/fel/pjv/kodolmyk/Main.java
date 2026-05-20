package cz.cvut.fel.pjv.kodolmyk;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main entry point for the simulation application.
 */
public class Main extends Application {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    @Override
    public void start(Stage primaryStage) {
        logger.info("Starting JavaFX interface...");

        Label label = new Label("Evolution Simulation Test");
        StackPane root = new StackPane(label);
        Scene scene = new Scene(root, 800, 480); // Разрешение из оригинального проекта

        primaryStage.setTitle("Evolution Simulation");
        primaryStage.setScene(scene);
        primaryStage.show();

        logger.debug("Main window displayed successfully.");
    }

    static void main(String[] args) {
        logger.info("Application initialized.");
        launch(args);
    }
}
