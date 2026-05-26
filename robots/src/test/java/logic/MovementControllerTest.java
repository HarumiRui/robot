package logic;

import model.Robot;
import model.SpaceObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MovementControllerTest {

    private MovementController controller;
    private Robot robot;


    @BeforeEach
    void setUp() {
        controller = new MovementController();
        robot = new Robot();
        // Устанавливаем начальные предсказуемые значения
        robot.positionX = 0.0;
        robot.positionY = 0.0;
        robot.direction = 0.0; // Смотрит вправо (по оси X)
    }

    @Test
    void testCargoCollidesWithEachOther_ShouldExplode() {
        // Для этого теста переместим робота в центр, как было задумано
        robot.positionX = 400;
        robot.positionY = 300;

        SpaceObject res1 = new SpaceObject(0, 0, 15, SpaceObject.Type.RESOURCE);
        SpaceObject res2 = new SpaceObject(0, 0, 15, SpaceObject.Type.RESOURCE);

        // Координаты грузов перекрываются
        robot.towedCargoList.add(new Robot.TowedItem(res1, 380, 300));
        robot.towedCargoList.add(new Robot.TowedItem(res2, 385, 300)); // Очень близко к первому

        controller.moveRobot(robot, 1.0, 0.0, 1.0);

        assertTrue(robot.isExploded, "Робот должен взорваться, если зеленые бриллианты столкнулись друг с другом");
    }

    @Test
    void testMovementUpdatesPosition() {
        robot.positionX = 400;
        robot.positionY = 300;
        double initialX = robot.positionX;

        // Движение прямо (angularVelocity = 0)
        controller.moveRobot(robot, 10.0, 0.0, 1.0);

        assertTrue(robot.positionX > initialX, "Робот должен сдвинуться вперед по оси X");
        assertEquals(300, robot.positionY, "Позиция Y не должна измениться при нулевом угле");
    }



    @Test
    void testMoveRobotStraight() {
        double duration = 10.0;
        double velocity = Robot.MAX_VELOCITY; // 0.1
        double angularVelocity = 0.0; // Едем прямо

        controller.moveRobot(robot, velocity, angularVelocity, duration);

        // Робот должен проехать 0.1 * 10 = 1.0 пиксель по оси X
        assertEquals(1.0, robot.positionX, 0.0001, "Робот должен сместиться по оси X");
        assertEquals(0.0, robot.positionY, 0.0001, "Координата Y не должна измениться");
        assertEquals(0.0, robot.direction, 0.0001, "Направление не должно измениться");
    }

    @Test
    void testMoveRobotWithRotation() {
        double duration = 10.0;
        double velocity = 0.0; // Стоим на месте
        double angularVelocity = Robot.MAX_ANGULAR_VELOCITY; // 0.0016

        controller.moveRobot(robot, velocity, angularVelocity, duration);

        // Координаты не должны измениться
        assertEquals(0.0, robot.positionX, 0.0001);
        assertEquals(0.0, robot.positionY, 0.0001);

        // Угол должен измениться на 0.0016 * 10 = 0.016 радиан
        assertEquals(0.016, robot.direction, 0.0001, "Робот должен повернуться");
    }

    @Test
    void testVelocityLimitsApplied() {
        double duration = 10.0;
        // Задаем скорость, которая превышает максимальную
        double excessiveVelocity = 100.0;

        controller.moveRobot(robot, excessiveVelocity, 0, duration);

        // Робот должен проехать расстояние, ограниченное MAX_VELOCITY (0.1 * 10 = 1.0)
        assertEquals(1.0, robot.positionX, 0.0001, "Скорость должна быть обрезана до MAX_VELOCITY");
    }

    @Test
    void testUpdateRobotPathHistory() {
        robot.positionX = 10.0;
        robot.positionY = 20.0;

        assertTrue(robot.path.isEmpty(), "Изначально путь должен быть пуст");

        controller.updateRobotPathHistory(robot);

        assertEquals(1, robot.path.size(), "Точка должна быть добавлена в историю");
        assertEquals(10, robot.path.get(0).x);
        assertEquals(20, robot.path.get(0).y);
    }
}