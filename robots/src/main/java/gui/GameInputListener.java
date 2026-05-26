package gui;

import model.SpaceObject;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.SwingUtilities;
import java.awt.Point;

public class GameInputListener extends MouseAdapter {
    private final GameVisualizer vis;

    public GameInputListener(GameVisualizer visualizer) {
        this.vis = visualizer;
    }

    @Override
    public void mouseClicked(MouseEvent e) {

        if (vis.m_isGameOver) {
            // Проверка клика по кнопке "Переиграть" (центр экрана)
            int btnWidth = 200;
            int btnHeight = 50;
            int btnX = vis.getWidth() / 2 - btnWidth / 2;
            int btnY = vis.getHeight() / 2 + 50;

            if (e.getX() >= btnX && e.getX() <= btnX + btnWidth &&
                    e.getY() >= btnY && e.getY() <= btnY + btnHeight) {
                vis.restartGame();
            }
            return;
        }

        // --- НОВОЕ: Проверка клика по кнопке "ПЕРЕИГРАТЬ" во время игры ---
        // Кнопка нарисована в координатах X: 25-145, Y: 85-110 (в абсолютных координатах окна)
        if (e.getX() >= 25 && e.getX() <= 145 && e.getY() >= 85 && e.getY() <= 110) {
            vis.forceRestart(); // Сдаемся, сохраняем счет, рестарт
            return;
        }

        if (vis.m_robot.isExploded) return;

        int logicalX = (int) (e.getX() / vis.m_currentScale);
        int logicalY = (int) (e.getY() / vis.m_currentScale);

        logicalX = Math.max(0, Math.min(logicalX, vis.m_logicalWidth));
        logicalY = Math.max(0, Math.min(logicalY, vis.m_logicalHeight));

        if (SwingUtilities.isLeftMouseButton(e) && !e.isShiftDown()) {
            vis.m_spaceObjects.add(new SpaceObject(logicalX, logicalY, 12, SpaceObject.Type.RESOURCE));
        } else if (SwingUtilities.isRightMouseButton(e)) {
            vis.m_spaceObjects.add(new SpaceObject(logicalX, logicalY, 15, SpaceObject.Type.DEBRIS));
        } else if (SwingUtilities.isMiddleMouseButton(e) || (SwingUtilities.isLeftMouseButton(e) && e.isShiftDown())) {
            vis.m_robot.setTargetPosition(new Point(logicalX, logicalY));
        }
        vis.repaint();
    }
}