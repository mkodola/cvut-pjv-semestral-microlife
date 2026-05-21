package cz.cvut.fel.pjv.kodolmyk;

import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.List;

public class UiController {

    private static final Logger log = LoggerFactory.getLogger(UiController.class);

    private final WorldMap worldMap;
    private SimulationEngine simulationEngine;

    private int speedLevel = 1;
    private String mouseMode = "NONE";
    private int allTimeMaxRecord = 0;

    private final Label[] historyLabels = new Label[10];
    private final VBox[] survivorBoxes = new VBox[8];
    private final Label[] survivorHealthLabels = new Label[8];
    private final Label[] survivorGenLabels = new Label[8];
    private Label generationValueLabel;
    private Label stepsValueLabel;
    private Label speedValueLabel;
    private Label recordValueLabel;

    public UiController(WorldMap worldMap, SimulationEngine simulationEngine) {
        this.worldMap = worldMap;
        this.simulationEngine = simulationEngine;
    }

    public SimulationEngine getSimulationEngine() {
        return simulationEngine;
    }

    public String getMouseMode() {
        return mouseMode;
    }

    public int getSpeedLevel() {
        return speedLevel;
    }

    public void incrementSpeed() {
        if (speedLevel < 5) speedLevel++;
    }

    public void decrementSpeed() {
        if (speedLevel > 0) speedLevel--;
    }

