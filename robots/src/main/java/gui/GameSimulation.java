package gui;

import logic.LidarScanner;
import logic.MovementController;
import model.Robot;
import model.SpaceObject;
import utils.MathHelper;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.Timer;
import javax.swing.*;

public abstract class GameSimulation extends JPanel {
    protected volatile double m_currentScale = 1.0;
    protected volatile int m_logicalWidth = 800;
    protected volatile int m_logicalHeight = 600;

    protected final Robot m_robot = new Robot();
    protected final MovementController m_movementController = new MovementController();
    protected final LidarScanner m_lidarScanner = new LidarScanner();
    protected final java.util.List<SpaceObject> m_spaceObjects = Collections.synchronizedList(new java.util.ArrayList<>());

    protected BufferedImage m_scanMap;
    protected static final Color FOG_COLOR = new Color(35, 40, 50);
    protected static final Color CLEAR_COLOR = new Color(220, 225, 235);

    protected volatile plugin.RobotPlugin m_activePlugin = null;

    public void setRobotPlugin(plugin.RobotPlugin plugin) {
        this.m_activePlugin = plugin;
    }
    protected volatile String m_pluginPath = null;

    public String getPluginPath() {
        return m_pluginPath;
    }

    public void setPluginPath(String pluginPath) {
        this.m_pluginPath = pluginPath;
    }

    protected final logic.CollisionController m_collisionController = new logic.CollisionController();

    // Загружаем сохраненный топ при запуске
    protected final java.util.List<Integer> m_highScores = gui.WindowUtils.loadHighScores();
    protected volatile boolean m_isGameOver = false;

    protected final Timer m_timer = initTimer();

    private static Timer initTimer() {
        return new Timer("events generator", true);
    }

    protected void updateLogicalBounds() {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        double scaleX = (double) w / 800.0;
        double scaleY = (double) h / 600.0;

        boolean isMaximized = false;
        JInternalFrame parentFrame = (JInternalFrame) SwingUtilities.getAncestorOfClass(JInternalFrame.class, this);

        if (parentFrame != null) {
            isMaximized = parentFrame.isMaximum();
        }

        if (isMaximized) {
            m_currentScale = 0.8;
        } else {
            m_currentScale = Math.max(0.8, Math.min(Math.min(scaleX, scaleY), 1.5));
        }

        m_logicalWidth = (int) Math.ceil(w / m_currentScale);
        m_logicalHeight = (int) Math.ceil(h / m_currentScale);
    }

    protected void triggerLaserPulse() {
        if (!m_robot.isExploded) {
            m_lidarScanner.laserAlpha = 255;
            m_lidarScanner.laserProgress = 0.0;
        }
    }

    protected void onRedrawEvent() {
        EventQueue.invokeLater(this::repaint);
    }

