package cz.cvut.fel.pjv.kodolmyk;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// manages natural selection, parent cloning, and mutant breeding
public class EvolutionManager {
    public static final int MAX_BIOS_COUNT = 64;
    public static final int END_BIOS_LIVE = 8;
    public static final int MUTANT_COUNT = 2;
    public static final int CHILDREN_PER_SURVIVOR = (MAX_BIOS_COUNT / END_BIOS_LIVE) - MUTANT_COUNT - 1;

    private final WorldMap worldMap;
    private final Random random = new Random();

    public EvolutionManager(WorldMap worldMap) {
        this.worldMap = worldMap;
    }

    public List<Bio> breedNextGeneration(List<Bio> currentBots) {
        List<Bio> survivors = currentBots.stream()
                .filter(b -> b.getHealth() > 0)
                .limit(END_BIOS_LIVE)
                .toList();

        List<Bio> nextGenerationBots = new ArrayList<>();
        if (survivors.isEmpty()) {
            return nextGenerationBots;
        }

        for (Bio parent : survivors) {
            Bio upgradedParent = new Bio(parent.getPosition()) {
                @Override
                public int getSurvivalCount() {
                    return parent.getSurvivalCount() + 1;
                }
                @Override
                public Genome getGenome() {
                    return parent.getGenome();
                }
                @Override
                public boolean isMutated() {
                    return parent.isMutated();
                }
            };
            Bio refreshedParent = new Bio(parent.getPosition(), upgradedParent, false);
            refreshedParent.setMutated(parent.isMutated());
            nextGenerationBots.add(refreshedParent);

            //clone identical children
            for (int i = 0; i < CHILDREN_PER_SURVIVOR; i++) {
                nextGenerationBots.add(new Bio(parent.getPosition(), upgradedParent, false));
            }

            //spawn mutants
            for (int i = 0; i < MUTANT_COUNT; i++) {
                nextGenerationBots.add(new Bio(parent.getPosition(), parent, true));
            }
        }

        //relocate all new bots onto empty random cells
        List<Bio> finalizedBots = new ArrayList<>();
        for (Bio newBot : nextGenerationBots) {
            boolean placed = false;
            while (!placed) {
                int x = random.nextInt(worldMap.getWidth());
                int y = random.nextInt(worldMap.getHeight());
                Coordinates pos = new Coordinates(x, y);
                if (worldMap.checkCell(pos) == CellType.EMPTY) {
                    newBot.setPosition(pos);
                    finalizedBots.add(newBot);
                    placed = true;
                }
            }
        }

        return finalizedBots;
    }
}