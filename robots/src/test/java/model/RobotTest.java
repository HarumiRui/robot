package model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.awt.Point;
import static org.junit.jupiter.api.Assertions.*;

class RobotTest {

    @Test
    @DisplayName("Проверка начального состояния робота")
    void testRobotInitialState() {
        Robot robot = new Robot();

        assertEquals(4, robot.lives, "На старте должно быть 4 жизни");
        assertEquals(0, robot.score, "Начальный счет должен быть равен 0");
        assertFalse(robot.isExploded, "Новый робот не должен быть взорван");
        assertNotNull(robot.towedCargoList, "Список буксируемых зеленых бриллиантов должен быть инициализирован");
        assertTrue(robot.towedCargoList.isEmpty(), "На старте трос должен быть пуст");
        assertNotNull(robot.path, "История пути должна быть инициализирована");
    }

    @Test
    @DisplayName("Проверка установки целевой позиции")
    void testSetTargetPosition() {
        Robot robot = new Robot();
        Point target = new Point(500, 400);

        robot.setTargetPosition(target);

        assertEquals(500.0, robot.targetPositionX, "Целевая координата X должна обновиться");
        assertEquals(400.0, robot.targetPositionY, "Целевая координата Y должна обновиться");
    }
}