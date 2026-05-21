package cz.cvut.fel.pjv.kodolmyk.ui;

import cz.cvut.fel.pjv.kodolmyk.world.WorldMap;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Provides quick-spawn buttons that let the observer manually add food or poison to the map,
 * or clear all resources, without waiting for the simulation's automatic replenishment.
 */
public class SpawnerControl {

    private static final Logger log = LoggerFactory.getLogger(SpawnerControl.class);
    private static final String BTN_STYLE =
            "-fx-background-color: #222222; -fx-text-fill: white; -fx-border-color: #333333; -fx-font-weight: bold;";
    private static final String CLEAR_BTN_STYLE =
            "-fx-background-color: #aa0000; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final int QUICK_SPAWN_AMOUNT = 10;
    private static final int GRID_GAP = 8;

    private final WorldMap worldMap;

    /**
     * Creates the spawner control bound to the given world map.
     *
     * @param worldMap the grid on which resources are spawned or cleared
     */
    public SpawnerControl(final WorldMap worldMap) {
        this.worldMap = worldMap;
    }

    /**
     * Constructs and returns the spawner VBox with all three action buttons wired to the map.
     *
     * @return the built VBox ready to be added to the bottom panel
     */
    public VBox build() {
        final VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER_LEFT);
        final Label label = new Label("QUICK SPAWN:");
        label.setTextFill(Color.GRAY);
        final Button btnAddFood = new Button("+10 Food");
        final Button btnAddPoison = new Button("+10 Poison");
        final Button btnClearResources = new Button("Clear Map");
        btnAddFood.setFocusTraversable(false);
        btnAddPoison.setFocusTraversable(false);
        btnClearResources.setFocusTraversable(false);
        btnAddFood.setStyle(BTN_STYLE);
        btnAddPoison.setStyle(BTN_STYLE);
        btnClearResources.setStyle(CLEAR_BTN_STYLE);
        btnAddFood.setOnAction(_ -> { for (int i = 0; i < QUICK_SPAWN_AMOUNT; i++) worldMap.spawnFood(); log.info("Manually spawned 10 units of food."); });
        btnAddPoison.setOnAction(_ -> { for (int i = 0; i < QUICK_SPAWN_AMOUNT; i++) worldMap.spawnPoison(); log.info("Manually spawned 10 units of poison."); });
        btnClearResources.setOnAction(_ -> { worldMap.clearResources(); log.warn("World map resources cleared by observer."); });
        final GridPane grid = new GridPane();
        grid.setHgap(GRID_GAP);
        grid.setVgap(GRID_GAP);
        grid.add(btnAddFood, 0, 0);
        grid.add(btnAddPoison, 1, 0);
        // Clear Map spans both columns so it is visually distinct from the spawn buttons
        grid.add(btnClearResources, 0, 1, 2, 1);
        box.getChildren().addAll(label, grid);
        return box;
    }
}
