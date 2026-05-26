package log;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LoggerTest {

    @Test
    @DisplayName("Проверка создания источника логов по умолчанию")
    void testDefaultLogSourceCreation() {
        LogWindowSource source = Logger.getDefaultLogSource();

        assertNotNull(source, "Logger должен успешно возвращать источник логов");
    }

    @Test
    @DisplayName("Проверка записи сообщений разного уровня")
    void testLoggingMethods() {
        // Очищаем источник перед тестом (если там остались логи от других тестов)
        LogWindowSource source = Logger.getDefaultLogSource();
        int initialSize = getLogIterableSize(source.all());

        Logger.debug("Тестовое сообщение отладки");
        Logger.error("Тестовая ошибка");

        int newSize = getLogIterableSize(source.all());
        assertEquals(initialSize + 2, newSize, "В источник логов должно добавиться два новых сообщения");
    }

    // Вспомогательный метод для подсчета элементов в Iterable
    private int getLogIterableSize(Iterable<LogEntry> iterable) {
        int count = 0;
        for (LogEntry ignored : iterable) {
            count++;
        }
        return count;
    }
}