package gui;

import java.awt.Frame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class RobotsProgram
{
  public static void main(String[] args) {
    try {
      UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
    } catch (Exception e) {
      e.printStackTrace();
    }
    SwingUtilities.invokeLater(() -> {
      // 1. Создаем фрейм (конструктор теперь чистый и не блокирует тесты)
      MainApplicationFrame frame = new MainApplicationFrame();
      // 2. Интерактивно запрашиваем восстановление профиля окон у пользователя
      frame.restoreApplicationState();

      // 3. Показываем окно
      frame.setVisible(true);
      frame.setExtendedState(Frame.MAXIMIZED_BOTH);
    });
  }
}