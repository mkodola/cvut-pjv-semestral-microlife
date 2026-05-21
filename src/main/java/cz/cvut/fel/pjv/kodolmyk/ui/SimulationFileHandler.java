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

public class SimulationFileHandler {

    private static final Logger log = LoggerFactory.getLogger(SimulationFileHandler.class);

    private final Supplier<SimulationEngine> engineSupplier;
    private final Runnable onStateLoaded;
    private final ObjectMapper mapper = new ObjectMapper();

    public SimulationFileHandler(Supplier<SimulationEngine> engineSupplier, Runnable onStateLoaded) {
        this.engineSupplier = engineSupplier;
        this.onStateLoaded = onStateLoaded;
    }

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
