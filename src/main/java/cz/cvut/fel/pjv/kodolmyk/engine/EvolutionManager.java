package cz.cvut.fel.pjv.kodolmyk.engine;

import cz.cvut.fel.pjv.kodolmyk.entity.Bio;
import cz.cvut.fel.pjv.kodolmyk.entity.Genome;
import cz.cvut.fel.pjv.kodolmyk.world.CellType;
import cz.cvut.fel.pjv.kodolmyk.world.Coordinates;
import cz.cvut.fel.pjv.kodolmyk.world.WorldMap;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Implements natural selection and reproduction between generations.
 */
public class EvolutionManager {
    public static final int MAX_BIOS_COUNT = 64;
    public static final int END_BIOS_LIVE = 8;
    public static final int MUTANT_COUNT = 2;
    // Remaining offspring slots after the refreshed parent and mutants are accounted for
    public static final int CHILDREN_PER_SURVIVOR = (MAX_BIOS_COUNT / END_BIOS_LIVE) - MUTANT_COUNT - 1;

    private final WorldMap worldMap;
    private final Random random = new Random();

    /**
     * Creates an EvolutionManager that uses the given map for placing new bots after each generation.
     *
     * @param worldMap the simulation grid used to find valid empty spawn positions
     */
    public EvolutionManager(final WorldMap worldMap) {
        this.worldMap = worldMap;
    }

    /**
     * Produces the next generation of bots from the survivors of the current generation.
     *
     * @param currentBots the full bot list from the just-ended generation
     * @return the new generation ready to simulate, or an empty list on extinction
     */
    public List<Bio> breedNextGeneration(final List<Bio> currentBots) {
        final List<Bio> survivors = currentBots.stream()
                .filter(b -> b.getHealth() > 0)
                .limit(END_BIOS_LIVE)
                .toList();

        final List<Bio> nextGenerationBots = new ArrayList<>();
        if (survivors.isEmpty()) return nextGenerationBots;

        for (final Bio parent : survivors) {
            // Bio.survivalCount is final, so we use an anonymous subclass to increment it
            // without modifying the original parent object
            final Bio upgradedParent = new Bio(parent.getPosition()) {
                @Override public int getSurvivalCount() { return parent.getSurvivalCount() + 1; }
                @Override public Genome getGenome() { return parent.getGenome(); }
                @Override public boolean isMutated() { return parent.isMutated(); }
            };
            final Bio refreshedParent = new Bio(parent.getPosition(), upgradedParent, false);
            refreshedParent.setMutated(parent.isMutated());
            nextGenerationBots.add(refreshedParent);

            for (int i = 0; i < CHILDREN_PER_SURVIVOR; i++) {
                nextGenerationBots.add(new Bio(parent.getPosition(), upgradedParent, false));
            }
            for (int i = 0; i < MUTANT_COUNT; i++) {
                nextGenerationBots.add(new Bio(parent.getPosition(), parent, true));
            }
        }

        // Scatter every new bot to a random empty cell so starting position confers no advantage
        final List<Bio> finalizedBots = new ArrayList<>();
        for (final Bio newBot : nextGenerationBots) {
            boolean placed = false;
            while (!placed) {
                final int x = random.nextInt(worldMap.getWidth());
                final int y = random.nextInt(worldMap.getHeight());
                final Coordinates pos = new Coordinates(x, y);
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
