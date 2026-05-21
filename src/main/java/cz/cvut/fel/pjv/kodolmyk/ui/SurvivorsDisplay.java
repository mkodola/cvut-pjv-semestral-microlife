package cz.cvut.fel.pjv.kodolmyk.ui;

import cz.cvut.fel.pjv.kodolmyk.entity.Bio;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

/**
 * Displays a row of up to 8 colored boxes representing the survivors of the last completed generation.
 */
public class SurvivorsDisplay {

    private static final String EMPTY_STYLE =
            "-fx-background-color: #222222; -fx-border-color: #333333; -fx-border-radius: 3; -fx-background-radius: 3;";
    private static final String ALIVE_BOX_STYLE =
            "-fx-background-color: %s; -fx-border-color: white; -fx-border-width: 0.5; -fx-border-radius: 3; -fx-background-radius: 3;";

    private static final int SURVIVOR_SLOT_COUNT = 8;
    private static final int SURVIVOR_BOX_WIDTH = 45;
    private static final int SURVIVOR_BOX_HEIGHT = 55;
    private static final int TITLE_FONT_SIZE = 12;
    private static final int HEALTH_FONT_SIZE = 14;
    private static final int GEN_FONT_SIZE = 11;

    private final VBox[] survivorBoxes = new VBox[8];
    private final Label[] healthLabels = new Label[8];
    private final Label[] genLabels = new Label[8];

    /**
     * Constructs the survivors wrapper and initializes all box and label references.
     *
     * @return the built VBox containing the title and the row of 8 survivor boxes
     */
    public VBox build() {
        final VBox wrapper = new VBox(8);
        wrapper.setAlignment(Pos.CENTER);
        final Label title = new Label("SURVIVORS IN LATEST ITERATION:");
        title.setTextFill(Color.web("#999999"));
        title.setFont(Font.font("Arial", FontWeight.BOLD, TITLE_FONT_SIZE));
        final HBox row = new HBox(8);
        for (int i = 0; i < SURVIVOR_SLOT_COUNT; i++) {
            survivorBoxes[i] = new VBox(2);
            survivorBoxes[i].setPrefSize(SURVIVOR_BOX_WIDTH, SURVIVOR_BOX_HEIGHT);
            survivorBoxes[i].setAlignment(Pos.CENTER);
            survivorBoxes[i].setStyle(EMPTY_STYLE);
            healthLabels[i] = new Label("-");
            healthLabels[i].setFont(Font.font("Arial", FontWeight.BOLD, HEALTH_FONT_SIZE));
            healthLabels[i].setTextFill(Color.WHITE);
            genLabels[i] = new Label("-");
            genLabels[i].setFont(Font.font("Arial", FontWeight.NORMAL, GEN_FONT_SIZE));
            genLabels[i].setTextFill(Color.web("#BBBBBB"));
            survivorBoxes[i].getChildren().addAll(healthLabels[i], genLabels[i]);
            row.getChildren().add(survivorBoxes[i]);
        }
        wrapper.getChildren().addAll(title, row);
        return wrapper;
    }

    /**
     * Refreshes all 8 boxes to reflect the given survivor list.
     * Filled slots show health, survival count, and the bot's color; empty slots revert to the default style.
     *
     * @param survivors the list of surviving bots from the last completed generation
     */
    public void update(final List<Bio> survivors) {
        for (int i = 0; i < SURVIVOR_SLOT_COUNT; i++) {
            if (i < survivors.size()) {
                final Bio bot = survivors.get(i);
                healthLabels[i].setText(String.valueOf(bot.getHealth()));
                genLabels[i].setText(String.valueOf(bot.getSurvivalCount()));
                // Convert JavaFX Color float components to a CSS hex string and inject into the style template
                final Color c = bot.getColor();
                survivorBoxes[i].setStyle(String.format(ALIVE_BOX_STYLE,
                        String.format("#%02X%02X%02X",
                                (int)(c.getRed()*255), (int)(c.getGreen()*255), (int)(c.getBlue()*255))));
            } else {
                healthLabels[i].setText("-");
                genLabels[i].setText("-");
                survivorBoxes[i].setStyle(EMPTY_STYLE);
            }
        }
    }
}
