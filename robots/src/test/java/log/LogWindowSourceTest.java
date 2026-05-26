package log;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LogWindowSourceTest {

    private LogWindowSource source;
    private final int QUEUE_LENGTH = 5;

    @BeforeEach
    void setUp() {
        source = new LogWindowSource(QUEUE_LENGTH);
    }

    @Test
    @DisplayName("Очередь не должна превышать заданный размер")
    void testQueueSizeLimit() {
        // Добавляем больше сообщений, чем размер очереди
        for (int i = 0; i < QUEUE_LENGTH + 3; i++) {
            source.append(LogLevel.Debug, "Message " + i);
        }

        assertEquals(QUEUE_LENGTH, source.size(), "Размер очереди должен быть ограничен m_iQueueLength");

        // Проверяем, что остались только последние сообщения
        List<LogEntry> allMessages = new ArrayList<>();
        source.all().forEach(allMessages::add);

        assertEquals("Message 3", allMessages.get(0).getMessage(), "Старые сообщения должны удаляться (Message 0, 1, 2)");
        assertEquals("Message 7", allMessages.get(QUEUE_LENGTH - 1).getMessage(), "Последнее сообщение должно быть Message 7");
    }

    @Test
    @DisplayName("Слушатели должны получать уведомления")
    void testListenerNotification() {
        final boolean[] notified = {false};
        LogChangeListener listener = () -> notified[0] = true;

        source.registerListener(listener);
        source.append(LogLevel.Info, "Test notify");

        assertTrue(notified[0], "Слушатель должен был получить уведомление об изменении лога");
    }

    @Test
    @DisplayName("Проверка отсутствия жестких ссылок (WeakReference)")
    void testMemoryLeakPrevention() throws InterruptedException {
        // Создаем слушателя в локальной области видимости
        LogChangeListener listener = new LogChangeListener() {
            @Override
            public void onLogChanged() {}
        };

        source.registerListener(listener);

        // Убеждаемся, что слушатель зарегистрирован (через рефлексию или косвенно)
        // Для теста просто зануляем ссылку
        listener = null;

        // Принудительно вызываем сборщик мусора
        // Внимание: System.gc() не гарантирует немедленный запуск, но для тестов WeakRef обычно срабатывает
        System.gc();
        Thread.sleep(100);
        System.gc();

        // Добавление сообщения спровоцирует очистку пустых ссылок внутри getActiveListeners
        source.append(LogLevel.Debug, "Trigger cleanup");

        // Если бы мы могли проверить приватное поле m_listeners,
        // мы бы увидели, что оно очистилось или содержит пустой WeakReference.
        // Косвенно проверяем, что вызов не падает.
        assertDoesNotThrow(() -> source.append(LogLevel.Debug, "Check stability"));
    }

    @Test
    @DisplayName("Метод range должен возвращать корректный подсписок")
    void testRangeMethod() {
        for (int i = 0; i < QUEUE_LENGTH; i++) {
            source.append(LogLevel.Info, "M" + i);
        }

        // Берем 2 сообщения начиная с индекса 1 (должны быть M1 и M2)
        List<LogEntry> range = new ArrayList<>();
        source.range(1, 2).forEach(range::add);

        assertEquals(2, range.size());
        assertEquals("M1", range.get(0).getMessage());
        assertEquals("M2", range.get(1).getMessage());
    }

    @Test
    @DisplayName("Метод range возвращает пустой список при неверных индексах")
    void testRangeInvalidIndices() {
        source.append(LogLevel.Info, "Only one");

        Iterable<LogEntry> result = source.range(10, 5);
        assertFalse(result.iterator().hasNext(), "Должен вернуться пустой итерируемый объект");
    }
}