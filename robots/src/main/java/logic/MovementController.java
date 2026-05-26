package logic;

import model.Robot;
import model.SpaceObject;
import utils.MathHelper;

import java.awt.Point;
import java.util.List;

public class MovementController {

    public void executeMovementLogic(Robot robot, List<SpaceObject> spaceObjects) {
        SpaceObject targetResource = null;
        double minDistance = Double.MAX_VALUE;

        // Проверяем, заполнен ли "поезд"
        boolean isFull = robot.towedCargoList.size() >= 3;

        // Если место еще есть, ищем ближайший ресурс
        if (!isFull) {
            synchronized (spaceObjects) {
                for (SpaceObject obj : spaceObjects) {
                    if (obj.type == SpaceObject.Type.RESOURCE) {
                        double dist = MathHelper.distance(robot.positionX, robot.positionY, obj.x, obj.y);
                        if (dist < minDistance) {
                            minDistance = dist;
                            targetResource = obj;
                        }
                    }
                }
            }
        }

        double currentTargetX = robot.targetPositionX;
        double currentTargetY = robot.targetPositionY;

        if (targetResource != null) {
            currentTargetX = targetResource.x;
            currentTargetY = targetResource.y;
        } else if (isFull) {
            // Принудительно направляем робота на динамическую базу
            currentTargetX = robot.baseX;
            currentTargetY = robot.baseY;
        }

        double distanceToTarget = MathHelper.distance(currentTargetX, currentTargetY, robot.positionX, robot.positionY);



        // Останавливаемся только если доехали до точки, заданной кликом (ресурсы собираются сами)
        if (distanceToTarget < 5 && targetResource == null) return;

        double targetAngle = MathHelper.angleTo(robot.positionX, robot.positionY, currentTargetX, currentTargetY);
        double forceX = Math.cos(targetAngle);
        double forceY = Math.sin(targetAngle);

        synchronized (spaceObjects) {
            for (SpaceObject obj : spaceObjects) {
                if (obj.type != SpaceObject.Type.RESOURCE) {
                    double dist = MathHelper.distance(robot.positionX, robot.positionY, obj.x, obj.y);
                    if (dist < 180) {
                        double avoidAngle = MathHelper.angleTo(obj.x, obj.y, robot.positionX, robot.positionY);
                        double power = (180 - dist) / 180.0;
                        forceX += Math.cos(avoidAngle) * power * 3.5;
                        forceY += Math.sin(avoidAngle) * power * 3.5;
                    }
                }
            }
        }

        double finalAngle = MathHelper.asNormalizedRadians(Math.atan2(forceY, forceX));
        double angleDiff = MathHelper.asNormalizedRadians(finalAngle - robot.direction);

        // Штраф за вес: 1 груз = /2, 2 груза = /3, 3 груза = /4 скорости
        int cargoCount = robot.towedCargoList.size();
        //double speedDivisor = 1.0 + cargoCount;
        double speedDivisor = 1.0 + (cargoCount * 0.3);

        double currentMaxVel = Robot.MAX_VELOCITY / speedDivisor;
        double currentMaxAngVel = Robot.MAX_ANGULAR_VELOCITY / speedDivisor;

        double velocity = currentMaxVel;
        double angularVelocity = (angleDiff > 0) ? currentMaxAngVel : -currentMaxAngVel;

        // Вычисляем радиус разворота (используем текущие лимиты)
        double R = currentMaxVel / currentMaxAngVel;

        // Центр окружности, которую мы сейчас описываем при текущем повороте
        double centerX = robot.positionX - (velocity / angularVelocity) * Math.sin(robot.direction);
        double centerY = robot.positionY + (velocity / angularVelocity) * Math.cos(robot.direction);

        // Дистанция от центра нашей дуги поворота до самой цели
        double distToTurnCenter = MathHelper.distance(currentTargetX, currentTargetY, centerX, centerY);

        // ЛОГИКА "КРЮКА":
        // Если цель внутри радиуса R, мы не сможем до нее довернуть — будем бесконечно кружить.
        if (distToTurnCenter < R) {
            // Выворачиваем руль в противоположную сторону, чтобы сделать петлю наружу
            angularVelocity = -angularVelocity;
        } else if (Math.abs(angleDiff) < 0.1) {
            // Если нос смотрит ровно на цель, перестаем вилять и едем прямо
            angularVelocity = 0;
        }

        moveRobot(robot, velocity, angularVelocity, 10);
    }

