package model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Robot {

    public volatile int lives = 4;

    public volatile double positionX = 100;
    public volatile double positionY = 100;
    public volatile double baseX = 400.0;
    public volatile double baseY = 300.0;
    public volatile double direction = 0;

    public volatile int targetPositionX = 150;
    public volatile int targetPositionY = 100;

    public final List<Point> path = Collections.synchronizedList(new ArrayList<>());

    public volatile boolean isExploded = false;
    public int explosionTimer = 0;
    public int escapeTimer = 0;

    // --- ПАРАМЕТРЫ БУКСИРОВКИ (ЦЕПОЧКА) ---
    public static class TowedItem {
        public SpaceObject obj;
        public double x, y, velX, velY;

        public long pickupTime;

        public TowedItem(SpaceObject obj, double x, double y) {
            this.obj = obj;
            this.x = x;
            this.y = y;
            this.velX = 0;
            this.velY = 0;
            this.pickupTime = System.currentTimeMillis(); // Фиксируем время сцепки
        }
    }

    public final List<TowedItem> towedCargoList = Collections.synchronizedList(new ArrayList<>());
    public volatile int score = 0; // Очки за доставленные грузы

    public static final double TETHER_LENGTH = 30.0;
    public static final double CARGO_DRAG = 0.98;

    public static final double MAX_VELOCITY = 0.1;
    public static final double MAX_ANGULAR_VELOCITY = 0.0016;

    public void setTargetPosition(Point p) {
        targetPositionX = p.x;
        targetPositionY = p.y;

        // Привязываем базу к новой целевой точке (зеленому маркеру)
        baseX = p.x;
        baseY = p.y;
    }
}