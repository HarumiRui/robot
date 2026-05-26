package gui;

import model.SpaceObject;
import utils.MathHelper;
import view.GameRenderer;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.util.TimerTask;
import javax.swing.*;

public class GameVisualizer extends GameSimulation {

    private final GameRenderer m_renderer = new GameRenderer();

    public GameVisualizer() {
        setPreferredSize(new Dimension(800, 600));
        m_timer.schedule(new TimerTask() {
            @Override
            public void run() {
                onRedrawEvent();
            }
        }, 0, 50);
        m_timer.schedule(new TimerTask() {
            @Override
            public void run() {
                onModelUpdateEvent();
            }
        }, 0, 10);

        // Подключаем наш новый чистый слушатель
        addMouseListener(new GameInputListener(this));
        setDoubleBuffered(true);
        setOpaque(true);

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("SPACE"), "laserPulse");
        getActionMap().put("laserPulse", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                triggerLaserPulse();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        checkAndResizeScanMap();

        AffineTransform saveTransform = g2d.getTransform();
        g2d.scale(m_currentScale, m_currentScale);

        if (m_scanMap != null) {
            g2d.drawImage(m_scanMap, 0, 0, null);
        }

        m_renderer.drawSpaceObjects(g2d, m_spaceObjects);

        g2d.setColor(Color.RED);
        g2d.setStroke(new BasicStroke(3.0f));
        g2d.drawRect(0, 0, m_logicalWidth - 1, m_logicalHeight - 1);
        g2d.setStroke(new BasicStroke(1.0f));

        m_renderer.drawLaserSmoke(g2d, m_lidarScanner.laserSmokes);

        if (!m_robot.isExploded && m_lidarScanner.laserAlpha > 0) {
            m_renderer.drawThickLaserRays(g2d, m_robot, m_lidarScanner, m_spaceObjects, m_logicalWidth, m_logicalHeight);
        }

        if (m_robot.isExploded) {
            // Проигрываем анимацию взрыва
            m_renderer.drawExplosion(g2d,
                    MathHelper.round(m_robot.positionX),
                    MathHelper.round(m_robot.positionY),
                    m_robot.explosionTimer);
        } else {
            // Рисуем груз на тросе ПЕРЕД роботом (чтобы трос был "под" дроном)
            m_renderer.drawTowedCargo(g2d, m_robot);
            // Рисуем живого робота
            if (m_activePlugin != null) {
                m_activePlugin.drawRobot(g2d, MathHelper.round(m_robot.positionX), MathHelper.round(m_robot.positionY), m_robot.direction);
            } else {
                m_renderer.drawRobot(g2d, MathHelper.round(m_robot.positionX), MathHelper.round(m_robot.positionY), m_robot.direction);
            }
            m_renderer.drawTarget(g2d, m_robot.targetPositionX, m_robot.targetPositionY);
        }

        g2d.setTransform(saveTransform); // Возвращаем масштаб для UI

        // ОТРИСОВКА ПОВЕРХ МИРА
        if (m_isGameOver) {
            m_renderer.drawGameOverScreen(g2d, getWidth(), getHeight(), m_robot.score);
        } else {
            m_renderer.drawGameUI(g2d, m_robot);
            m_renderer.drawHighScores(g2d, m_highScores, getWidth());
        }
    }
}