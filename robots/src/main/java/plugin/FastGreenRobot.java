package plugin;

import model.Robot;
import model.SpaceObject;
import java.awt.*;
import java.util.List;

public class FastGreenRobot implements RobotPlugin {
    @Override
    public String getRobotName() { return "Зеленый Голыш"; }

    @Override
    public void executeMovementLogic(Robot robot, List<SpaceObject> spaceObjects) {
        // Альтернативное поведение (например, едет быстрее или по зигзагу)
        robot.positionX += Math.cos(robot.direction) * 2.5;
        robot.positionY += Math.sin(robot.direction) * 2.5;
    }

    @Override
    public void drawRobot(Graphics2D g2d, int x, int y, double direction) {
        // Альтернативная визуализация: зеленый квадрат вместо розового овала
        g2d.setColor(Color.GREEN);
        g2d.fillRect(x - 15, y - 15, 30, 30);
        g2d.setColor(Color.BLACK);
        g2d.drawRect(x - 15, y - 15, 30, 30);
    }
}