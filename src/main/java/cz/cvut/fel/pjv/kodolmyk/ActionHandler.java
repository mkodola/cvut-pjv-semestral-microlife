package cz.cvut.fel.pjv.kodolmyk;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
//handles individual bot behavior by parsing and executing genome instructions
public class ActionHandler {
    public static final int HEALTH_PLUS = 10;
    private final WorldMap worldMap;
    private static final Logger log = LoggerFactory.getLogger(ActionHandler.class);

    public ActionHandler(WorldMap worldMap) {
        this.worldMap = worldMap;
    }

    public void executeBotBehavior(Bio bot) {
        int executionCycles = 0;

        while (executionCycles < 10) {
            executionCycles++;
            int currentCommand = bot.getGenome().getCommand(bot.getInstructionPointer());

            if (currentCommand < 8) { // 0..7: Move action
                handleMove(bot, currentCommand);
                return;
            } else if (currentCommand < 16) { // 8..15: Grab/Transform action
                handleFire(bot, currentCommand - 8);
                return;
            } else if (currentCommand < 24) { // 16..23: Look around
                handleLook(bot, currentCommand - 16);
            } else if (currentCommand < 32) { // 24..31: Rotate direction
                handleRotate(bot, currentCommand - 24);
            } else { // 32..63: Unconditional jump
                bot.setInstructionPointer(bot.getInstructionPointer() + currentCommand);
            }
        }
        bot.setHealth(bot.getHealth() - 1);
    }

    private void handleMove(Bio bot, int relativeDirection) {
        Coordinates targetPos = getTargetCoordinates(bot, relativeDirection);
        CellType targetCell = worldMap.checkCell(targetPos);

        if (targetCell == CellType.EMPTY) {
            bot.setPosition(targetPos);
            bot.setHealth(bot.getHealth() - 1);
        } else if (targetCell == CellType.FOOD) {
            worldMap.setCell(targetPos, CellType.EMPTY);
            bot.setPosition(targetPos);
            bot.setHealth(bot.getHealth() + HEALTH_PLUS);
            worldMap.spawnFood();
        } else if (targetCell == CellType.POISON) {
            log.debug("Bot at {} died due to consuming poison.", bot.getPosition());
            bot.setHealth(0);
            worldMap.setCell(bot.getPosition(), CellType.POISON);
            return;
        } else {
            bot.setHealth(bot.getHealth() - 1);
        }
        bot.setInstructionPointer(bot.getInstructionPointer() + targetCell.ordinal() + 1);
    }

    private void handleFire(Bio bot, int relativeDirection) {
        Coordinates targetPos = getTargetCoordinates(bot, relativeDirection);
        CellType targetCell = worldMap.checkCell(targetPos);

        if (targetCell == CellType.FOOD) {
            worldMap.setCell(targetPos, CellType.EMPTY);
            bot.setHealth(bot.getHealth() + HEALTH_PLUS);
            worldMap.spawnFood();
        } else if (targetCell == CellType.POISON) {
            worldMap.setCell(targetPos, CellType.FOOD);
        }

        bot.setHealth(bot.getHealth() - 1);
        bot.setInstructionPointer(bot.getInstructionPointer() + targetCell.ordinal() + 1);
    }

    private void handleLook(Bio bot, int relativeDirection) {
        Coordinates targetPos = getTargetCoordinates(bot, relativeDirection);
        CellType targetCell = worldMap.checkCell(targetPos);
        bot.setInstructionPointer(bot.getInstructionPointer() + targetCell.ordinal() + 1);
    }

    private void handleRotate(Bio bot, int commandValue) {
        int currentDirIndex = bot.getDirection().ordinal();
        int newDirIndex = Math.floorMod(currentDirIndex + commandValue, 8);
        bot.setDirection(Direction.values()[newDirIndex]);
        bot.setInstructionPointer(bot.getInstructionPointer() + 1);
    }

    private Coordinates getTargetCoordinates(Bio bot, int relativeDirection) {
        int currentDirIndex = bot.getDirection().ordinal();
        int absoluteDirIndex = Math.floorMod(currentDirIndex + relativeDirection, 8);
        Direction targetDirection = Direction.values()[absoluteDirIndex];
        return bot.getPosition().add(targetDirection.getDx(), targetDirection.getDy());
    }
}