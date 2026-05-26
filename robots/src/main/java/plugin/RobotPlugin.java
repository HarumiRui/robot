package plugin;

import java.awt.Graphics2D;
import java.util.List;
import model.Robot;
import model.SpaceObject;

public interface RobotPlugin {
    // Название робота для отображения в меню или логах
    String getRobotName();

    // Характеристики и поведение (управление координатами робота)
    void executeMovementLogic(Robot robot, List<SpaceObject> spaceObjects);

    // Особенности визуализации (цвет, форма и т.д.)
    void drawRobot(Graphics2D g2d, int x, int y, double direction);
}