package logic;

import model.Robot;
import model.SpaceObject;
import utils.MathHelper;
import java.util.List;

public class CollisionController {

    public boolean checkBoundaryCollisions(Robot m_robot, int m_logicalWidth, int m_logicalHeight, List<SpaceObject> m_spaceObjects) {
        if (m_robot.positionX <= 15 || m_robot.positionX >= m_logicalWidth - 15 ||
                m_robot.positionY <= 15 || m_robot.positionY >= m_logicalHeight - 15) {
            m_robot.isExploded = true;
            m_robot.explosionTimer = 0;
            return true;
        }

        // 2. Проверка границ карты ДЛЯ ГРУЗОВ (если прицеп вылетел за край)
        synchronized (m_robot.towedCargoList) {
            for (Robot.TowedItem item : m_robot.towedCargoList) {
                if (item.x <= 15 || item.x >= m_logicalWidth - 15 ||
                        item.y <= 15 || item.y >= m_logicalHeight - 15) {
                    m_robot.isExploded = true;
                    m_robot.explosionTimer = 0;
                    return true;
                }
            }
        }

        // ПРОВЕРКА БАЗЫ
        double distToBase = MathHelper.distance(m_robot.positionX, m_robot.positionY, m_robot.baseX, m_robot.baseY);
        if (distToBase <= 15 && !m_robot.towedCargoList.isEmpty()) {
            for (Robot.TowedItem item : m_robot.towedCargoList) {
                long timeTaken = System.currentTimeMillis() - item.pickupTime;

                // Базовая награда: 100. Если донес быстрее 15 секунд (15000 мс) — даем бонус до +150 очков.
                int points = 100;
                if (timeTaken < 15000) {
                    points += (int) ((15000 - timeTaken) / 100);
                }
                m_robot.score += points;
            }
            m_robot.towedCargoList.clear();
        }

        // 4. Столкновения с объектами (астероиды, обломки, ресурсы)
        synchronized (m_spaceObjects) {
            for (int i = m_spaceObjects.size() - 1; i >= 0; i--) {
                SpaceObject obj = m_spaceObjects.get(i);

                // --- А. Проверяем, не врезался ли ГРУЗ в опасность (серые обломки и астероиды) ---
                if (obj.type != SpaceObject.Type.RESOURCE) {
                    boolean cargoCollided = false;
                    synchronized (m_robot.towedCargoList) {
                        for (Robot.TowedItem item : m_robot.towedCargoList) {
                            // Сравниваем дистанцию между грузом и опасным объектом (с учетом их радиусов)
                            if (MathHelper.distance(item.x, item.y, obj.x, obj.y) <= (item.obj.radius + obj.radius - 2)) {
                                cargoCollided = true;
                                break;
                            }
                        }
                    }
                    if (cargoCollided) {
                        m_robot.isExploded = true;
                        m_robot.explosionTimer = 0;
                        return true; // Взрыв из-за груза
                    }
                }

                // --- Б. Стандартная проверка столкновения САМОГО РОБОТА ---
                double distToRobot = MathHelper.distance(m_robot.positionX, m_robot.positionY, obj.x, obj.y);

                if (distToRobot <= (obj.radius + 12)) {
                    if (obj.type == SpaceObject.Type.RESOURCE) {
                        if (m_robot.towedCargoList.size() < 3) {
                            double attachX = m_robot.positionX;
                            double attachY = m_robot.positionY;

                            if (!m_robot.towedCargoList.isEmpty()) {
                                Robot.TowedItem last = m_robot.towedCargoList.get(m_robot.towedCargoList.size() - 1);
                                attachX = last.x;
                                attachY = last.y;
                            }

                            double spawnX = attachX - Robot.TETHER_LENGTH * Math.cos(m_robot.direction);
                            double spawnY = attachY - Robot.TETHER_LENGTH * Math.sin(m_robot.direction);

                            m_robot.towedCargoList.add(new Robot.TowedItem(obj, spawnX, spawnY));
                            m_spaceObjects.remove(i);
                        }
                    } else {
                        // Робот сам врезался в астероид или обломок
                        m_robot.isExploded = true;
                        m_robot.explosionTimer = 0;
                        return true;
                    }
                }
            }
        }
        return false;
    }
}