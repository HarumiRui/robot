package plugin;

import java.awt.Graphics2D;
import java.util.List;
import model.Robot;
import model.SpaceObject;
import logic.MovementController;
import view.GameRenderer;
import utils.MathHelper;

public class DefaultRobotPlugin implements RobotPlugin {
    private final MovementController movementController = new MovementController();
    private final GameRenderer gameRenderer = new GameRenderer();

    @Override
    public String getRobotName() {
        return "Оригинальный робот (Розовый овал)";
    }

    @Override
    public void executeMovementLogic(Robot robot, List<SpaceObject> spaceObjects) {
        // Вызываем вашу стандартную логику объезда астероидов
        movementController.executeMovementLogic(robot, spaceObjects);
    }

    @Override
    public void drawRobot(Graphics2D g2d, int x, int y, double direction) {
        // Вызываем вашу стандартную отрисовку розового робота с глазами
        gameRenderer.drawRobot(g2d, x, y, direction);
    }
}