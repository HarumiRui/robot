package gui;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;

import static org.junit.jupiter.api.Assertions.*;

class MainApplicationFrameTest {

    private MainApplicationFrame frame;

    @BeforeEach
    void setUp() {
        // Окно восстановления больше не вылазит, так как метод restoreApplicationState() не вызывается в тестах
        frame = new MainApplicationFrame();
    }

    @Test
    @DisplayName("Проверка наличия дочерних окон в DesktopPane")
    void testInternalWindowsPresence() {
        Container contentPane = frame.getContentPane();
        assertTrue(contentPane instanceof JDesktopPane, "ContentPane должна быть экземпляром JDesktopPane");

        JDesktopPane desktopPane = (JDesktopPane) contentPane;
        JInternalFrame[] frames = desktopPane.getAllFrames();

        assertTrue(frames.length >= 2, "Должно быть как минимум два внутренних окна");

        boolean hasLogWindow = false;
        boolean hasGameWindow = false;

        for (JInternalFrame f : frames) {
            if (f instanceof LogWindow) hasLogWindow = true;
            if (f instanceof GameWindow) hasGameWindow = true;
        }

        assertTrue(hasLogWindow, "LogWindow не найден в DesktopPane");
        assertTrue(hasGameWindow, "GameWindow не найден в DesktopPane");
    }

    @Test
    @DisplayName("Проверка настроек закрытия окна")
    void testCloseProperty() {
        assertEquals(JFrame.DO_NOTHING_ON_CLOSE, frame.getDefaultCloseOperation(),
                "Окно не должно закрываться автоматически без подтверждения");
    }

    @Test
    @DisplayName("Проверка элементов подменю 'Тесты'")
    void testTestMenuContent() {
        JMenu testMenu = frame.getJMenuBar().getMenu(3);
        JMenuItem logItem = testMenu.getItem(0);

        assertEquals("Сообщение в лог", logItem.getText());
        assertNotNull(logItem.getActionListeners(), "У пункта меню должен быть слушатель событий");
    }

    @Test
    @DisplayName("Проверка пункта меню 'Выйти' и его слушателя")
    void testExitMenuPresence() {
        JMenu fileMenu = frame.getJMenuBar().getMenu(0);
        boolean hasExitItem = false;
        for (int i = 0; i < fileMenu.getItemCount(); i++) {
            JMenuItem item = fileMenu.getItem(i);
            if (item != null && "Выйти".equals(item.getText())) {
                hasExitItem = true;
                assertTrue(item.getActionListeners().length > 0, "У пункта 'Выйти' должен быть обработчик");
                break;
            }
        }
        assertTrue(hasExitItem, "Пункт меню 'Выйти' не найден в первом меню");
    }

    @Test
    @DisplayName("Проверка подтверждения закрытия для внутренних окон")
    void testInternalFramesCloseConfig() {
        JDesktopPane desktopPane = (JDesktopPane) frame.getContentPane();
        assertTrue(desktopPane.getAllFrames().length > 0, "DesktopPane не должен быть пустым");

        for (JInternalFrame f : desktopPane.getAllFrames()) {
            assertEquals(JInternalFrame.DO_NOTHING_ON_CLOSE, f.getDefaultCloseOperation(),
                    "Внутреннее окно должно иметь стратегию DO_NOTHING_ON_CLOSE");
            assertTrue(f.getInternalFrameListeners().length > 0,
                    "У внутреннего окна должен быть слушатель (InternalFrameListener) для перехвата закрытия");
        }
    }

    @Test
    @DisplayName("Проверка мнемоник быстрого доступа у разделов меню")
    void testMenuMnemonics() {
        JMenuBar menuBar = frame.getJMenuBar();
        assertEquals(KeyEvent.VK_A, menuBar.getMenu(0).getMnemonic(), "Неверная мнемоника для меню 'Меню'");
        assertEquals(KeyEvent.VK_V, menuBar.getMenu(1).getMnemonic(), "Неверная мнемоника для 'Режим отображения'");
        assertEquals(KeyEvent.VK_T, menuBar.getMenu(3).getMnemonic(), "Неверная мнемоника для меню 'Тесты'");
    }
    @Test
    @DisplayName("Проверка правильной отрисовки: отступы и размеры главного окна")
    void testFrameBounds() {
        // Проверяем, что окно создалось с правильными отступами (50 пикселей от краев)
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int inset = 50;

        assertEquals(inset, frame.getX(), "Отступ по X должен быть 50");
        assertEquals(inset, frame.getY(), "Отступ по Y должен быть 50");
        assertEquals(screenSize.width - inset * 2, frame.getWidth(), "Ширина должна быть экран минус отступы");
        assertEquals(screenSize.height - inset * 2, frame.getHeight(), "Высота должна быть экран минус отступы");
    }

