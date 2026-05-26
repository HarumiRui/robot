package logic;

import model.Robot;
import model.SpaceObject;
import utils.MathHelper;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LidarScanner {
    public static final int SCAN_RAYS_COUNT = 5;
    public static final double SCAN_MAX_DISTANCE = 250.0;
    public static final double SCAN_FOV = Math.toRadians(90);

    public volatile int laserAlpha = 0;
    public volatile double laserProgress = 0.0;
    public static final int LASER_FADE_SPEED = 8;
    public static final double LASER_SPEED = 0.08;

    public static class LaserSmoke {
        public double x, y, size;
        public int alpha;
        public double vx, vy;

        public LaserSmoke(double x, double y, double size) {
            this.x = x;
            this.y = y;
            this.size = size;
            this.alpha = 180;
            this.vx = (Math.random() - 0.5) * 0.5;
            this.vy = -Math.random() * 0.4 - 0.2;
        }
    }

    public final List<LaserSmoke> laserSmokes = Collections.synchronizedList(new ArrayList<>());

    public void updateLaserAndSmokeAnimations() {
        if (laserAlpha > 0) {
            laserAlpha = Math.max(0, laserAlpha - LASER_FADE_SPEED);
            if (laserProgress < 1.0) {
                laserProgress = Math.min(1.0, laserProgress + LASER_SPEED);
            }
        }

        synchronized (laserSmokes) {
            for (int i = laserSmokes.size() - 1; i >= 0; i--) {
                LaserSmoke smoke = laserSmokes.get(i);
                smoke.x += smoke.vx;
                smoke.y += smoke.vy;
                smoke.size += 0.4;
                smoke.alpha = Math.max(0, smoke.alpha - 4);
                if (smoke.alpha <= 0) {
                    laserSmokes.remove(i);
                }
            }
        }
    }

    public void updateScannerLogic(BufferedImage scanMap, Robot robot, List<SpaceObject> spaceObjects, int logicalWidth, int logicalHeight, Color clearColor) {
        if (scanMap == null || logicalWidth <= 0 || logicalHeight <= 0) return;

        Graphics2D mapG = scanMap.createGraphics();
        mapG.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        mapG.setColor(clearColor);
        mapG.setStroke(new BasicStroke(24.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        int startX = MathHelper.round(robot.positionX);
        int startY = MathHelper.round(robot.positionY);
        double currentMaxRayDist = SCAN_MAX_DISTANCE * laserProgress;

        for (int i = 0; i < SCAN_RAYS_COUNT; i++) {
            double angleOffset = (SCAN_RAYS_COUNT > 1) ? -SCAN_FOV / 2.0 + i * (SCAN_FOV / (SCAN_RAYS_COUNT - 1)) : 0;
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

            mapG.drawLine(startX, startY, endX, endY);

            if (laserAlpha > 100 && currentMaxRayDist > 5) {
                if (Math.random() < 0.3) {
                    laserSmokes.add(new LaserSmoke(endX, endY, 6 + Math.random() * 6));
                }
            }
        }
        mapG.dispose();
    }
}