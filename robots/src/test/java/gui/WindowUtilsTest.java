package gui;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.*;
import java.io.File;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class WindowUtilsTest {

    @TempDir
    Path tempDir; // Автоматически создает и удаляет временную папку

    private String testFilePath;
    private final String TEST_KEY = "testWindow";

    @BeforeEach
    void setUp() {
        // Формируем путь к временному файлу внутри tempDir
        testFilePath = tempDir.resolve("test_profile.properties").toString();
        // Устанавливаем его в утилиты перед каждым тестом
        WindowUtils.setSavePath(testFilePath);
    }

    @Test
    @DisplayName("Проверка сохранения состояния окна в файл")
    void testSaveProfile() {
        // Подготовка данных
        Map<String, JInternalFrame> frames = new HashMap<>();
        JInternalFrame frame = new JInternalFrame("Test", true, true, true, true);
        frame.setBounds(10, 20, 300, 400);
        frames.put(TEST_KEY, frame);

        // Действие
        WindowUtils.saveProfile(frames);

        // Проверка существования файла
        File file = new File(testFilePath);
        assertTrue(file.exists(), "Файл профиля должен быть создан по пути: " + testFilePath);

        // Проверка содержимого через загрузку
        Properties props = WindowUtils.loadProfile();
        assertNotNull(props, "Профиль должен успешно загрузиться");
        assertEquals("10", props.getProperty(TEST_KEY + ".x"));
        assertEquals("20", props.getProperty(TEST_KEY + ".y"));
        assertEquals("300", props.getProperty(TEST_KEY + ".w"));
        assertEquals("400", props.getProperty(TEST_KEY + ".h"));
    }

    @Test
    @DisplayName("Проверка загрузки профиля при отсутствии файла")
    void testLoadProfileNotExists() {
        // Гарантируем отсутствие файла
        File file = new File(testFilePath);
        if (file.exists()) file.delete();

        Properties props = WindowUtils.loadProfile();
        assertNull(props, "Если файла нет, метод должен возвращать null");
    }

    @Test
    @DisplayName("Проверка сохранения статуса развернутого окна")
    void testSaveMaximizedState() throws Exception {
        Map<String, JInternalFrame> frames = new HashMap<>();
        JInternalFrame frame = new JInternalFrame();

        // В Swing некоторые методы требуют работы в потоке обработки событий,
        // но для простой проверки свойств это допустимо
        frame.setMaximum(true);
        frames.put(TEST_KEY, frame);

        WindowUtils.saveProfile(frames);

        Properties props = WindowUtils.loadProfile();
        assertEquals("true", props.getProperty(TEST_KEY + ".max"), "Флаг развертывания окна не сохранился");
    }

    @Test
    @DisplayName("Проверка корректности установки WindowListener на JFrame")
    void testInstallCloseConfirmation() {
        JFrame mainFrame = new JFrame();
        Map<String, JInternalFrame> frames = new HashMap<>();

        WindowUtils.installCloseConfirmation(mainFrame, frames, "Message", "Title");

        // Проверяем, что стандартная кнопка закрытия теперь "ничего не делает" (ждем логики слушателя)
        assertEquals(JFrame.DO_NOTHING_ON_CLOSE, mainFrame.getDefaultCloseOperation(),
                "JFrame должен иметь режим DO_NOTHING_ON_CLOSE");

        // Проверяем, что прикреплен хотя бы один слушатель событий окна
        assertTrue(mainFrame.getWindowListeners().length > 0,
                "К фрейму должен быть добавлен WindowListener для перехвата закрытия");
    }

    @Test
    @DisplayName("Проверка сохранения и загрузки таблицы рекордов")
    void testSaveAndLoadHighScores() {
        java.util.List<Integer> scoresToSave = java.util.Arrays.asList(500, 1500, 100);
        WindowUtils.saveHighScores(scoresToSave);

        java.util.List<Integer> loadedScores = WindowUtils.loadHighScores();

        assertEquals(3, loadedScores.size(), "Должно загрузиться 3 рекорда");

        // Проверяем автоматическую сортировку по убыванию
        assertEquals(1500, loadedScores.get(0), "Рекорды должны быть отсортированы (1 место)");
        assertEquals(500, loadedScores.get(1), "Рекорды должны быть отсортированы (2 место)");
        assertEquals(100, loadedScores.get(2), "Рекорды должны быть отсортированы (3 место)");
    }

    @Test
    @DisplayName("Проверка загрузки рекордов из пустого файла")
    void testLoadHighScoresFromEmptyFile() {
        File file = new File(testFilePath);
        if (file.exists()) file.delete(); // Гарантируем пустоту

        java.util.List<Integer> loadedScores = WindowUtils.loadHighScores();

        assertNotNull(loadedScores, "Метод не должен возвращать null");
        assertTrue(loadedScores.isEmpty(), "Список рекордов должен быть пустым");
    }

}