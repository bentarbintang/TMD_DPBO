package model;

import java.awt.*;
import java.util.List;
import java.util.Random;

/**
 * Unit musuh yang dimunculkan oleh Bunker Destroyer, menjelajahi zonanya, dan menjatuhkan ancaman lingkungan.
 */
public abstract class DestroyerUnit extends CharacterUnit implements Targetable {
    private double patrolTimer = 0.0;
    private double litterTimer;
    private final double litterInterval;
    private final int defeatScore;

    protected DestroyerUnit(double x, double y, TerrainZone allowedZone, double speed,
                            double litterInterval, int defeatScore, double initialOffset) {
        super(x, y, allowedZone, speed);
        this.litterInterval = litterInterval;
        this.defeatScore = defeatScore;
        this.litterTimer = initialOffset;
    }

    /**
     * Memajukan timer patroli dan penjatuhan ancaman; mengembalikan {@link PollutionThreat} baru saat dijatuhkan.
     */
    public PollutionThreat updateDestroyer(double dt, ArenaMap map, List<CharacterUnit> allUnits,
                                           Random rng, boolean canSpawnThreat) {
        updateAnimation(dt);

        patrolTimer -= dt;
        if ((patrolTimer <= 0.0 || pathIndex >= path.size()) && actingTimer <= 0.0) {
            patrolTimer = 2.2 + rng.nextDouble() * 2.5;
            Point dest = map.getRandomValidCenter(allowedZone, rng, 3, ArenaMap.COLS - 4);
            setPath(map.findPath(x, y, dest.x, dest.y, allowedZone));
        }

        moveAlongPath(dt, map, allUnits);

        litterTimer += dt;
        if (litterTimer >= litterInterval) {
            litterTimer = 0.0;
            if (canSpawnThreat && map.getZoneAtPixel(x, y) == allowedZone
                    && !map.isBlocked((int) (y / ArenaMap.TILE), (int) (x / ArenaMap.TILE))) {
                triggerActing(0.40);
                return createThreatAt(x, y, rng);
            }
        }
        return null;
    }

    protected abstract PollutionThreat createThreatAt(double tx, double ty, Random rng);

    @Override
    public TerrainZone getZone() {
        return allowedZone;
    }

    @Override
    public boolean isEnemyUnit() {
        return true;
    }

    @Override
    public int getScoreReward() {
        return defeatScore;
    }
}
