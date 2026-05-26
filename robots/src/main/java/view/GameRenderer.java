package view;

import logic.LidarScanner;
import model.Robot;
import model.SpaceObject;
import utils.MathHelper;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.util.List;

public class GameRenderer {
    public static final int EXPLOSION_MAX_FRAMES = 25;

    public void drawSpaceObjects(Graphics2D g2d, List<SpaceObject> spaceObjects) {
        synchronized (spaceObjects) {
            long time = System.currentTimeMillis();
            for (SpaceObject obj : spaceObjects) {
                int cx = MathHelper.round(obj.x);
                int cy = MathHelper.round(obj.y);
                int r = MathHelper.round(obj.radius);

                if (obj.type == SpaceObject.Type.ASTEROID) {
                    AffineTransform oldAst = g2d.getTransform();

                    // Вращаем строго вокруг центра астероида (cx, cy)
                    g2d.rotate((time * 0.0003 + obj.x * 0.01) % (Math.PI * 2), cx, cy);

                    g2d.setColor(new Color(90, 95, 105));
                    g2d.fillOval(cx - r, cy - r, r * 2, r * 2);
                    g2d.setColor(Color.DARK_GRAY);
                    g2d.drawOval(cx - r, cy - r, r * 2, r * 2);

                    g2d.setColor(new Color(70, 75, 85));
                    g2d.fillOval(cx - r / 2, cy - r / 3, r / 2, r / 2);
                    g2d.fillOval(cx + r / 4, cy + r / 4, r / 3, r / 3);

                    g2d.setTransform(oldAst);

                } else if (obj.type == SpaceObject.Type.DEBRIS) {
                    AffineTransform old = g2d.getTransform();
                    g2d.translate(cx, cy);
                    double rot = (obj.x * 13 + obj.y * 7 + time * 0.001) % (Math.PI * 2);
                    g2d.rotate(rot);

                    Polygon shard = new Polygon();
                    shard.addPoint(-r, -r / 2);
                    shard.addPoint(-r / 2, -r);
                    shard.addPoint(r / 2, -r / 2 + 2);
                    shard.addPoint(r, r / 3);
                    shard.addPoint(r / 3, r);
                    shard.addPoint(-r / 2, r / 2);

                    g2d.setColor(new Color(160, 50, 50));
                    g2d.fillPolygon(shard);
                    g2d.setColor(new Color(220, 90, 90));
                    g2d.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2d.drawPolygon(shard);
                    g2d.setStroke(new BasicStroke(1.0f));

                    g2d.setColor(new Color(80, 20, 20));
                    g2d.drawLine(-r / 2, 0, r / 2, r / 4);
                    g2d.drawRect(-r / 4, -r / 3, r / 3, r / 3);
                    g2d.setTransform(old);

                } else if (obj.type == SpaceObject.Type.RESOURCE) {
                    AffineTransform old = g2d.getTransform();
                    g2d.translate(cx, cy);
                    double rot = (time * 0.002 + obj.x) % (Math.PI * 2);
                    g2d.rotate(rot);

                    g2d.setColor(new Color(40, 255, 80, 40));
                    g2d.fillOval(-r - 4, -r - 4, (r + 4) * 2, (r + 4) * 2);

                    Polygon crystal = new Polygon();
                    crystal.addPoint(0, -r);
                    crystal.addPoint(r / 2 + 2, 0);
                    crystal.addPoint(0, r);
                    crystal.addPoint(-r / 2 - 2, 0);

                    g2d.setColor(new Color(20, 200, 70));
                    g2d.fillPolygon(crystal);
                    g2d.setColor(new Color(150, 255, 180));
                    g2d.drawPolygon(crystal);
                    g2d.drawLine(0, -r, 0, r);
                    g2d.drawLine(-r / 2 - 2, 0, r / 2 + 2, 0);
                    g2d.setTransform(old);
                }
            }
        }
    }

    public void drawLaserSmoke(Graphics2D g, List<LidarScanner.LaserSmoke> laserSmokes) {
        synchronized (laserSmokes) {
            for (LidarScanner.LaserSmoke smoke : laserSmokes) {
                g.setColor(new Color(100, 105, 115, smoke.alpha));
                fillOval(g, MathHelper.round(smoke.x), MathHelper.round(smoke.y), MathHelper.round(smoke.size), MathHelper.round(smoke.size));

                if (smoke.alpha > 40) {
                    g.setColor(new Color(255, 130, 80, smoke.alpha / 3));
                    fillOval(g, MathHelper.round(smoke.x), MathHelper.round(smoke.y), MathHelper.round(smoke.size / 2), MathHelper.round(smoke.size / 2));
                }
            }
        }
    }

