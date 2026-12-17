package model;

import util.PixelTheme;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Kelas dasar untuk unit bergerak animasi yang dibatasi zona, dengan navigasi BFS dan pengarah pemisahan.
 */
public abstract class CharacterUnit extends Entity {
    public enum ActionState {
        IDLE(0),
        MOVING(1),
        ACTING(2);

        public final int sheetRow;

        ActionState(int sheetRow) {
            this.sheetRow = sheetRow;
        }
    }

    protected final TerrainZone allowedZone;
    protected double speed;
    protected ActionState actionState = ActionState.IDLE;
    protected boolean facingLeft = false;

    protected double animTimer = 0.0;
    protected int animFrame = 0;
    protected double actingTimer = 0.0;

    protected List<Point> path = new ArrayList<>();
    protected int pathIndex = 0;

    protected CharacterUnit(double x, double y, TerrainZone allowedZone, double speed) {
        super(x, y, 16 * PixelTheme.SCALE, 16 * PixelTheme.SCALE);
        this.allowedZone = allowedZone;
        this.speed = speed;
    }

    public TerrainZone getAllowedZone() {
        return allowedZone;
    }

    public ActionState getActionState() {
        return actionState;
    }

    public boolean isFacingLeft() {
        return facingLeft;
    }

    public int getAnimRow() {
        return actionState.sheetRow;
    }

    public int getAnimCol() {
        return animFrame;
    }

    public void triggerActing(double duration) {
        this.actionState = ActionState.ACTING;
        this.actingTimer = duration;
        this.animFrame = 0;
        this.animTimer = 0.0;
    }

    protected void setPath(List<Point> newPath) {
        this.path = (newPath == null) ? new ArrayList<>() : new ArrayList<>(newPath);
        this.pathIndex = 0;
    }

    protected void clearPath() {
        this.path.clear();
        this.pathIndex = 0;
    }

    protected void updateAnimation(double dt) {
        animTimer += dt;
        double frameDuration = switch (actionState) {
            case IDLE -> 0.30;
            case MOVING -> 0.15;
            case ACTING -> 0.12;
        };
        if (animTimer >= frameDuration) {
            animTimer -= frameDuration;
            animFrame = (animFrame + 1) % 4;
        }
        if (actingTimer > 0.0) {
            actingTimer -= dt;
            if (actingTimer <= 0.0) {
                actingTimer = 0.0;
                actionState = (pathIndex < path.size()) ? ActionState.MOVING : ActionState.IDLE;
            }
        }
    }

    /**
     * Menggerakkan unit mengikuti jalur titik tujuan sambil menerapkan pemisahan lembut dan batas zona ketat.
     */
    protected void moveAlongPath(double dt, ArenaMap map, List<? extends CharacterUnit> neighbors) {
        if (actingTimer > 0.0) {
            return;
        }

        double vx = 0.0;
        double vy = 0.0;

        if (pathIndex < path.size()) {
            Point wp = path.get(pathIndex);
            double dx = wp.x - x;
            double dy = wp.y - y;
            double dist = Math.hypot(dx, dy);
            if (dist < 6.0) {
                pathIndex++;
            } else {
                vx = (dx / dist) * speed;
                vy = (dy / dist) * speed;
                if (Math.abs(dx) > 2.0) {
                    facingLeft = dx < 0;
                }
            }
        }

        // Pengarah pemisahan lembut untuk mencegah unit bertumpuk
        double sepX = 0.0;
        double sepY = 0.0;
        double minSep = 30.0;
        for (CharacterUnit other : neighbors) {
            if (other == this || !other.isActive() || other.getAllowedZone() != allowedZone) {
                continue;
            }
            double dx = x - other.x;
            double dy = y - other.y;
            double d = Math.hypot(dx, dy);
            if (d > 0.01 && d < minSep) {
                double push = ((minSep - d) / minSep) * 48.0;
                sepX += (dx / d) * push;
                sepY += (dy / d) * push;
            }
        }

        double totalVx = vx + sepX;
        double totalVy = vy + sepY;

        if (Math.hypot(vx, vy) > 1.0) {
            actionState = ActionState.MOVING;
        } else {
            actionState = ActionState.IDLE;
        }

        applyConstrainedDelta(totalVx * dt, totalVy * dt, map);
    }

    private void applyConstrainedDelta(double dx, double dy, ArenaMap map) {
        double nx = clampWorldX(x + dx);
        double ny = clampWorldY(y + dy);

        if (isPositionValid(nx, y, map)) {
            x = nx;
        }
        if (isPositionValid(x, ny, map)) {
            y = ny;
        }
    }

    private boolean isPositionValid(double px, double py, ArenaMap map) {
        int col = (int) (px / ArenaMap.TILE);
        int row = (int) (py / ArenaMap.TILE);
        return map.isWalkableForZone(row, col, allowedZone);
    }

    private double clampWorldX(double px) {
        double margin = 20.0;
        return Math.max(margin, Math.min(PixelTheme.ARENA_WIDTH - margin, px));
    }

    private double clampWorldY(double py) {
        double margin = 20.0;
        return Math.max(margin, Math.min(PixelTheme.ARENA_HEIGHT - margin, py));
    }

    public abstract String getUnitTitle();
}
