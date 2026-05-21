package cz.cvut.fel.pjv.kodolmyk.engine;

import cz.cvut.fel.pjv.kodolmyk.entity.Bio;
import cz.cvut.fel.pjv.kodolmyk.entity.Direction;
import cz.cvut.fel.pjv.kodolmyk.world.CellType;
import cz.cvut.fel.pjv.kodolmyk.world.Coordinates;
import cz.cvut.fel.pjv.kodolmyk.world.WorldMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Executes genome-driven behavior for individual bots each simulation tick.
 * Instruction ranges determine the action type:
 * 0-7 = move, 8-15 = grab/transform, 16-23 = look, 24-31 = rotate, 32-63 = unconditional jump.
 */
public class ActionHandler {
    public static final int HEALTH_PLUS = 10;
    private static final int MAX_INSTRUCTION_CYCLES = 10;
    private static final Logger log = LoggerFactory.getLogger(ActionHandler.class);
    private final WorldMap worldMap;

    /**
     * Creates an ActionHandler bound to the given world map.
     *
     * @param worldMap the grid used for all cell lookups and modifications during bot behavior
     */
    public ActionHandler(final WorldMap worldMap) {
        this.worldMap = worldMap;
    }

    /**
     * Runs one behavioral step for the given bot by reading and executing its genome instructions.
     *
     * @param bot the bot whose genome is executed this tick
     */
    public void executeBotBehavior(final Bio bot) {
        int executionCycles = 0;
        while (executionCycles < MAX_INSTRUCTION_CYCLES) {
            executionCycles++;
            final int currentCommand = bot.getGenome().getCommand(bot.getInstructionPointer());
            if (currentCommand < 8) {
                handleMove(bot, currentCommand);
                return;
            } else if (currentCommand < 16) {
                handleFire(bot, currentCommand - 8);
                return;
            } else if (currentCommand < 24) {
                handleLook(bot, currentCommand - 16);
            } else if (currentCommand < 32) {
                handleRotate(bot, currentCommand - 24);
            } else {
                // Jump: advance IP by the command value itself to allow long-range genome branching
                bot.setInstructionPointer(bot.getInstructionPointer() + currentCommand);
            }
        }
        bot.setHealth(bot.getHealth() - 1);
    }

    private void handleMove(final Bio bot, final int relativeDirection) {
        final Coordinates targetPos = getTargetCoordinates(bot, relativeDirection);
        final CellType targetCell = worldMap.checkCell(targetPos);
        if (targetCell == CellType.EMPTY) {
            bot.setPosition(targetPos);
            bot.setHealth(bot.getHealth() - 1);
        } else if (targetCell == CellType.FOOD) {
            worldMap.setCell(targetPos, CellType.EMPTY);
            bot.setPosition(targetPos);
            bot.setHealth(bot.getHealth() + HEALTH_PLUS);
            worldMap.spawnFood(); // replenish so food density stays roughly constant over time
        } else if (targetCell == CellType.POISON) {
            log.debug("Bot at {} died due to consuming poison.", bot.getPosition());
            bot.setHealth(0);
            // Leave poison at the current cell to mark the death site and block the space
            worldMap.setCell(bot.getPosition(), CellType.POISON);
            return;
        } else {
            bot.setHealth(bot.getHealth() - 1);
        }
        // Advance IP by cell ordinal + 1 so bots can evolve different reactions per cell type
        bot.setInstructionPointer(bot.getInstructionPointer() + targetCell.ordinal() + 1);
    }

    private void handleFire(final Bio bot, final int relativeDirection) {
        final Coordinates targetPos = getTargetCoordinates(bot, relativeDirection);
        final CellType targetCell = worldMap.checkCell(targetPos);
        if (targetCell == CellType.FOOD) {
            worldMap.setCell(targetPos, CellType.EMPTY);
            bot.setHealth(bot.getHealth() + HEALTH_PLUS);
            worldMap.spawnFood();
        } else if (targetCell == CellType.POISON) {
            // Transmute poison into food — an advanced survival strategy bots can evolve
            worldMap.setCell(targetPos, CellType.FOOD);
        }
        bot.setHealth(bot.getHealth() - 1);
        bot.setInstructionPointer(bot.getInstructionPointer() + targetCell.ordinal() + 1);
    }

    private void handleLook(final Bio bot, final int relativeDirection) {
        final Coordinates targetPos = getTargetCoordinates(bot, relativeDirection);
        final CellType targetCell = worldMap.checkCell(targetPos);
        // Looking costs nothing but shifts IP based on what is seen, enabling perception-based branching
        bot.setInstructionPointer(bot.getInstructionPointer() + targetCell.ordinal() + 1);
    }

    private void handleRotate(final Bio bot, final int commandValue) {
        final int newDirIndex = Math.floorMod(bot.getDirection().ordinal() + commandValue, 8);
        bot.setDirection(Direction.values()[newDirIndex]);
        bot.setInstructionPointer(bot.getInstructionPointer() + 1);
    }

    private Coordinates getTargetCoordinates(final Bio bot, final int relativeDirection) {
        // Combine the bot's absolute facing with the instruction's relative offset
        final int absoluteDirIndex = Math.floorMod(bot.getDirection().ordinal() + relativeDirection, 8);
        final Direction targetDirection = Direction.values()[absoluteDirIndex];
        return bot.getPosition().add(targetDirection.getDx(), targetDirection.getDy());
    }
}
