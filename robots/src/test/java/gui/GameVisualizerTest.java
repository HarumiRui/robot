package gui;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;

public class GameVisualizerTest {

    private GameVisualizer visualizer;

    @BeforeEach
    public void setUp() {
        // Создаем экземпляр панели
        visualizer = new GameVisualizer();
    }

    @Test
    @DisplayName("Проверка базовых настроек JPanel при инициализации")
    public void testPanelInitialization() {
        Assertions.assertNotNull(visualizer);

        // Проверяем размеры по умолчанию
        Dimension prefSize = visualizer.getPreferredSize();
        Assertions.assertEquals(800, prefSize.width);
        Assertions.assertEquals(600, prefSize.height);

        // Проверяем флаги оптимизации отрисовки Swing
        Assertions.assertTrue(visualizer.isDoubleBuffered(), "Двойная буферизация должна быть включена для плавной анимации");
        Assertions.assertTrue(visualizer.isOpaque(), "Панель должна быть непрозрачной");
    }

    @Test
    @DisplayName("Проверка наличия обработчика мыши")
    public void testMouseListenersRegistered() {
        // Проверяем, что в конструкторе был добавлен MouseListener
        Assertions.assertTrue(visualizer.getMouseListeners().length > 0,
                "Должен быть зарегистрирован как минимум один слушатель мыши");
    }

    @Test
    @DisplayName("Проверка привязки горячей клавиши (Пробел) для лазера")
    public void testKeyBindings() {
        // Получаем карту действий (ActionMap) нашего компонента
        ActionMap actionMap = visualizer.getActionMap();

        // Ищем экшен с ключом "laserPulse", который мы задали в конструкторе
        Action laserAction = actionMap.get("laserPulse");

        Assertions.assertNotNull(laserAction, "Действие 'laserPulse' должно присутствовать в ActionMap");

        // Проверяем InputMap на то, что кнопка SPACE реально привязана к этому ключу
        InputMap inputMap = visualizer.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        Object actionKey = inputMap.get(KeyStroke.getKeyStroke("SPACE"));

        Assertions.assertEquals("laserPulse", actionKey, "Клавиша Пробел должна вызывать 'laserPulse'");
    }
}