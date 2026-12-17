package model;

import util.PixelTheme;

/**
 * Bahaya pencemaran lingkungan yang dibuat oleh Litterer (di pantai) atau Polluter (di laut).
 */
public class PollutionThreat extends Entity implements Targetable {
    public enum Type {
        PLASTIC_BOTTLE("Botol Plastik", "plastic_bottle", TerrainZone.BEACH, 10, 2, 16),
        PLASTIC_BAG("Kantong Plastik", "plastic_bag", TerrainZone.BEACH, 10, 2, 16),
        USED_CAN("Kaleng Bekas", "used_can", TerrainZone.BEACH, 10, 2, 16),
        TRASH_PILE("Tumpukan Sampah", "trash_pile", TerrainZone.BEACH, 10, 4, 20),
        FLOATING_TRASH("Sampah Plastik Laut", "floating_trash", TerrainZone.OCEAN, 15, 3, 16),
        OIL_SPILL("Tumpahan Minyak", "oil_spill", TerrainZone.OCEAN, 20, 5, 20);

        public final String label;
        public final String spriteKey;
        public final TerrainZone zone;
        public final int score;
        public final int penaltyPercent;
        public final int nativeSize;

        Type(String label, String spriteKey, TerrainZone zone, int score, int penaltyPercent, int nativeSize) {
            this.label = label;
            this.spriteKey = spriteKey;
            this.zone = zone;
            this.score = score;
            this.penaltyPercent = penaltyPercent;
            this.nativeSize = nativeSize;
        }
    }

    private final Type type;
    private double bobPhase;

    public PollutionThreat(Type type, double x, double y, double bobSeed) {
        super(x, y, type.nativeSize * PixelTheme.SCALE, type.nativeSize * PixelTheme.SCALE);
        this.type = type;
        this.bobPhase = bobSeed;
    }

    public Type getType() {
        return type;
    }

    public int getPenaltyPercent() {
        return type.penaltyPercent;
    }

    public void update(double dt) {
        if (type.zone == TerrainZone.OCEAN) {
            bobPhase += dt * 3.0;
        }
    }

    public double getRenderOffsetY() {
        if (type.zone == TerrainZone.OCEAN) {
            return Math.sin(bobPhase) * 3.0;
        }
        return 0.0;
    }

    @Override
    public TerrainZone getZone() {
        return type.zone;
    }

    @Override
    public boolean isEnemyUnit() {
        return false;
    }

    @Override
    public int getScoreReward() {
        return type.score;
    }

    @Override
    public String getDisplayName() {
        return type.label;
    }

    @Override
    public String getSpriteKey() {
        return type.spriteKey;
    }
}
