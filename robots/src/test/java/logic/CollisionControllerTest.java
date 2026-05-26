package logic;

import model.Robot;
import model.SpaceObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CollisionControllerTest {

    private CollisionController controller;
    private Robot robot;
    private List<SpaceObject> spaceObjects;
    private final int WIDTH = 800;
    private final int HEIGHT = 600;

    @BeforeEach
    void setUp() {
        controller = new CollisionController();
        robot = new Robot();
        robot.positionX = 400;
        robot.positionY = 300;
        robot.baseX = 400;
        robot.baseY = 300;
        spaceObjects = new ArrayList<>();
    }

    @Test
    void testRobotHitsBoundary_ShouldExplode() {
        robot.positionX = 10; // Меньше безопасной зоны (15)

        boolean result = controller.checkBoundaryCollisions(robot, WIDTH, HEIGHT, spaceObjects);

        assertTrue(result, "Метод должен вернуть true при столкновении со стеной");
        assertTrue(robot.isExploded, "Робот должен взорваться");
    }

    @Test
    void testCargoHitsBoundary_ShouldExplodeRobot() {
        SpaceObject resource = new SpaceObject(10, 300, 10, SpaceObject.Type.RESOURCE);
        // Груз находится за пределами безопасной зоны
        robot.towedCargoList.add(new Robot.TowedItem(resource, 10, 300));

        boolean result = controller.checkBoundaryCollisions(robot, WIDTH, HEIGHT, spaceObjects);

        assertTrue(result);
        assertTrue(robot.isExploded, "Робот должен взорваться, если прицеп ударился о стену");
    }

    @Test
    void testDeliverCargoToBase_ShouldIncreaseScoreAndClearCargo() {
        robot.positionX = 405; // Близко к базе
        robot.positionY = 305;
        SpaceObject resource = new SpaceObject(400, 300, 10, SpaceObject.Type.RESOURCE);

        Robot.TowedItem item = new Robot.TowedItem(resource, 400, 300);
        item.pickupTime = System.currentTimeMillis() - 5000; // Подобран 5 секунд назад (даст бонус)
        robot.towedCargoList.add(item);

        controller.checkBoundaryCollisions(robot, WIDTH, HEIGHT, spaceObjects);

        assertTrue(robot.towedCargoList.isEmpty(), "Список грузов должен очиститься после сдачи");
        assertTrue(robot.score > 100, "Счет должен быть больше 100 из-за бонуса за скорость");
    }

    @Test
    void testRobotCollectsResource() {
        SpaceObject resource = new SpaceObject(405, 305, 10, SpaceObject.Type.RESOURCE);
        spaceObjects.add(resource);

        controller.checkBoundaryCollisions(robot, WIDTH, HEIGHT, spaceObjects);

        assertEquals(1, robot.towedCargoList.size(), "Ресурс должен прицепиться к роботу");
        assertTrue(spaceObjects.isEmpty(), "Ресурс должен исчезнуть из космоса");
        assertFalse(robot.isExploded, "Робот не должен взрываться при сборе ресурса");
    }

    @Test
    void testRobotHitsAsteroid_ShouldExplode() {
        SpaceObject asteroid = new SpaceObject(405, 305, 20, SpaceObject.Type.ASTEROID);
        spaceObjects.add(asteroid);

        boolean result = controller.checkBoundaryCollisions(robot, WIDTH, HEIGHT, spaceObjects);

        assertTrue(result);
        assertTrue(robot.isExploded);
    }
}