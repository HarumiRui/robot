
package gui;

import java.awt.*;

import javax.swing.*;
import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;

public class GameWindow extends ClosableWindow
{
    private final GameVisualizer m_visualizer;
    public GameWindow()
    {
        super("Игровое поле", true, true, true, true);
        m_visualizer = new GameVisualizer();
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(m_visualizer, BorderLayout.CENTER);
        getContentPane().add(panel);
        pack();
        // ВОТ ЭТА СТРОКА: Задает минимальный размер окна (например, 400 на 400 пикселей)
        setMinimumSize(new Dimension(400, 400));

        // ДОБАВЬТЕ ЭТОТ СЛУШАТЕЛЬ: передает фокус ввода на поле для корректного считывания Пробела
        addInternalFrameListener(new InternalFrameAdapter() {
            @Override
            public void internalFrameOpened(InternalFrameEvent e) {
                m_visualizer.requestFocusInWindow();
            }
        });

    }
    public GameVisualizer getVisualizer() {
        return m_visualizer;
    }

}
/*
package gui;

import java.awt.*;
        import javax.swing.*;
        import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;

public class GameWindow extends ClosableWindow {
    // 1. Меняем тип поля на новый класс
    private final GameFieldPanel m_fieldPanel;

    public GameWindow() {
        super("Игровое поле", true, true, true, true);

        // 2. Создаем экземпляр нового класса
        m_fieldPanel = new GameFieldPanel();

        // 3. Добавляем панель в окно
        getContentPane().add(m_fieldPanel, BorderLayout.CENTER);

        pack();
        setMinimumSize(new Dimension(400, 400));

        // 4. Передаем фокус на новый компонент
        addInternalFrameListener(new InternalFrameAdapter() {
            @Override
            public void internalFrameActivated(InternalFrameEvent e) {
                m_fieldPanel.requestFocusInWindow();
            }
        });
    }
}

 */