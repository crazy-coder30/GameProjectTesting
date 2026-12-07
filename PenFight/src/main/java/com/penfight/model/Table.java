package com.penfight.model;

/** The rectangular arena. Knows its size, spawn points and when a pen has left it. */
public class Table {

    public static final double DEFAULT_WIDTH = 1000;
    public static final double DEFAULT_HEIGHT = 560;

    private final double width;
    private final double height;

    public Table(double width, double height) {
        this.width = width;
        this.height = height;
    }

    public double getWidth()  { return width; }
    public double getHeight() { return height; }

    /** Symmetric spawn points: index 0 on the left, index 1 on the right. */
    public Vector2D getSpawnPoint(int playerIndex) {
        double x = (playerIndex == 0) ? width * 0.3 : width * 0.7;
        return new Vector2D(x, height / 2);
    }

    /** Each pen starts pointing at the opponent. */
    public double getSpawnAngle(int playerIndex) {
        return (playerIndex == 0) ? 0 : Math.PI;
    }

    /** True when the whole pen (its full capsule) is beyond the table edge. */
    public boolean isFullyOutside(Pen pen) {
        double distance = Geometry.segmentToRectDistance(pen.getTail(), pen.getTip(), width, height);
        return distance > pen.getRadius();
    }
}
