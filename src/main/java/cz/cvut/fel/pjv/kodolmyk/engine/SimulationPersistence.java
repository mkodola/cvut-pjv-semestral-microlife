package cz.cvut.fel.pjv.kodolmyk.engine;

import cz.cvut.fel.pjv.kodolmyk.entity.Bio;
import cz.cvut.fel.pjv.kodolmyk.entity.Genome;
import cz.cvut.fel.pjv.kodolmyk.world.CellType;
import cz.cvut.fel.pjv.kodolmyk.world.Coordinates;
import cz.cvut.fel.pjv.kodolmyk.world.WorldMap;

import java.util.ArrayList;
import java.util.List;

/**
 * Utility class that converts between live simulation objects and serializable snapshot structures.
 * All methods are static; this class is not meant to be instantiated.
 */
public class SimulationPersistence {

    private SimulationPersistence() {}

    /**
     * Builds from the current simulation state.
     *
     * @param bots the active bot list to serialize
     * @param worldMap the grid scanned for non-empty cells
     * @param generation the current generation number
     * @param totalSteps the step count within the current generation
     * @return a fully populated snapshot ready for JSON serialization
     */
    public static SimulationSnapshot createSnapshot(final List<Bio> bots, final WorldMap worldMap, final int generation, final int totalSteps, final List<Integer> generationHistory, final int allTimeRecord) {
        final List<SimulationSnapshot.BotData> botDataList = bots.stream()
                .map(SimulationSnapshot.BotData::new)
                .toList();

        final List<SimulationSnapshot.CellData> cellDataList = new ArrayList<>();
        for (int x = 0; x < worldMap.getWidth(); x++) {
            for (int y = 0; y < worldMap.getHeight(); y++) {
                final CellType type = worldMap.checkCell(new Coordinates(x, y));
                // Skip empty cells — they are the default and do not need to be stored
                if (type != CellType.EMPTY) {
                    cellDataList.add(new SimulationSnapshot.CellData(x, y, type));
                }
            }
        }
        return new SimulationSnapshot(generation, totalSteps, worldMap.getWidth(), worldMap.getHeight(), botDataList, cellDataList, generationHistory, allTimeRecord);
    }

    /**
     * Reconstructs a list of live objects from serialized bot data.
     *
     * @param botDataList the list of serialized bot records from a snapshot
     * @return a list of fully restored Bio instances with all state applied
     */
    public static List<Bio> deserializeBots(final List<SimulationSnapshot.BotData> botDataList) {
        final List<Bio> bots = new ArrayList<>();
        for (final SimulationSnapshot.BotData src : botDataList) {
            final Bio bot = new Bio(new Coordinates(src.getX(), src.getY()));
            bot.setHealth(src.getHealth());
            bot.setDirection(src.getDirection());
            bot.setInstructionPointer(src.getInstructionPointer());
            bot.setMutated(src.isMutated());

            final int[] savedInstructions = src.getInstructions();
            if (savedInstructions != null) {
                for (int i = 0; i < Genome.MIND_SIZE; i++) {
                    bot.getGenome().setCommand(i, savedInstructions[i]);
                }
            }

            final int savedSurvivalCount = src.getSurvivalCount();
            // Override getSurvivalCount() in an anonymous subclass to restore the saved value
            // since Bio.survivalCount is final and cannot be written after construction
            final Bio finalizedBot = new Bio(bot.getPosition(), bot, false) {
                @Override public int getSurvivalCount() { return savedSurvivalCount; }
            };
            // Copy all mutable state from the temporary bot into the finalized instance
            for (int i = 0; i < Genome.MIND_SIZE; i++) {
                finalizedBot.getGenome().setCommand(i, bot.getGenome().getCommand(i));
            }
            finalizedBot.setHealth(bot.getHealth());
            finalizedBot.setDirection(bot.getDirection());
            finalizedBot.setInstructionPointer(bot.getInstructionPointer());
            finalizedBot.setMutated(bot.isMutated());

            bots.add(finalizedBot);
        }
        return bots;
    }
}
