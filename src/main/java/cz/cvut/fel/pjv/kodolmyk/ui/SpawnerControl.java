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

public class SpawnerControl {

    private static final Logger log = LoggerFactory.getLogger(SpawnerControl.class);
    private static final String BTN_STYLE = "-fx-background-color: #222222; -fx-text-fill: white; -fx-border-color: #333333; -fx-font-weight: bold;";

    private final WorldMap worldMap;

    public SpawnerControl(WorldMap worldMap) {
        this.worldMap = worldMap;
    }

    public VBox build() {
        VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER_LEFT);
        Label label = new Label("QUICK SPAWN:");
        label.setTextFill(Color.GRAY);
        Button btnAddFood = new Button("+10 Food");
        Button btnAddPoison = new Button("+10 Poison");
        Button btnClearResources = new Button("Clear Map");
        btnAddFood.setFocusTraversable(false);
        btnAddPoison.setFocusTraversable(false);
        btnClearResources.setFocusTraversable(false);
        btnAddFood.setStyle(BTN_STYLE);
        btnAddPoison.setStyle(BTN_STYLE);
        btnClearResources.setStyle("-fx-background-color: #aa0000; -fx-text-fill: white; -fx-font-weight: bold;");
        btnAddFood.setOnAction(_ -> { for (int i = 0; i < 10; i++) worldMap.spawnFood(); log.info("Manually spawned 10 units of food."); });
        btnAddPoison.setOnAction(_ -> { for (int i = 0; i < 10; i++) worldMap.spawnPoison(); log.info("Manually spawned 10 units of poison."); });
        btnClearResources.setOnAction(_ -> { worldMap.clearResources(); log.warn("World map resources cleared by observer."); });
        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.add(btnAddFood, 0, 0);
        grid.add(btnAddPoison, 1, 0);
        grid.add(btnClearResources, 0, 1, 2, 1);
        box.getChildren().addAll(label, grid);
        return box;
    }
}
