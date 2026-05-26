package gui;

import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.beans.PropertyVetoException;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import javax.swing.JDesktopPane;
import javax.swing.JFrame;
import javax.swing.JInternalFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;

import log.Logger;

public class MainApplicationFrame extends JFrame {
    private final JDesktopPane desktopPane = new JDesktopPane();
    private final Map<String, JInternalFrame> framesMap = new HashMap<>();

    public MainApplicationFrame() {
        int inset = 50;
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        setBounds(inset, inset,
                screenSize.width  - inset*2,
                screenSize.height - inset*2);

        // Устанавливаем минимальный размер главного окна (например, 800 на 600)
        setMinimumSize(new Dimension(800, 600));

        setContentPane(desktopPane);

        LogWindow logWindow = createLogWindow();
        GameWindow gameWindow = new GameWindow();
        //gameWindow.setSize(600, 500);

        // Регистрируем окна
        framesMap.put("log", logWindow);
        framesMap.put("game", gameWindow);

        addWindow(logWindow);
        addWindow(gameWindow);

        // Системные настройки главного окна (работают всегда)
        WindowUtils.installCloseConfirmation(
                this,
                framesMap,
                "Вы действительно хотите выйти?",
                "Выход"
        );
        setJMenuBar(generateMenuBar());
    }

    /**
     * Интерактивный метод восстановления состояния окон.
     * Вызывается строго при старте реального приложения (в методе main),
     * тесты его не вызывают, благодаря чему окна не всплывают.
     */
    public void restoreApplicationState() {
        Properties savedProps = WindowUtils.loadProfile();
        if (savedProps != null) {
            if (WindowUtils.confirmAction(this, "Восстановить сохраненный профиль?", "Загрузка")) {
                restoreFrames(savedProps);
            }
        }
    }

    protected LogWindow createLogWindow() {
        LogWindow logWindow = new LogWindow(Logger.getDefaultLogSource());
        logWindow.setLocation(10,10);
        logWindow.setSize(300, 800);
        logWindow.pack();
        Logger.debug("Протокол работает");
        return logWindow;
    }

    protected void addWindow(JInternalFrame frame) {
        desktopPane.add(frame);
        frame.setVisible(true);

        // Автоматически добавляем логику подтверждения закрытия для внутренних окон
        frame.setDefaultCloseOperation(JInternalFrame.DO_NOTHING_ON_CLOSE);
        frame.addInternalFrameListener(new InternalFrameAdapter() {
            @Override
            public void internalFrameClosing(InternalFrameEvent e) {
                if (WindowUtils.confirmAction(frame, "Закрыть это окно?", "Подтверждение")) {
                    frame.dispose();
                }
            }
        });
    }

