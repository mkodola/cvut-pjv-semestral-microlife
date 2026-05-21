package cz.cvut.fel.pjv.kodolmyk.engine;

import cz.cvut.fel.pjv.kodolmyk.entity.Bio;
import cz.cvut.fel.pjv.kodolmyk.entity.Genome;
import cz.cvut.fel.pjv.kodolmyk.world.CellType;
import cz.cvut.fel.pjv.kodolmyk.world.Coordinates;
import cz.cvut.fel.pjv.kodolmyk.world.WorldMap;

import java.util.ArrayList;
import java.util.List;

public class SimulationPersistence {

    private SimulationPersistence() {}

    public static SimulationSnapshot createSnapshot(List<Bio> bots, WorldMap worldMap, int generation, int totalSteps) {
        List<SimulationSnapshot.BotData> botDataList = bots.stream()
                .map(SimulationSnapshot.BotData::new)
                .toList();

        List<SimulationSnapshot.CellData> cellDataList = new ArrayList<>();
        for (int x = 0; x < worldMap.getWidth(); x++) {
            for (int y = 0; y < worldMap.getHeight(); y++) {
                CellType type = worldMap.checkCell(new Coordinates(x, y));
                if (type != CellType.EMPTY) {
                    cellDataList.add(new SimulationSnapshot.CellData(x, y, type));
                }
            }
        }
        return new SimulationSnapshot(generation, totalSteps, worldMap.getWidth(), worldMap.getHeight(), botDataList, cellDataList);
    }

    public static List<Bio> deserializeBots(List<SimulationSnapshot.BotData> botDataList) {
        List<Bio> bots = new ArrayList<>();
        for (SimulationSnapshot.BotData src : botDataList) {
            Bio bot = new Bio(new Coordinates(src.getX(), src.getY()));
            bot.setHealth(src.getHealth());
            bot.setDirection(src.getDirection());
            bot.setInstructionPointer(src.getInstructionPointer());
            bot.setMutated(src.isMutated());

            int[] savedInstructions = src.getInstructions();
            if (savedInstructions != null) {
                for (int i = 0; i < Genome.MIND_SIZE; i++) {
                    bot.getGenome().setCommand(i, savedInstructions[i]);
                }
            }

            final int savedSurvivalCount = src.getSurvivalCount();
            Bio finalizedBot = new Bio(bot.getPosition(), bot, false) {
                @Override public int getSurvivalCount() { return savedSurvivalCount; }
            };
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