    @Test
    @DisplayName("Проверка начального расположения внутренних окон")
    void testInternalFramesInitialLayout() {
        JDesktopPane desktopPane = (JDesktopPane) frame.getContentPane();

        // Поиск LogWindow (мы знаем, что задавали ему 10, 10 в createLogWindow)
        JInternalFrame logWindow = null;
        for (JInternalFrame f : desktopPane.getAllFrames()) {
            if (f instanceof LogWindow) {
                logWindow = f;
                break;
            }
        }

        assertNotNull(logWindow, "Окно лога должно быть на панели");
        assertEquals(10, logWindow.getX(), "X координата LogWindow должна быть 10");
        assertEquals(10, logWindow.getY(), "Y координата LogWindow должна быть 10");
        assertTrue(logWindow.isVisible(), "Окно лога должно быть видимым при старте");
    }

    @Test
    @DisplayName("Проверка, что закрытие главного окна вызывает слушателей подтверждения")
    void testMainFrameClosingLogic() {
        // Проверяем наличие WindowListener (который устанавливает WindowUtils)
        assertTrue(frame.getWindowListeners().length > 0,
                "У главного окна должен быть зарегистрирован слушатель для обработки закрытия");

        // Проверяем тип операции: не должно закрываться само
        assertEquals(JFrame.DO_NOTHING_ON_CLOSE, frame.getDefaultCloseOperation(),
                "Главное окно должно ждать подтверждения (DO_NOTHING_ON_CLOSE)");
    }

    @Test
    @DisplayName("Проверка корректной настройки внутренних окон на закрытие")
    void testInternalFramesClosingStrategy() {
        JDesktopPane desktopPane = (JDesktopPane) frame.getContentPane();
        JInternalFrame[] frames = desktopPane.getAllFrames();

        for (JInternalFrame f : frames) {
            // Проверяем, что каждое окно настроено на ручную обработку
            assertEquals(JInternalFrame.DO_NOTHING_ON_CLOSE, f.getDefaultCloseOperation(),
                    "Внутреннее окно " + f.getTitle() + " не должно закрываться автоматически");

            // Проверяем наличие InternalFrameListener (который мы добавили в методе addWindow)
            assertTrue(f.getInternalFrameListeners().length > 0,
                    "Внутреннее окно " + f.getTitle() + " должно иметь слушателя для вызова диалога");
        }
    }
    @Test
    @DisplayName("Обновленная проверка инициализации меню (включая плагины)")
    void testMenuBarInitializationUpdated() {
        JMenuBar menuBar = frame.getJMenuBar();
        assertNotNull(menuBar, "Меню должно быть инициализировано");

        assertEquals(4, menuBar.getMenuCount(), "Должно быть 4 основных раздела меню");

        assertEquals("Меню", menuBar.getMenu(0).getText());
        assertEquals("Режим отображения", menuBar.getMenu(1).getText());
        assertEquals("Плагины", menuBar.getMenu(2).getText());
        assertEquals("Тесты", menuBar.getMenu(3).getText());
    }

    @Test
    @DisplayName("Проверка содержимого меню 'Плагины'")
    void testPluginMenuContent() {
        JMenu pluginMenu = frame.getJMenuBar().getMenu(2); // Третье меню

        assertEquals(2, pluginMenu.getItemCount(), "В меню плагинов должно быть 2 пункта");
        assertEquals("Загрузить робота (.jar)", pluginMenu.getItem(0).getText());
        assertEquals("Оригинальный робот (По умолчанию)", pluginMenu.getItem(1).getText());

        assertNotNull(pluginMenu.getItem(0).getActionListeners(), "У кнопки загрузки должен быть слушатель");
        assertNotNull(pluginMenu.getItem(1).getActionListeners(), "У кнопки сброса должен быть слушатель");
    }
}