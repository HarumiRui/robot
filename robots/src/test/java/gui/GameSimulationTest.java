package gui;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.awt.Color;
import static org.junit.jupiter.api.Assertions.*;

class GameSimulationTest {

    private GameSimulation simulation;

    @BeforeEach
    void setUp() {
        // Создаем анонимного наследника для тестирования абстрактного класса
        // без необходимости отображать реальное окно на экране
        simulation = new GameSimulation() {
            @Override
            protected void onRedrawEvent() {
                // Заглушка, чтобы не вызывать SwingUtilities.invokeLater в тестах
            }
        };

        // Устанавливаем базовые размеры "экрана" для тестов
        simulation.m_logicalWidth = 800;
        simulation.m_logicalHeight = 600;
    }

    @Test
    void testResetRobot() {
        // Подготавливаем "испорченное" состояние
        simulation.m_robot.positionX = 15.0;
        simulation.m_robot.positionY = 15.0;
        simulation.m_robot.isExploded = true;
        simulation.m_robot.explosionTimer = 42;

        // Выполняем тестируемый метод
        simulation.resetRobot();

        // Проверяем результаты
        assertEquals(400.0, simulation.m_robot.positionX, "Робот должен вернуться в центр X (800 / 2)");
        assertEquals(300.0, simulation.m_robot.positionY, "Робот должен вернуться в центр Y (600 / 2)");
        assertFalse(simulation.m_robot.isExploded, "Статус взрыва должен сброситься");
        assertEquals(0, simulation.m_robot.explosionTimer, "Таймер взрыва должен обнулиться");
    }

    @Test
    void testTriggerLaserPulse_WhenAlive() {
        simulation.m_robot.isExploded = false;
        simulation.m_lidarScanner.laserAlpha = 0;

        simulation.triggerLaserPulse();

        assertEquals(255, simulation.m_lidarScanner.laserAlpha, "Лазер должен включиться на полную мощность");
        assertEquals(0.0, simulation.m_lidarScanner.laserProgress, "Прогресс луча должен начаться с 0");
    }

    @Test
    void testTriggerLaserPulse_WhenExploded() {
        simulation.m_robot.isExploded = true; // Мертвый робот
        simulation.m_lidarScanner.laserAlpha = 0;

        simulation.triggerLaserPulse();

        assertEquals(0, simulation.m_lidarScanner.laserAlpha, "Мертвый робот не должен стрелять лазером");
    }

    @Test
    void testIsFogColor() {
        // Тестируем логику распознавания тумана с допуском в 10 единиц (согласно вашему коду)
        Color exactFog = GameSimulation.FOG_COLOR;
        assertTrue(simulation.isFogColor(exactFog), "Точный цвет тумана должен распознаваться");

        // Немного отличающийся цвет, но в пределах допуска (Math.abs < 10)
        Color similarFog = new Color(exactFog.getRed() + 5, exactFog.getGreen() - 5, exactFog.getBlue() + 5);
        assertTrue(simulation.isFogColor(similarFog), "Схожий цвет должен считаться туманом");

        // Абсолютно другой цвет
        Color brightRed = Color.RED;
        assertFalse(simulation.isFogColor(brightRed), "Яркий цвет не должен считаться туманом");
    }
    @Test
    @DisplayName("Проверка очистки зоны спавна и генерации объектов")
    void testClearSpawnZone_GeneratesObjects() {
        // Инициализируем карту
        simulation.m_logicalWidth = 800;
        simulation.m_logicalHeight = 600;
        simulation.checkAndResizeScanMap();

        // На старте должно сгенерироваться до 15 астероидов
        assertFalse(simulation.m_spaceObjects.isEmpty(), "Объекты должны быть сгенерированы");
        assertTrue(simulation.m_spaceObjects.size() <= 15, "Должно быть не более 15 объектов");
    }

    @Test
    @DisplayName("Проверка перерасчета логических границ при изменении размера экрана")
    void testUpdateLogicalBounds() {
        // Имитируем размер окна, отличный от базового 800x600
        simulation.setSize(1200, 900);

        simulation.updateLogicalBounds();

        // Масштаб должен быть 1.5 (1200/800 и 900/600)
        assertEquals(1.5, simulation.m_currentScale, 0.01, "Масштаб должен корректно пересчитываться");
        assertEquals(800, simulation.m_logicalWidth, "Логическая ширина должна оставаться базовой после применения масштаба");
        assertEquals(600, simulation.m_logicalHeight, "Логическая высота должна оставаться базовой");
    }
}