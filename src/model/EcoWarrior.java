package model;

import java.awt.*;
import java.util.List;
import java.util.Random;

/**
 * Unit Eco Warrior yang dikendalikan pemain untuk menangani target dalam zona medan yang ditetapkan.
 */
public abstract class EcoWarrior extends CharacterUnit {
    private Targetable assignedTarget;
    private double repathTimer = 0.0;
    private double idleWanderTimer = 1.2;

    protected EcoWarrior(double x, double y, TerrainZone allowedZone, double speed) {
        super(x, y, allowedZone, speed);
    }

    public Targetable getAssignedTarget() {
        return assignedTarget;
    }

    public boolean isIdle() {
        return assignedTarget == null || !assignedTarget.isActive();
    }

    public void assignTarget(Targetable target, ArenaMap map) {
        if (target == null || !target.isActive() || target.getZone() != allowedZone) {
            return;
        }
        this.assignedTarget = target;
        this.repathTimer = 0.0;
        setPath(map.findPath(x, y, target.getX(), target.getY(), allowedZone));
    }

    public void clearTarget() {
        this.assignedTarget = null;
        clearPath();
    }

    /**
     * Memperbarui navigasi dan pengejaran target Eco Warrior, lalu mengembalikan target yang telah tercapai.
     */
    public Targetable updateEco(double dt, ArenaMap map, List<CharacterUnit> allUnits, Random rng) {
        updateAnimation(dt);

        if (assignedTarget != null) {
            if (!assignedTarget.isActive()) {
                clearTarget();
            } else {
                double dist = Math.hypot(assignedTarget.getX() - x, assignedTarget.getY() - y);
                if (dist <= 30.0) {
                    Targetable completed = assignedTarget;
                    clearTarget();
                    triggerActing(0.45);
                    facingLeft = completed.getX() < x;
                    return completed;
                }
                // Segarkan jalur secara berkala saat mengejar unit Destroyer yang bergerak
                repathTimer += dt;
                if (repathTimer >= 0.35 || pathIndex >= path.size()) {
                    repathTimer = 0.0;
                    setPath(map.findPath(x, y, assignedTarget.getX(), assignedTarget.getY(), allowedZone));
                }
            }
        } else if (actingTimer <= 0.0) {
            // Patroli lembut dekat bunker/pantai saat menganggur
            idleWanderTimer -= dt;
            if (idleWanderTimer <= 0.0 && pathIndex >= path.size()) {
                idleWanderTimer = 2.0 + rng.nextDouble() * 2.5;
                Point pt = map.getRandomValidCenter(allowedZone, rng, 12, ArenaMap.COLS - 3);
                setPath(map.findPath(x, y, pt.x, pt.y, allowedZone));
            }
        }

        moveAlongPath(dt, map, allUnits);
        return null;
    }

    public abstract String getMismatchMessage();
}