    public void moveRobot(Robot robot, double velocity, double angularVelocity, double duration) {
        // Лимит скорости от 0 (задний ход запрещен)
        velocity = MathHelper.applyLimits(velocity, 0.0, Robot.MAX_VELOCITY);
        angularVelocity = MathHelper.applyLimits(angularVelocity, -Robot.MAX_ANGULAR_VELOCITY, Robot.MAX_ANGULAR_VELOCITY);

        double newX, newY;

        if (Math.abs(angularVelocity) < 0.000001) {
            newX = robot.positionX + velocity * duration * Math.cos(robot.direction);
            newY = robot.positionY + velocity * duration * Math.sin(robot.direction);
        } else {
            newX = robot.positionX + velocity / angularVelocity * (Math.sin(robot.direction + angularVelocity * duration) - Math.sin(robot.direction));
            newY = robot.positionY - velocity / angularVelocity * (Math.cos(robot.direction + angularVelocity * duration) - Math.cos(robot.direction));
        }

        robot.positionX = newX;
        robot.positionY = newY;
        robot.direction = MathHelper.asNormalizedRadians(robot.direction + angularVelocity * duration);

        // --- ФИЗИКА ЦЕПОЧКИ ГРУЗОВ ---
        synchronized (robot.towedCargoList) {
            double leadX = robot.positionX - 15 * Math.cos(robot.direction);
            double leadY = robot.positionY - 15 * Math.sin(robot.direction);

            for (Robot.TowedItem item : robot.towedCargoList) {
                double dx = leadX - item.x;
                double dy = leadY - item.y;
                double distance = Math.sqrt(dx * dx + dy * dy);

                if (distance > Robot.TETHER_LENGTH) {
                    double pullForce = (distance - Robot.TETHER_LENGTH) * 0.1;
                    item.velX += (dx / distance) * pullForce;
                    item.velY += (dy / distance) * pullForce;
                }

                item.x += item.velX;
                item.y += item.velY;
                item.velX *= Robot.CARGO_DRAG;
                item.velY *= Robot.CARGO_DRAG;

                // 1. Механика раздавливания: груз влетел в робота
                double distToRobot = MathHelper.distance(robot.positionX, robot.positionY, item.x, item.y);
                if (distToRobot < 15 + item.obj.radius) {
                    robot.isExploded = true;
                    robot.explosionTimer = 0;
                    break;
                }

                leadX = item.x;
                leadY = item.y;
            }

            // 2. НОВАЯ МЕХАНИКА: Проверяем столкновение зеленых бриллиантов друг с другом
            if (!robot.isExploded && robot.towedCargoList.size() > 1) {
                for (int i = 0; i < robot.towedCargoList.size(); i++) {
                    Robot.TowedItem item1 = robot.towedCargoList.get(i);
                    for (int j = i + 1; j < robot.towedCargoList.size(); j++) {
                        Robot.TowedItem item2 = robot.towedCargoList.get(j);
                        double dist = MathHelper.distance(item1.x, item1.y, item2.x, item2.y);

                        // Если дистанция меньше суммы их радиусов — они столкнулись
                        if (dist < (item1.obj.radius + item2.obj.radius - 2)) { // -2 для небольшой погрешности
                            robot.isExploded = true;
                            robot.explosionTimer = 0;
                            return; // Прерываем всё, так как произошел взрыв
                        }
                    }
                }
            }
        }
    }

    public void updateRobotPathHistory(Robot robot) {
        if (!robot.isExploded) {
            int currentX = MathHelper.round(robot.positionX);
            int currentY = MathHelper.round(robot.positionY);

            synchronized (robot.path) {
                if (robot.path.isEmpty() || !robot.path.get(robot.path.size() - 1).equals(new Point(currentX, currentY))) {
                    robot.path.add(new Point(currentX, currentY));
                    if (robot.path.size() > 2000) {
                        robot.path.remove(0);
                    }
                }
            }
        }
    }
}