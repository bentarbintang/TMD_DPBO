package model;

/**
 * Kelas dasar untuk semua objek berposisi dalam arena pesisir.
 */
public abstract class Entity {
    protected double x;
    protected double y;
    protected final int width;
    protected final int height;
    protected boolean active = true;

    protected Entity(double x, double y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        this.active = false;
    }

    public boolean contains(double px, double py, int padding) {
        double halfW = width / 2.0 + padding;
        double halfH = height / 2.0 + padding;
        return Math.abs(px - x) <= halfW && Math.abs(py - y) <= halfH;
    }

    public double distanceTo(Entity other) {
        return Math.hypot(this.x - other.x, this.y - other.y);
    }

    public abstract String getSpriteKey();
}
