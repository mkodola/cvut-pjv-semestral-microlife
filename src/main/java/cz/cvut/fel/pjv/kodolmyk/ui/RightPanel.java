package cz.cvut.fel.pjv.kodolmyk.ui;

import cz.cvut.fel.pjv.kodolmyk.engine.SimulationEngine;
import javafx.geometry.Insets;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;
import java.util.function.Supplier;

/**
 * Builds and manages the right sidebar panel showing the last 10 generation step counts,
 * the all-time step record, and Save/Load State buttons.
 */
public class RightPanel {

    private final Canvas canvas;
    private final SimulationFileHandler fileHandler;

    private final Label[] historyLabels = new Label[10];
    private Label recordValueLabel;
    private int allTimeMaxRecord = 0;

    private static final String PANEL_STYLE =
            "-fx-background-color: #141414; -fx-border-color: #2A2A2A; -fx-border-width: 0 0 0 1;";
    private static final String FILE_BTN_STYLE =
            "-fx-background-color: #222222; -fx-text-fill: white; -fx-border-color: #333333; -fx-font-weight: bold;";

    private static final int HISTORY_SIZE = 10;
    private static final int PANEL_WIDTH = 260;
    private static final int SECTION_TITLE_FONT_SIZE = 13;
    private static final int HISTORY_LABEL_FONT_SIZE = 18;
    private static final int RECORD_FONT_SIZE = 20;

    /**
     * Creates the right panel and its file handler.
     *
     * @param canvas used to resolve the window reference for file dialogs
     * @param engineSupplier provides the current engine to the file handler at save/load time
     * @param onStateLoaded callback invoked after a successful load to refresh all panels
     */
    public RightPanel(final Canvas canvas, final Supplier<SimulationEngine> engineSupplier, final Runnable onStateLoaded) {
        this.canvas = canvas;
        this.fileHandler = new SimulationFileHandler(engineSupplier, onStateLoaded);
    }

    /**
     * Constructs and returns the panel VBox, initializing all label references used during updates.
     *
     * @return the fully built VBox ready to be added to the scene
     */
    public VBox build() {
        final VBox panel = new VBox(10);
        panel.setPrefWidth(PANEL_WIDTH);
        panel.setPadding(new Insets(15));
        panel.setStyle(PANEL_STYLE);
        panel.getChildren().add(buildHistorySection());
        panel.getChildren().add(buildRecordSection());
        panel.getChildren().addAll(buildSaveButton(), buildLoadButton());
        return panel;
    }

    private VBox buildHistorySection() {
        final Label title = new Label("LATEST ITERATIONS:");
        title.setFont(Font.font("Arial", FontWeight.BOLD, SECTION_TITLE_FONT_SIZE));
        title.setTextFill(Color.web("#999999"));
        final VBox container = new VBox(5);
        for (int i = 0; i < HISTORY_SIZE; i++) {
            historyLabels[i] = new Label("-");
            historyLabels[i].setFont(Font.font("Arial", FontWeight.BOLD, HISTORY_LABEL_FONT_SIZE));
            historyLabels[i].setTextFill(Color.web("#b8c918"));
            container.getChildren().add(historyLabels[i]);
        }
        final VBox section = new VBox(5);
        section.getChildren().addAll(title, container);
        return section;
    }

    private VBox buildRecordSection() {
        final VBox box = new VBox(5);
        box.setPadding(new Insets(20, 0, 0, 0));
        final Label title = new Label("ALL-TIME RECORD:");
        title.setFont(Font.font("Arial", FontWeight.BOLD, SECTION_TITLE_FONT_SIZE));
        title.setTextFill(Color.web("#999999"));
        recordValueLabel = new Label("0");
        recordValueLabel.setFont(Font.font("Arial", FontWeight.BOLD, RECORD_FONT_SIZE));
        recordValueLabel.setTextFill(Color.web("#b8c918"));
        box.getChildren().addAll(title, recordValueLabel);
        return box;
    }

    private Button buildSaveButton() {
        final Button btn = new Button("Save State");
        btn.setFocusTraversable(false);
        btn.setStyle(FILE_BTN_STYLE);
        btn.setOnAction(_ -> fileHandler.saveToFile(canvas.getScene().getWindow()));
        return btn;
    }

    private Button buildLoadButton() {
        final Button btn = new Button("Load State");
        btn.setFocusTraversable(false);
        btn.setStyle(FILE_BTN_STYLE);
        btn.setOnAction(_ -> fileHandler.loadFromFile(canvas.getScene().getWindow()));
        return btn;
    }

    /**
     * Refreshes the history labels and updates the all-time record if a new high is found.
     *
     * @param engine the current engine used to read generation history and total steps
     */
    public void update(final SimulationEngine engine) {
        final List<Integer> history = engine.getGenerationHistory();
        for (int i = 0; i < HISTORY_SIZE; i++) {
            if (i < history.size()) {
                final int value = history.get(i);
                historyLabels[i].setText(String.valueOf(value));
                // Track the record across all generations seen since launch
                if (value > allTimeMaxRecord) allTimeMaxRecord = value;
            } else {
                historyLabels[i].setText("-");
            }
        }
        if (engine.getTotalSteps() > allTimeMaxRecord) allTimeMaxRecord = engine.getTotalSteps();
        recordValueLabel.setText(String.valueOf(allTimeMaxRecord));
    }

    /**
     * Resets the all-time record to zero and clears the record label.
     * Called when the simulation is fully restarted.
     */
    public void resetRecord() {
        allTimeMaxRecord = 0;
        recordValueLabel.setText("0");
    }
}
