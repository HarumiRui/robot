package gui;

import javax.swing.JInternalFrame;
import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;

/**
 * Базовый класс для внутренних окон с подтверждением закрытия.
 */
public abstract class ClosableWindow extends JInternalFrame {
    public ClosableWindow(String title, boolean resizable, boolean closable, boolean maximizable, boolean iconifiable) {
        super(title, resizable, closable, maximizable, iconifiable);

        // Общая настройка для всех наследников
        setDefaultCloseOperation(JInternalFrame.DO_NOTHING_ON_CLOSE);


    }
    /**
     * Переопределяем метод, который Swing вызывает при нажатии на крестик внутреннего окна.
     * Это гарантирует выполнение ровно одного вызова без дублирования от слушателей.
     */
    @Override
    public void doDefaultCloseAction() {
        if (WindowUtils.confirmAction(this, "Закрыть это окно?", "Подтверждение")) {
            dispose();
        }
    }
}