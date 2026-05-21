package cz.cvut.fel.pjv.kodolmyk.ui;

import cz.cvut.fel.pjv.kodolmyk.engine.SimulationEngine;
import cz.cvut.fel.pjv.kodolmyk.engine.SimulationSnapshot;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.function.Supplier;

/**
 * Handles JSON save and load operations for the simulation state.
 */
public class SimulationFileHandler {

    private static final Logger log = LoggerFactory.getLogger(SimulationFileHandler.class);

    private final Supplier<SimulationEngine> engineSupplier;
    private final Runnable onStateLoaded;
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Creates a file handler that reads the active engine on demand.
     *
     * @param engineSupplier provides the current engine instance at call time
     * @param onStateLoaded callback invoked after a successful load to refresh the UI
     */
    public SimulationFileHandler(Supplier<SimulationEngine> engineSupplier, Runnable onStateLoaded) {
        this.engineSupplier = engineSupplier;
        this.onStateLoaded = onStateLoaded;
    }

    /**
     * Opens a save dialog and writes the current simulation state to a JSON file.
     * @param window the owner window used to position the dialog
     */
    public void saveToFile(Window window) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Save Simulation State");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON Files (*.json)", "*.json"));
        fc.setInitialDirectory(new File(System.getProperty("user.dir")));
        File file = fc.showSaveDialog(window);
        if (file != null) {
            try {
                SimulationSnapshot snapshot = engineSupplier.get().createSnapshot();
                mapper.writerWithDefaultPrettyPrinter().writeValue(file, snapshot);
                log.info("Simulation successfully saved to text stream at: {}", file.getName());
            } catch (Exception ex) {
                log.error("Failed to compile JSON structured state data.", ex);
            }
        }
    }

    /**
     * Opens a load dialog and restores the simulation state from a chosen JSON file.
     * @param window the owner window used to position the dialog
     */
    public void loadFromFile(Window window) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Load Simulation State");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON Files (*.json)", "*.json"));
        fc.setInitialDirectory(new File(System.getProperty("user.dir")));
        File file = fc.showOpenDialog(window);
        if (file != null) {
            try {
                SimulationSnapshot snapshot = mapper.readValue(file, SimulationSnapshot.class);
                engineSupplier.get().loadSnapshot(snapshot);
                log.info("Simulation state restored from file: {}", file.getName());
                onStateLoaded.run();
            } catch (Exception ex) {
                log.error("Failed to parse file records into valid snapshot instances.", ex);
            }
        }
    }
}
