package gui;

import javax.swing.*;
import java.awt.Component;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.Properties;

public class WindowUtils {
    private static String SAVE_PATH = System.getProperty("user.home") + "/robots_profile.properties";
    // Добавляем метод для тестов
    public static void setSavePath(String newPath) {
        SAVE_PATH = newPath;
    }
    /**
     * Отображает стандартное диалоговое окно подтверждения.
     * @param parent Родительский компонент
     * @param message Текст вопроса
     * @param title Заголовок окна
     * @return true, если пользователь выбрал "Да"
     */
    public static boolean confirmAction(Component parent, String message, String title) {
        Object[] options = {"Да", "Нет"};
        int n = JOptionPane.showOptionDialog(
                parent,
                message,
                title,
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );
        return n == JOptionPane.YES_OPTION;
    }
    // главное окно
    public static void installCloseConfirmation(JFrame frame, Map<String, JInternalFrame> frames, String message, String title) {
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                if (confirmAction(frame, message, title)) {
                    // ПЕРЕД выходом сохраняем профиль
                    saveProfile(frames);
                    // Уничтожаем ресурсы главного окна напрямую
                    frame.dispose();
                    System.exit(0);
                }
            }
        });
    }


    public static void saveProfile(Map<String, JInternalFrame> frames) {
        Properties props = loadProfile();
        if (props == null) {
            props = new Properties();
        }
        for (Map.Entry<String, JInternalFrame> entry : frames.entrySet()) {
            JInternalFrame f = entry.getValue();
            String p = entry.getKey() + ".";
            java.awt.Rectangle b = f.getNormalBounds() != null ? f.getNormalBounds() : f.getBounds();

            props.setProperty(p + "x", String.valueOf(b.x));
            props.setProperty(p + "y", String.valueOf(b.y));
            props.setProperty(p + "w", String.valueOf(b.width));
            props.setProperty(p + "h", String.valueOf(b.height));
            props.setProperty(p + "max", String.valueOf(f.isMaximum()));
            props.setProperty(p + "icon", String.valueOf(f.isIcon()));
            props.setProperty(p + "visible", String.valueOf(f.isVisible()));

            // СОХРАНЕНИЕ ПУТИ К ПЛАГИНУ ИГРОВОГО ПОЛЯ
            if (f instanceof GameWindow) {
                GameWindow gw = (GameWindow) f;
                String path = gw.getVisualizer().getPluginPath();
                if (path != null) {
                    props.setProperty(p + "pluginPath", path);
                }
            }
        }
        try (FileOutputStream out = new FileOutputStream(SAVE_PATH)) {
            props.store(out, "App Profile");
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static Properties loadProfile() {
        File file = new File(SAVE_PATH);
        if (!file.exists()) return null;

        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(file)) {
            props.load(in);
            return props;
        } catch (IOException e) {
            return null;
        }
    }

    // Метод для сохранения рекордов
    public static void saveHighScores(java.util.List<Integer> scores) {
        Properties props = loadProfile();
        if (props == null) props = new Properties();

        props.setProperty("highscore.count", String.valueOf(scores.size()));
        for (int i = 0; i < scores.size(); i++) {
            props.setProperty("highscore." + i, String.valueOf(scores.get(i)));
        }

        try (FileOutputStream out = new FileOutputStream(SAVE_PATH)) {
            props.store(out, "App Profile with High Scores");
        } catch (IOException e) { e.printStackTrace(); }
    }

    // Метод для загрузки рекордов
    public static java.util.List<Integer> loadHighScores() {
        java.util.List<Integer> scores = new java.util.ArrayList<>();
        Properties props = loadProfile();
        if (props != null && props.containsKey("highscore.count")) {
            try {
                int count = Integer.parseInt(props.getProperty("highscore.count"));
                for (int i = 0; i < count; i++) {
                    if (props.containsKey("highscore." + i)) {
                        scores.add(Integer.parseInt(props.getProperty("highscore." + i)));
                    }
                }
            } catch (NumberFormatException ignored) {}
        }
        scores.sort(java.util.Collections.reverseOrder());
        return scores;
    }

}