    public BorderPane buildLayout(Canvas canvas) {
        VBox rightPanel = new VBox(10);
        rightPanel.setPrefWidth(260);
        rightPanel.setPadding(new Insets(15));
        rightPanel.setStyle("-fx-background-color: #141414; -fx-border-color: #2A2A2A; -fx-border-width: 0 0 0 1;");

        Label historyTitle = new Label("LATEST ITERATIONS:");
        historyTitle.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        historyTitle.setTextFill(Color.web("#999999"));
        rightPanel.getChildren().add(historyTitle);

        VBox historyContainer = new VBox(5);
        for (int i = 0; i < 10; i++) {
            historyLabels[i] = new Label("-");
            historyLabels[i].setFont(Font.font("Consolas", FontWeight.BOLD, 18));
            historyLabels[i].setTextFill(Color.web("#b8c918"));
            historyContainer.getChildren().add(historyLabels[i]);
        }
        rightPanel.getChildren().add(historyContainer);

        VBox recordBox = new VBox(5);
        recordBox.setPadding(new Insets(20, 0, 0, 0));

        Label recordTitle = new Label("ALL-TIME RECORD:");
        recordTitle.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        recordTitle.setTextFill(Color.web("#999999"));

        recordValueLabel = new Label("0");
        recordValueLabel.setFont(Font.font("Consolas", FontWeight.BOLD, 20));
        recordValueLabel.setTextFill(Color.web("#b8c918"));

        recordBox.getChildren().addAll(recordTitle, recordValueLabel);
        rightPanel.getChildren().add(recordBox);

        ObjectMapper mapper = new ObjectMapper();

        Button btnSave = new Button("Save State");
        Button btnLoad = new Button("Load State");

        btnSave.setFocusTraversable(false);
        btnLoad.setFocusTraversable(false);

        String fileBtnStyle = "-fx-background-color: #222222; -fx-text-fill: white; -fx-border-color: #333333; -fx-font-weight: bold;";
        btnSave.setStyle(fileBtnStyle);
        btnLoad.setStyle(fileBtnStyle);

        btnSave.setOnAction(_ -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save Simulation State");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON Files (*.json)", "*.json"));
            fileChooser.setInitialDirectory(new File(System.getProperty("user.dir")));
            File file = fileChooser.showSaveDialog(canvas.getScene().getWindow());
            if (file != null) {
                try {
                    SimulationSnapshot snapshot = simulationEngine.createSnapshot();
                    mapper.writerWithDefaultPrettyPrinter().writeValue(file, snapshot);
                    log.info("Simulation successfully saved to text stream at: {}", file.getName());
                } catch (Exception ex) {
                    log.error("Failed to compile JSON structured state data.", ex);
                }
            }
        });

        btnLoad.setOnAction(_ -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Load Simulation State");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON Files (*.json)", "*.json"));
            fileChooser.setInitialDirectory(new File(System.getProperty("user.dir")));
            File file = fileChooser.showOpenDialog(canvas.getScene().getWindow());
            if (file != null) {
                try {
                    SimulationSnapshot snapshot = mapper.readValue(file, SimulationSnapshot.class);
                    simulationEngine.loadSnapshot(snapshot);
                    log.info("Simulation state restored from file: {}", file.getName());
                    updatePanels();
                } catch (Exception ex) {
                    log.error("Failed to parse file records into valid snapshot instances.", ex);
                }
            }
        });

        rightPanel.getChildren().addAll(btnSave, btnLoad);

        // Bottom panel
        HBox bottomPanel = new HBox(30);
        bottomPanel.setPrefHeight(160);
        bottomPanel.setPadding(new Insets(15));
        bottomPanel.setAlignment(Pos.CENTER_LEFT);
        bottomPanel.setStyle("-fx-background-color: #141414; -fx-border-color: #2A2A2A; -fx-border-width: 1 0 0 0;");

        VBox statsBox = new VBox(8);
        statsBox.setAlignment(Pos.CENTER_LEFT);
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
        statsBox.getChildren().addAll(stepsLabel, stepsValueLabel, speedLabel, speedValueLabel);

        VBox survivorsWrapper = new VBox(8);
        survivorsWrapper.setAlignment(Pos.CENTER);
        Label survivorsTitle = new Label("SURVIVORS IN LATEST ITERATION:");
        survivorsTitle.setTextFill(Color.web("#999999"));
        survivorsTitle.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        HBox survivorsRow = new HBox(8);
        for (int i = 0; i < 8; i++) {
            survivorBoxes[i] = new VBox(2);
            survivorBoxes[i].setPrefSize(45, 55);
            survivorBoxes[i].setAlignment(Pos.CENTER);
            survivorBoxes[i].setStyle("-fx-background-color: #222222; -fx-border-color: #333333; -fx-border-radius: 3; -fx-background-radius: 3;");
            survivorHealthLabels[i] = new Label("-");
            survivorHealthLabels[i].setFont(Font.font("Arial", FontWeight.BOLD, 14));
            survivorHealthLabels[i].setTextFill(Color.WHITE);
            survivorGenLabels[i] = new Label("-");
            survivorGenLabels[i].setFont(Font.font("Arial", FontWeight.NORMAL, 11));
            survivorGenLabels[i].setTextFill(Color.web("#BBBBBB"));
            survivorBoxes[i].getChildren().addAll(survivorHealthLabels[i], survivorGenLabels[i]);
            survivorsRow.getChildren().add(survivorBoxes[i]);
        }
        survivorsWrapper.getChildren().addAll(survivorsTitle, survivorsRow);

        VBox genBox = new VBox(5);
        genBox.setAlignment(Pos.CENTER);
        Label generationLabel = new Label("GENERATION NUMBER:");
        generationLabel.setTextFill(Color.GRAY);
        generationValueLabel = new Label("1");
        generationValueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        generationValueLabel.setTextFill(Color.web("#b8c918"));
        genBox.getChildren().addAll(generationLabel, generationValueLabel);

        VBox logControlBox = new VBox(5);
        logControlBox.setAlignment(Pos.CENTER_LEFT);
        Label logLabel = new Label("LOG LEVEL:");
        logLabel.setTextFill(Color.GRAY);
        ComboBox<String> logLevelSelector = new ComboBox<>();
        logLevelSelector.setFocusTraversable(false);
        logLevelSelector.getItems().addAll("INFO", "DEBUG", "OFF");
        logLevelSelector.setValue("INFO");
        logLevelSelector.setStyle("-fx-background-color: #b8c918; -fx-text-color: white; -fx-border-color: #333333;");
        logLevelSelector.setOnAction(_ -> {
            String selectedLevel = logLevelSelector.getValue();
            ch.qos.logback.classic.LoggerContext context =
                    (ch.qos.logback.classic.LoggerContext) org.slf4j.LoggerFactory.getILoggerFactory();
            if ("OFF".equals(selectedLevel)) {
                context.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME).setLevel(ch.qos.logback.classic.Level.OFF);
            } else if ("DEBUG".equals(selectedLevel)) {
                context.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME).setLevel(ch.qos.logback.classic.Level.DEBUG);
            } else {
                context.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME).setLevel(ch.qos.logback.classic.Level.INFO);
            }
        });
        logControlBox.getChildren().addAll(logLabel, logLevelSelector);

        VBox wallControlBox = new VBox(5);
        wallControlBox.setAlignment(Pos.CENTER_LEFT);
        Label wallLabel = new Label("MOUSE MODE:");
        wallLabel.setTextFill(Color.GRAY);
        HBox wallControls = new HBox(10);
        wallControls.setAlignment(Pos.CENTER_LEFT);
        Button btnWall = new Button("Draw Walls");
        Button btnErase = new Button("Erase Walls");
        Button btnNone = new Button("Cursor");
        btnWall.setFocusTraversable(false);
        btnErase.setFocusTraversable(false);
        btnNone.setFocusTraversable(false);
        String btnStyle = "-fx-background-color: #222222; -fx-text-fill: white; -fx-border-color: #333333;";
        btnWall.setStyle(btnStyle);
        btnErase.setStyle(btnStyle);
        btnNone.setStyle("-fx-background-color: #b8c918; -fx-text-fill: black;");
        btnWall.setOnAction(_ -> { mouseMode = "WALL"; btnWall.setStyle("-fx-background-color: #b8c918; -fx-text-fill: black;"); btnErase.setStyle(btnStyle); btnNone.setStyle(btnStyle); });
        btnErase.setOnAction(_ -> { mouseMode = "ERASE"; btnErase.setStyle("-fx-background-color: #b8c918; -fx-text-fill: black;"); btnWall.setStyle(btnStyle); btnNone.setStyle(btnStyle); });
        btnNone.setOnAction(_ -> { mouseMode = "NONE"; btnNone.setStyle("-fx-background-color: #b8c918; -fx-text-fill: black;"); btnWall.setStyle(btnStyle); btnErase.setStyle(btnStyle); });
        wallControls.getChildren().addAll(btnNone, btnWall, btnErase);
        wallControlBox.getChildren().addAll(wallLabel, wallControls);

        VBox spawnerControlBox = new VBox(5);
        spawnerControlBox.setAlignment(Pos.CENTER_LEFT);
        Label spawnerLabel = new Label("QUICK SPAWN:");
        spawnerLabel.setTextFill(Color.GRAY);
        GridPane spawnerGrid = new GridPane();
        spawnerGrid.setHgap(8);
        spawnerGrid.setVgap(8);
        Button btnAddFood = new Button("+10 Food");
        Button btnAddPoison = new Button("+10 Poison");
        Button btnClearResources = new Button("Clear Map");
        btnAddFood.setFocusTraversable(false);
        btnAddPoison.setFocusTraversable(false);
        btnClearResources.setFocusTraversable(false);
        String spawnerBtnStyle = "-fx-background-color: #222222; -fx-text-fill: white; -fx-border-color: #333333; -fx-font-weight: bold;";
        btnAddFood.setStyle(spawnerBtnStyle);
        btnAddPoison.setStyle(spawnerBtnStyle);
        btnClearResources.setStyle("-fx-background-color: #aa0000; -fx-text-fill: white; -fx-font-weight: bold;");
        btnAddFood.setOnAction(_ -> {
            for (int i = 0; i < 10; i++) worldMap.spawnFood();
            log.info("Manually spawned 10 units of food.");
        });
        btnAddPoison.setOnAction(_ -> {
            for (int i = 0; i < 10; i++) worldMap.spawnPoison();
            log.info("Manually spawned 10 units of poison.");
        });
        btnClearResources.setOnAction(_ -> {
            worldMap.clearResources();
            log.warn("World map resources cleared by observer.");
        });
        spawnerGrid.add(btnAddFood, 0, 0);
        spawnerGrid.add(btnAddPoison, 1, 0);
        spawnerGrid.add(btnClearResources, 0, 1, 2, 1);
        spawnerControlBox.getChildren().addAll(spawnerLabel, spawnerGrid);

        VBox engineControlBox = new VBox(5);
        engineControlBox.setAlignment(Pos.CENTER_LEFT);
        Label engineLabel = new Label("RESET SYSTEM:");
        engineLabel.setTextFill(Color.GRAY);
        Button btnRestart = new Button("Restart");
        btnRestart.setFocusTraversable(false);
        btnRestart.setStyle("-fx-background-color: #b8c918; -fx-text-fill: black; -fx-font-weight: bold; -fx-pref-height: 60; -fx-pref-width: 90;");
        btnRestart.setOnAction(_ -> {
            speedLevel = 1;
            log.warn("Executing FULL RESET of the simulation environment.");
            worldMap.clearResources();
            for (int i = 0; i < 60; i++) worldMap.spawnFood();
            for (int i = 0; i < 60; i++) worldMap.spawnPoison();
            simulationEngine = new SimulationEngine(worldMap);
            allTimeMaxRecord = 0;
            log.info("Full reset complete. Generation 1 initialized.");
            updatePanels();
        });
        engineControlBox.getChildren().addAll(engineLabel, btnRestart);

        bottomPanel.getChildren().addAll(statsBox, survivorsWrapper, genBox, logControlBox, wallControlBox, spawnerControlBox, engineControlBox);

        BorderPane root = new BorderPane(canvas);
        root.setStyle("-fx-background-color: #121212; -fx-padding: 20;");
        root.setCenter(canvas);
        root.setRight(rightPanel);
        root.setBottom(bottomPanel);
        return root;
    }

    public void updatePanels() {
        stepsValueLabel.setText(String.valueOf(simulationEngine.getTotalSteps()));
        generationValueLabel.setText(String.valueOf(simulationEngine.getCurrentGeneration()));

        speedValueLabel.setText(switch (speedLevel) {
            case 0 -> "PAUSED (Freeze)";
            case 1 -> "1x (Real-time)";
            case 2 -> "10x (Fast)";
            case 3 -> "100x (Very Fast)";
            case 4 -> "1000x (Ultra Speed)";
            case 5 -> "10000x (Hyper Speed)";
            default -> "1x";
        });

        List<Integer> history = simulationEngine.getGenerationHistory();
        for (int i = 0; i < 10; i++) {
            if (i < history.size()) {
                int value = history.get(i);
                historyLabels[i].setText(String.format("%d", value));
                if (value > allTimeMaxRecord) allTimeMaxRecord = value;
            } else {
                historyLabels[i].setText("-");
            }
        }

        if (simulationEngine.getTotalSteps() > allTimeMaxRecord) {
            allTimeMaxRecord = simulationEngine.getTotalSteps();
        }
        recordValueLabel.setText(String.valueOf(allTimeMaxRecord));

        List<Bio> survivors = simulationEngine.getLastSurvivors();
        for (int i = 0; i < 8; i++) {
            if (i < survivors.size()) {
                Bio bot = survivors.get(i);
                survivorHealthLabels[i].setText(String.valueOf(bot.getHealth()));
                survivorGenLabels[i].setText("" + bot.getSurvivalCount());
                Color c = bot.getColor();
                String hexColor = String.format("#%02X%02X%02X",
                        (int) (c.getRed() * 255), (int) (c.getGreen() * 255), (int) (c.getBlue() * 255));
                survivorBoxes[i].setStyle("-fx-background-color: " + hexColor + "; -fx-border-color: white; -fx-border-width: 0.5; -fx-border-radius: 3; -fx-background-radius: 3;");
            } else {
                survivorHealthLabels[i].setText("-");
                survivorGenLabels[i].setText("-");
                survivorBoxes[i].setStyle("-fx-background-color: #222222; -fx-border-color: #333333; -fx-border-radius: 3; -fx-background-radius: 3;");
            }
        }
    }
}
