package model;

/**
 * Kontrak polimorfik untuk musuh dan bahaya lingkungan yang dapat diklik pemain.
 */
public interface Targetable {
    double getX();
    double getY();
    boolean isActive();
    TerrainZone getZone();
    boolean isEnemyUnit();
    int getScoreReward();
    String getDisplayName();
    boolean contains(double px, double py, int padding);
}
