package model;

public class SpaceObject {
    public enum Type { ASTEROID, DEBRIS, RESOURCE }
    public double x, y;
    public double radius;
    public Type type;

    public SpaceObject(double x, double y, double radius, Type type) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.type = type;
    }
}