    private JMenuBar generateMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.add(createFileMenu());
        menuBar.add(createLookAndFeelMenu());
        menuBar.add(createPluginMenu());
        menuBar.add(createTestMenu());
        return menuBar;
    }
    private JMenu createPluginMenu() {
        JMenu pluginMenu = new JMenu("Плагины");
        JMenuItem loadItem = new JMenuItem("Загрузить робота (.jar)");

        loadItem.addActionListener(event -> {
            javax.swing.JFileChooser fileChooser = new javax.swing.JFileChooser();
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("JAR Плагины (*.jar)", "jar"));

            int returnValue = fileChooser.showOpenDialog(this);
            if (returnValue == javax.swing.JFileChooser.APPROVE_OPTION) {
                File selectedFile = fileChooser.getSelectedFile();
                try {
                    plugin.RobotPlugin loadedPlugin = logic.PluginLoader.loadPlugin(selectedFile);
                    GameWindow gameWindow = (GameWindow) framesMap.get("game");
                    if (gameWindow != null) {
                        gameWindow.getVisualizer().setRobotPlugin(loadedPlugin);

                        // ЗАПОМИНАЕМ ПУТЬ К JAR ФАЙЛУ В ВИЗУАЛИЗАТОРЕ
                        gameWindow.getVisualizer().setPluginPath(selectedFile.getAbsolutePath());

                        log.Logger.debug("Успешно загружен плагин: " + loadedPlugin.getRobotName());
                        javax.swing.JOptionPane.showMessageDialog(this, "Робот '" + loadedPlugin.getRobotName() + "' успешно загружен!");
                    }
                } catch (Exception ex) {
                    log.Logger.error("Ошибка загрузки плагина: " + ex.getMessage());
                    javax.swing.JOptionPane.showMessageDialog(this, "Не удалось загрузить плагин: " + ex.getMessage(), "Ошибка", javax.swing.JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // 2. НОВАЯ КНОПКА: Возврат к оригинальному роботу без перезапуска
        JMenuItem resetItem = new JMenuItem("Оригинальный робот (По умолчанию)");
        resetItem.addActionListener(event -> {
            GameWindow gameWindow = (GameWindow) framesMap.get("game");
            if (gameWindow != null) {
                gameWindow.getVisualizer().setRobotPlugin(null);

                // ОЧИЩАЕМ ПУТЬ ПРИ СБРОСЕ К СТАНДАРТНОМУ РОБОТУ
                gameWindow.getVisualizer().setPluginPath(null);

                log.Logger.debug("Возврат к стандартному роботу");
                javax.swing.JOptionPane.showMessageDialog(this, "Возвращен оригинальный робот!");
            }
        });

        pluginMenu.add(loadItem);
        pluginMenu.add(resetItem);
        return pluginMenu;
    }

    private JMenu createFileMenu() {
        JMenu fileMenu = new JMenu("Меню");
        fileMenu.setMnemonic(KeyEvent.VK_A);

        JMenuItem exitItem = new JMenuItem("Выйти", KeyEvent.VK_Q);
        exitItem.addActionListener((event) -> {
            this.dispatchEvent(new java.awt.event.WindowEvent(this, java.awt.event.WindowEvent.WINDOW_CLOSING));
        });

        fileMenu.add(exitItem);
        return fileMenu;
    }

    private JMenu createLookAndFeelMenu() {
        JMenu lookAndFeelMenu = new JMenu("Режим отображения");
        lookAndFeelMenu.setMnemonic(KeyEvent.VK_V);
        lookAndFeelMenu.getAccessibleContext().setAccessibleDescription("Управление режимом отображения приложения");

        JMenuItem systemItem = new JMenuItem("Системная схема", KeyEvent.VK_S);
        systemItem.addActionListener((event) -> {
            setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            this.invalidate();
        });

        JMenuItem crossplatformItem = new JMenuItem("Универсальная схема", KeyEvent.VK_S);
        crossplatformItem.addActionListener((event) -> {
            setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            this.invalidate();
        });

        lookAndFeelMenu.add(systemItem);
        lookAndFeelMenu.add(crossplatformItem);

        return lookAndFeelMenu;
    }

    private JMenu createTestMenu() {
        JMenu testMenu = new JMenu("Тесты");
        testMenu.setMnemonic(KeyEvent.VK_T);
        testMenu.getAccessibleContext().setAccessibleDescription("Тестовые команды");

        JMenuItem addLogMessageItem = new JMenuItem("Сообщение в лог", KeyEvent.VK_S);
        addLogMessageItem.addActionListener((event) -> {
            Logger.debug("Новая строка");
        });

        testMenu.add(addLogMessageItem);
        return testMenu;
    }

    private void setLookAndFeel(String className) {
        try {
            UIManager.setLookAndFeel(className);
            SwingUtilities.updateComponentTreeUI(this);
        } catch (ClassNotFoundException | InstantiationException
                 | IllegalAccessException | UnsupportedLookAndFeelException e) {
            // just ignore
        }
    }

    private void restoreFrames(Properties props) {
        framesMap.forEach((key, f) -> {
            String p = key + ".";
            if (props.containsKey(p + "x")) {
                f.setBounds(
                        getInt(props, p + "x"), getInt(props, p + "y"),
                        getInt(props, p + "w"), getInt(props, p + "h")
                );

                f.setVisible(Boolean.parseBoolean(props.getProperty(p + "visible", "true")));

                // АВТОМАТИЧЕСКАЯ ЗАГРУЗКА ПЛАГИНА ИЗ СЕССИИ
                if (f instanceof GameWindow && props.containsKey(p + "pluginPath")) {
                    String pluginPath = props.getProperty(p + "pluginPath");
                    java.io.File jarFile = new java.io.File(pluginPath);

                    // Проверяем, существует ли файл плагина по старому адресу
                    if (jarFile.exists()) {
                        try {
                            plugin.RobotPlugin loadedPlugin = logic.PluginLoader.loadPlugin(jarFile);
                            GameWindow gw = (GameWindow) f;

                            gw.getVisualizer().setRobotPlugin(loadedPlugin);
                            gw.getVisualizer().setPluginPath(pluginPath);

                            log.Logger.debug("Восстановлен плагин из прошлой сессии: " + loadedPlugin.getRobotName());
                        } catch (Exception e) {
                            log.Logger.error("Не удалось восстановить плагин сессии: " + e.getMessage());
                        }
                    }
                }

                try {
                    boolean isMax = Boolean.parseBoolean(props.getProperty(p + "max"));
                    f.setMaximum(isMax);

                    boolean isIcon = Boolean.parseBoolean(props.getProperty(p + "icon"));
                    if (isIcon) {
                        f.setIcon(true);
                    }
                } catch (PropertyVetoException e) {
                    e.printStackTrace();
                }
            }
        });
        desktopPane.repaint();
    }

    private int getInt(Properties p, String key) {
        return Integer.parseInt(p.getProperty(key));
    }
}