    public void drawThickLaserRays(Graphics2D g, Robot robot, LidarScanner scanner, List<SpaceObject> spaceObjects, int logicalWidth, int logicalHeight) {
        int startX = MathHelper.round(robot.positionX);
        int startY = MathHelper.round(robot.positionY);

        g.setStroke(new BasicStroke(6.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(255, 75, 20, scanner.laserAlpha));

        double currentMaxRayDist = LidarScanner.SCAN_MAX_DISTANCE * scanner.laserProgress;

        for (int i = 0; i < LidarScanner.SCAN_RAYS_COUNT; i++) {
            double angleOffset = (LidarScanner.SCAN_RAYS_COUNT > 1)
                    ? -LidarScanner.SCAN_FOV / 2.0 + i * (LidarScanner.SCAN_FOV / (LidarScanner.SCAN_RAYS_COUNT - 1))
                    : 0;
            double rayAngle = robot.direction + angleOffset;

            int endX = MathHelper.round(startX + currentMaxRayDist * Math.cos(rayAngle));
            int endY = MathHelper.round(startY + currentMaxRayDist * Math.sin(rayAngle));

            for (double d = 0; d <= currentMaxRayDist; d += 5.0) {
                int checkX = MathHelper.round(startX + d * Math.cos(rayAngle));
                int checkY = MathHelper.round(startY + d * Math.sin(rayAngle));

                if (checkX <= 0 || checkX >= logicalWidth || checkY <= 0 || checkY >= logicalHeight) {
                    endX = checkX;
                    endY = checkY;
                    break;
                }

                boolean hitObstacle = false;
                synchronized (spaceObjects) {
                    for (SpaceObject obj : spaceObjects) {
                        if (MathHelper.distance(checkX, checkY, obj.x, obj.y) <= obj.radius) {
                            endX = checkX;
                            endY = checkY;
                            hitObstacle = true;
                            break;
                        }
                    }
                }
                if (hitObstacle) break;
            }

            g.drawLine(startX, startY, endX, endY);

            if (scanner.laserAlpha > 50) {
                AffineTransform oldAt = g.getTransform();
                g.translate(endX, endY);
                g.rotate(rayAngle);
                g.setColor(new Color(255, 255, 0, scanner.laserAlpha));

                int size = Math.max(1, MathHelper.round(8.0 * (scanner.laserAlpha / 255.0)));
                Polygon triangle = new Polygon();
                triangle.addPoint(size, 0);
                triangle.addPoint(-size, size / 2);
                triangle.addPoint(-size, -size / 2);
                g.fillPolygon(triangle);

                g.setTransform(oldAt);
                g.setColor(new Color(255, 75, 20, scanner.laserAlpha));
            }
        }
        g.setStroke(new BasicStroke(1.0f));
    }

    public void drawExplosion(Graphics2D g, int x, int y, int frame) {
        double progress = (double) frame / EXPLOSION_MAX_FRAMES;
        if (progress > 1.0) progress = 1.0;

        if (progress < 0.4) {
            int flashAlpha = (int) (255 * (1.0 - progress / 0.4));
            g.setColor(new Color(255, 255, 200, flashAlpha));
            fillOval(g, x, y, 60, 60);
        }

        int coreRadius = (int) (progress * 45);
        int coreAlpha = (int) (220 * (1.0 - progress));
        if (coreAlpha > 0) {
            g.setColor(new Color(255, 100, 0, coreAlpha));
            fillOval(g, x, y, coreRadius * 2, coreRadius * 2);
            g.setColor(new Color(255, 200, 0, coreAlpha));
            fillOval(g, x, y, coreRadius, coreRadius);
        }

        if (progress > 0.2) {
            double smokeProgress = (progress - 0.2) / 0.8;
            int smokeRadius = (int) (20 + smokeProgress * 40);
            int smokeAlpha = (int) (150 * (1.0 - smokeProgress));
            if (smokeAlpha > 0) {
                g.setColor(new Color(80, 85, 95, smokeAlpha));
                fillOval(g, x - 10, y - 5, smokeRadius, smokeRadius);
                fillOval(g, x + 8, y + 8, smokeRadius - 5, smokeRadius - 5);
                fillOval(g, x - 5, y + 12, smokeRadius - 2, smokeRadius - 2);
            }
        }

        int particleCount = 16;
        int maxDist = 80;
        int particleAlpha = (int) (255 * (1.0 - progress));

        if (particleAlpha > 0) {
            g.setColor(new Color(255, 220, 50, particleAlpha));
            for (int i = 0; i < particleCount; i++) {
                double angle = i * (2 * Math.PI / particleCount) + (i * 0.1);
                double speedFactor = 0.5 + (i % 3) * 0.25;
                double currentDist = progress * maxDist * speedFactor;
                int pX = MathHelper.round(x + currentDist * Math.cos(angle));
                int pY = MathHelper.round(y + currentDist * Math.sin(angle));
                int size = Math.max(2, (int) (6 * (1.0 - progress)));
                g.fillOval(pX - size / 2, pY - size / 2, size, size);
            }
        }

        int robotDebrisCount = 8;
        int maxRobotDist = 45;
        int debrisAlpha = (int) (255 * (1.0 - progress / 0.8));

        if (debrisAlpha > 0) {
            for (int i = 0; i < robotDebrisCount; i++) {
                double angle = i * (2 * Math.PI / robotDebrisCount) + (i * 0.3);
                double speedFactor = 0.4 + (i % 2) * 0.4;
                double currentDist = progress * maxRobotDist * speedFactor;
                int pX = MathHelper.round(x + currentDist * Math.cos(angle));
                int pY = MathHelper.round(y + currentDist * Math.sin(angle));
                int debrisSize = Math.max(3, (int) (8 * (1.0 - progress)));

                if (i % 4 == 0) {
                    g.setColor(new Color(255, 255, 255, debrisAlpha));
                } else {
                    g.setColor(new Color(255, 0, 255, debrisAlpha));
                }
                g.fillRect(pX - debrisSize / 2, pY - debrisSize / 2, debrisSize, debrisSize);
                g.setColor(new Color(0, 0, 0, debrisAlpha));
                g.drawRect(pX - debrisSize / 2, pY - debrisSize / 2, debrisSize, debrisSize);
            }
        }
    }

    public void drawRobot(Graphics2D g, int x, int y, double direction) {
        AffineTransform oldTransform = g.getTransform();
        g.rotate(direction, x, y);
        g.setColor(Color.MAGENTA);
        fillOval(g, x, y, 30, 10);
        g.setColor(Color.BLACK);
        drawOval(g, x, y, 30, 10);
        g.setColor(Color.WHITE);
        fillOval(g, x + 10, y, 5, 5);
        g.setColor(Color.BLACK);
        drawOval(g, x + 10, y, 5, 5);
        g.setTransform(oldTransform);
    }

    public void drawTowedCargo(Graphics2D g, Robot robot) {
        synchronized (robot.towedCargoList) {
            double leadX = robot.positionX - 15 * Math.cos(robot.direction);
            double leadY = robot.positionY - 15 * Math.sin(robot.direction);

            for (Robot.TowedItem item : robot.towedCargoList) {
                int cx = MathHelper.round(item.x);
                int cy = MathHelper.round(item.y);
                int tx = MathHelper.round(leadX);
                int ty = MathHelper.round(leadY);

                g.setColor(Color.LIGHT_GRAY);
                g.setStroke(new BasicStroke(2.0f));
                g.drawLine(tx, ty, cx, cy);
                g.setStroke(new BasicStroke(1.0f));

                int r = MathHelper.round(item.obj.radius);
                AffineTransform old = g.getTransform();
                g.translate(cx, cy);
                double rot = (System.currentTimeMillis() * 0.002 + item.obj.x) % (Math.PI * 2);
                g.rotate(rot);

                g.setColor(new Color(40, 255, 80, 40));
                fillOval(g, 0, 0, (r + 4) * 2, (r + 4) * 2);

                Polygon crystal = new Polygon();
                crystal.addPoint(0, -r);
                crystal.addPoint(r / 2 + 2, 0);
                crystal.addPoint(0, r);
                crystal.addPoint(-r / 2 - 2, 0);

                g.setColor(new Color(20, 200, 70));
                g.fillPolygon(crystal);
                g.setColor(new Color(150, 255, 180));
                g.drawPolygon(crystal);
                g.drawLine(0, -r, 0, r);
                g.drawLine(-r / 2 - 2, 0, r / 2 + 2, 0);

                g.setTransform(old);

                leadX = item.x;
                leadY = item.y;
            }
        }
    }

    public void drawTarget(Graphics2D g, int x, int y) {
        AffineTransform old = g.getTransform();
        g.translate(x, y);
        g.rotate(System.currentTimeMillis() * 0.0005); // Медленное вращение базы

        // Рисуем платформу базы
        g.setColor(new Color(60, 70, 90));
        Polygon base = new Polygon();
        base.addPoint(-60, -30); base.addPoint(-30, -60); base.addPoint(30, -60);
        base.addPoint(60, -30);  base.addPoint(60, 30);   base.addPoint(30, 60);
        base.addPoint(-30, 60);  base.addPoint(-60, 30);
        g.fillPolygon(base);
        g.setStroke(new BasicStroke(3.0f));
        g.setColor(new Color(100, 150, 255));
        g.drawPolygon(base);
        g.setStroke(new BasicStroke(1.0f));

        // Центральный маячок приема зеленых бриллиантов (тоже увеличен)
        g.setColor(new Color(20, 255, 100, 150));
        fillOval(g, 0, 0, 40, 40);
        g.setColor(Color.WHITE);
        drawOval(g, 0, 0, 16, 16);

        g.setTransform(old);
    }

    public static void fillOval(Graphics g, int centerX, int centerY, int diam1, int diam2) {
        g.fillOval(centerX - diam1 / 2, centerY - diam2 / 2, diam1, diam2);
    }

    public static void drawOval(Graphics g, int centerX, int centerY, int diam1, int diam2) {
        g.drawOval(centerX - diam1 / 2, centerY - diam2 / 2, diam1, diam2);
    }

    public void drawGameUI(Graphics2D g, Robot robot) {

        g.setColor(new Color(0, 0, 0, 180));
        g.fillRoundRect(10, 10, 200, 120, 15, 15);

        // Счет игры (теперь сверху)
        g.setColor(new Color(20, 255, 100));
        g.setFont(new Font("Consolas", Font.BOLD, 22));
        g.drawString("СЧЕТ: " + robot.score, 25, 40);

        // Жизни в виде сердечек
        int startX = 25;
        int startY = 55;
        for (int i = 0; i < 4; i++) {
            if (i < robot.lives) {
                g.setColor(new Color(255, 40, 60));
            } else {
                g.setColor(new Color(60, 20, 30)); // Потухшее сердце
            }
            drawHeart(g, startX + i * 35, startY, 20, 20);
        }

        // Кнопка рестарта во время игры
        g.setColor(new Color(200, 50, 50));
        g.fillRoundRect(25, 85, 120, 25, 8, 8);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Consolas", Font.BOLD, 14));
        g.drawString("ПЕРЕИГРАТЬ", 45, 103);

    }

    private void drawHeart(Graphics2D g, int x, int y, int width, int height) {
        int[] triangleX = { x - width / 2, x + width / 2, x };
        int[] triangleY = { y, y, y + height / 2 + 5 };
        g.fillOval(x - width / 2, y - height / 4, width / 2 + 1, height / 2 + 1);
        g.fillOval(x, y - height / 4, width / 2 + 1, height / 2 + 1);
        g.fillPolygon(triangleX, triangleY, 3);
    }

    public void drawHighScores(Graphics2D g, java.util.List<Integer> scores, int screenWidth) {
        int panelWidth = 150;
        int panelHeight = 260;
        int x = screenWidth - panelWidth - 10;

        g.setColor(new Color(0, 0, 0, 180));
        g.fillRoundRect(x, 10, panelWidth, panelHeight, 15, 15);

        g.setColor(Color.YELLOW);
        g.setFont(new Font("Consolas", Font.BOLD, 18));
        g.drawString("ТОП 10:", x + 15, 35);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Consolas", Font.PLAIN, 16));
        for (int i = 0; i < 10; i++) {
            String scoreTxt = (i < scores.size()) ? String.valueOf(scores.get(i)) : "---";
            g.drawString((i + 1) + ". " + scoreTxt, x + 15, 65 + i * 20);
        }
    }

    public void drawGameOverScreen(Graphics2D g, int width, int height, int finalScore) {
        g.setColor(new Color(0, 0, 0, 200));
        g.fillRect(0, 0, width, height);

        g.setColor(Color.RED);
        g.setFont(new Font("Consolas", Font.BOLD, 48));
        String goText = "КОНЕЦ ИГРЫ";
        int goWidth = g.getFontMetrics().stringWidth(goText);
        g.drawString(goText, width / 2 - goWidth / 2, height / 2 - 40);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Consolas", Font.PLAIN, 24));
        String scoreText = "Итоговый счет: " + finalScore;
        int scoreWidth = g.getFontMetrics().stringWidth(scoreText);
        g.drawString(scoreText, width / 2 - scoreWidth / 2, height / 2 + 10);

        // Кнопка переиграть
        int btnWidth = 200;
        int btnHeight = 50;
        int btnX = width / 2 - btnWidth / 2;
        int btnY = height / 2 + 50;

        g.setColor(new Color(40, 150, 60));
        g.fillRoundRect(btnX, btnY, btnWidth, btnHeight, 10, 10);
        g.setColor(Color.WHITE);
        g.drawRoundRect(btnX, btnY, btnWidth, btnHeight, 10, 10);

        g.setFont(new Font("Consolas", Font.BOLD, 20));
        String btnText = "ПЕРЕИГРАТЬ";
        int btnTextW = g.getFontMetrics().stringWidth(btnText);
        g.drawString(btnText, btnX + (btnWidth - btnTextW) / 2, btnY + 32);
    }
}