    protected void checkAndResizeScanMap() {
        updateLogicalBounds();
        if (m_logicalWidth <= 0 || m_logicalHeight <= 0) return;

        if (m_scanMap == null) {
            m_scanMap = new BufferedImage(2560, 1600, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = m_scanMap.createGraphics();
            g.setColor(FOG_COLOR);
            g.fillRect(0, 0, m_scanMap.getWidth(), m_scanMap.getHeight());
            g.dispose();

            // Спавним робота строго на базе, заданной в модели
            m_robot.positionX = m_robot.baseX;
            m_robot.positionY = m_robot.baseY;

            m_robot.targetPositionX = (int) m_robot.positionX;
            m_robot.targetPositionY = (int) m_robot.positionY;
            clearSpawnZone();
            return;
        }

        if (m_logicalWidth > m_scanMap.getWidth() || m_logicalHeight > m_scanMap.getHeight()) {
            int newW = Math.max(m_logicalWidth, m_scanMap.getWidth());
            int newH = Math.max(m_logicalHeight, m_scanMap.getHeight());

            BufferedImage newMap = new BufferedImage(newW, newH, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = newMap.createGraphics();
            g.setColor(FOG_COLOR);
            g.fillRect(0, 0, newW, newH);
            g.drawImage(m_scanMap, 0, 0, null);
            g.dispose();

            m_scanMap = newMap;
        }
    }

    private boolean checkCargoInFog() {
        synchronized (m_robot.towedCargoList) {
            for (Robot.TowedItem item : m_robot.towedCargoList) {
                int cargoX = MathHelper.round(item.x);
                int cargoY = MathHelper.round(item.y);
                Color cargoColor = getPixelColor(cargoX, cargoY);

                if (isFogColor(cargoColor)) {
                    // Если хоть один бриллиант коснулся тумана — взрываем робота
                    m_robot.isExploded = true;
                    m_robot.explosionTimer = 0;
                    return true;
                }
            }
        }
        return false;
    }

    protected void clearSpawnZone() {
        if (m_scanMap == null) return;
        Graphics2D g = m_scanMap.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(CLEAR_COLOR);

        int radius = 70;
        int centerX = MathHelper.round(m_robot.positionX);
        int centerY = MathHelper.round(m_robot.positionY);
        g.fillOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
        g.dispose();

        if (m_spaceObjects.isEmpty()) {
            int attempts = 0;
            // Пытаемся заспавнить 15 объектов, пока не кончатся попытки
            while (m_spaceObjects.size() < 15 && attempts < 200) {
                attempts++;
                double astRadius = 20 + Math.random() * 30;
                double astX = Math.random() * 1200 + 100;
                double astY = Math.random() * 900 + 100;

                // Проверка: не слишком ли близко к роботу
                if (MathHelper.distance(astX, astY, m_robot.positionX, m_robot.positionY) < 150 + astRadius) {
                    continue;
                }

                // ПРОВЕРКА НАСЛАИВАНИЯ НА ДРУГИЕ ОБЪЕКТЫ
                boolean overlap = false;
                synchronized (m_spaceObjects) {
                    for (SpaceObject obj : m_spaceObjects) {
                        // Дистанция должна быть больше суммы радиусов + небольшой зазор
                        if (MathHelper.distance(astX, astY, obj.x, obj.y) < astRadius + obj.radius + 15) {
                            overlap = true;
                            break;
                        }
                    }
                }
                if (!overlap) {
                    m_spaceObjects.add(new SpaceObject(astX, astY, astRadius, SpaceObject.Type.ASTEROID));
                }
            }
        }
    }

    protected Color getPixelColor(int x, int y) {
        if (m_scanMap == null || x < 0 || x >= m_scanMap.getWidth() || y < 0 || y >= m_scanMap.getHeight()) {
            return FOG_COLOR;
        }
        return new Color(m_scanMap.getRGB(x, y));
    }

    protected boolean isFogColor(Color color) {
        return Math.abs(color.getRed() - FOG_COLOR.getRed()) < 10 &&
                Math.abs(color.getGreen() - FOG_COLOR.getGreen()) < 10 &&
                Math.abs(color.getBlue() - FOG_COLOR.getBlue()) < 10;
    }

    protected void resetRobot() {
        // Спавним робота на базе
        m_robot.positionX = m_robot.baseX;
        m_robot.positionY = m_robot.baseY;
        m_robot.direction = 0;
        m_robot.targetPositionX = (int) m_robot.positionX;
        m_robot.targetPositionY = (int) m_robot.positionY;
        m_robot.isExploded = false;
        m_robot.explosionTimer = 0;
        m_robot.towedCargoList.clear(); // Сбрасываем все грузы при взрыве
        m_robot.path.clear();
        m_lidarScanner.laserSmokes.clear();
        clearSpawnZone();
    }
    protected void restartGame() {
        m_robot.lives = 4;
        m_robot.score = 0;
        m_isGameOver = false;
        m_scanMap = null;
        m_spaceObjects.clear();
        resetRobot();
    }

    protected void onModelUpdateEvent() {
        m_lidarScanner.updateLaserAndSmokeAnimations();

        if (m_lidarScanner.laserAlpha > 0) {
            m_lidarScanner.updateScannerLogic(m_scanMap, m_robot, m_spaceObjects, m_logicalWidth, m_logicalHeight, CLEAR_COLOR);
        }

        if (handleExplosionState()) return;

        if (getWidth() <= 0 || getHeight() <= 0) return;
        checkAndResizeScanMap();

        checkFogAndAutoTriggerLaser();

        if (checkBoundaryCollisions()) return;

        if (checkCargoInFog()) return;

        if (m_activePlugin != null) {
            m_activePlugin.executeMovementLogic(m_robot, m_spaceObjects);
        } else {
            m_movementController.executeMovementLogic(m_robot, m_spaceObjects);
        }
        m_movementController.updateRobotPathHistory(m_robot);
    }

    private boolean handleExplosionState() {
        if (m_robot.isExploded) {
            // ВАЖНО: Если на тросе был груз, отбрасываем его на карту!
            if (!m_robot.towedCargoList.isEmpty()) {
                synchronized (m_spaceObjects) {
                    for (Robot.TowedItem item : m_robot.towedCargoList) {
                        item.obj.x = item.x; // Запоминаем точку, где груз оторвался
                        item.obj.y = item.y;
                        m_spaceObjects.add(item.obj); // Возвращаем кристалл в космос
                    }
                }
                m_robot.towedCargoList.clear(); // Теперь трос можно очистить
            }

            m_robot.explosionTimer++;
            if (m_robot.explosionTimer > view.GameRenderer.EXPLOSION_MAX_FRAMES) {
                m_robot.lives--;

                if (m_robot.lives <= 0) {
                    m_isGameOver = true;
                    registerScoreAndSave(); // Используем новый метод
                } else {
                    resetRobot(); // Обычный респаун
                }
            }
            return true;
        }
        return false;
    }

    private void checkFogAndAutoTriggerLaser() {
        int checkAheadDistance = 15;
        int aheadX = MathHelper.round(m_robot.positionX + checkAheadDistance * Math.cos(m_robot.direction));
        int aheadY = MathHelper.round(m_robot.positionY + checkAheadDistance * Math.sin(m_robot.direction));

        Color colorUnderRobot = getPixelColor(MathHelper.round(m_robot.positionX), MathHelper.round(m_robot.positionY));
        Color colorAheadRobot = getPixelColor(aheadX, aheadY);

        if (isFogColor(colorUnderRobot) || isFogColor(colorAheadRobot)) {
            if (m_lidarScanner.laserAlpha < 50) {
                m_lidarScanner.laserAlpha = 255;
                m_lidarScanner.laserProgress = 0.0;
            }
        }
    }

    private boolean checkBoundaryCollisions() {
        return m_collisionController.checkBoundaryCollisions(m_robot, m_logicalWidth, m_logicalHeight, m_spaceObjects);
    }

    protected void registerScoreAndSave() {
        m_highScores.add(m_robot.score);
        m_highScores.sort(java.util.Collections.reverseOrder());
        if (m_highScores.size() > 10) {
            m_highScores.remove(m_highScores.size() - 1);
        }
        gui.WindowUtils.saveHighScores(m_highScores); // Сохраняем в файл!
    }

    // Этот метод будет вызываться кнопкой "Переиграть" во время игры
    protected void forceRestart() {
        registerScoreAndSave(); // Записываем текущий счет как поражение
        restartGame();          // Перезапускаем мир
    }

}