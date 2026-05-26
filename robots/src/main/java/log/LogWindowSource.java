package log;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** ОКЕЙ
 * Что починить:
 * 1. Этот класс порождает утечку ресурсов (связанные слушатели оказываются
 * удерживаемыми в памяти)
 * 2. Этот класс хранит активные сообщения лога, но в такой реализации он 
 * их лишь накапливает. Надо же, чтобы количество сообщений в логе было ограничено 
 * величиной m_iQueueLength (т.е. реально нужна очередь сообщений 
 * ограниченного размера) 
 */
public class LogWindowSource {
    private final int m_iQueueLength;
    // Используем синхронизированный список для сообщений
    private final List<LogEntry> m_messages;
    // Используем WeakReference, чтобы избежать утечек памяти
    private final List<WeakReference<LogChangeListener>> m_listeners;
    // Кэш для быстрого уведомления (аналог вашей логики с activeListeners)
    private volatile LogChangeListener[] m_activeListenersCache;

    public LogWindowSource(int iQueueLength)
    {
        m_iQueueLength = iQueueLength;
        // Используем синхронизированный список для сообщений
        m_messages = Collections.synchronizedList(new ArrayList<>(iQueueLength));
        // Список для слушателей
        m_listeners = new ArrayList<>();
    }

    public void registerListener(LogChangeListener listener)
    {
        synchronized(m_listeners)
        {
            m_listeners.add(new WeakReference<>(listener));
            m_activeListenersCache = null; // Сбрасываем кэш
        }
    }

    public void unregisterListener(LogChangeListener listener)
    {
        synchronized(m_listeners)
        {
            // Удаляем конкретного слушателя и заодно чистим "пустые" ссылки
            m_listeners.removeIf(ref -> {
                LogChangeListener l = ref.get();
                return l == null || l == listener;
            });
            m_activeListenersCache = null;
        }
    }

    private LogChangeListener[] getActiveListeners() {
        LogChangeListener[] result = m_activeListenersCache;
        if (result == null) {
            synchronized (m_listeners) {
                if (m_activeListenersCache == null) {
                    ArrayList<LogChangeListener> actualListeners = new ArrayList<>();
                    Iterator<WeakReference<LogChangeListener>> it = m_listeners.iterator();

                    while (it.hasNext()) {
                        LogChangeListener listener = it.next().get();
                        if (listener == null) { //пустые ссылки (от удаленных окон)
                            it.remove(); // Чистим память от удаленных окон
                        } else {
                            actualListeners.add(listener);
                        }
                    }
                    m_activeListenersCache = actualListeners.toArray(new LogChangeListener[0]);
                }
                result = m_activeListenersCache;
            }
        }
        return result;
    }

    public void append(LogLevel logLevel, String strMessage) {
        LogEntry entry = new LogEntry(logLevel, strMessage);

        // Синхронизируем доступ к списку сообщений
        synchronized (m_messages) {
            // Если мы достигли лимита (m_iQueueLength), удаляем самое старое (нулевое) сообщение
            while (m_messages.size() >= m_iQueueLength) {
                m_messages.remove(0);
            }
            m_messages.add(entry);
        }

        // 2. ИСПРАВЛЕНИЕ УТЕЧКИ ПАМЯТИ (Уведомление слушателей)
        LogChangeListener[] activeListeners = getActiveListeners();
        for (LogChangeListener listener : activeListeners) {
            listener.onLogChanged();
        }
    }
    
    public int size()
    {
        return m_messages.size();
    }

    public Iterable<LogEntry> range(int startFrom, int count)
    {
        synchronized (m_messages) {
            if (startFrom < 0 || startFrom >= m_messages.size()) {
                return Collections.emptyList();
            }
            int indexTo = Math.min(startFrom + count, m_messages.size());
            // Возвращаем копию, чтобы избежать ConcurrentModificationException при итерации
            return new ArrayList<>(m_messages.subList(startFrom, indexTo));
        }
    }

    public Iterable<LogEntry> all()
    {
        synchronized (m_messages) {
            return new ArrayList<>(m_messages);
        }
    }
}
