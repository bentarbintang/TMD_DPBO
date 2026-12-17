package model;

import util.PixelTheme;

/**
 * Bunker markas yang secara otomatis menghasilkan unit pantai atau laut pada interval yang dapat diatur.
 */
public class Bunker extends Entity {
    public enum Faction {
        ECO_WARRIOR,
        DESTROYER
    }

    private final Faction faction;
    private double spawnIntervalSeconds;
    private double spawnTimer = 0.0;
    private boolean nextIsOcean = false;
    private int maxBeachUnits;
    private int maxOceanUnits;

    public Bunker(Faction faction, double x, double y, double spawnIntervalSeconds, int maxPerZone) {
        super(x, y, 32 * PixelTheme.SCALE, 32 * PixelTheme.SCALE);
        this.faction = faction;
        this.spawnIntervalSeconds = spawnIntervalSeconds;
        this.maxBeachUnits = maxPerZone;
        this.maxOceanUnits = maxPerZone;
        // Mulai hampir siap agar arena segera aktif
        this.spawnTimer = spawnIntervalSeconds * 0.72;
    }

    public Faction getFaction() {
        return faction;
    }

    public double getSpawnIntervalSeconds() {
        return spawnIntervalSeconds;
    }

    public void setSpawnIntervalSeconds(double spawnIntervalSeconds) {
        this.spawnIntervalSeconds = Math.max(1.5, spawnIntervalSeconds);
    }

    public double getSpawnProgress() {
        return Math.min(1.0, spawnTimer / spawnIntervalSeconds);
    }

    public void setMaxUnitsPerZone(int maxUnits) {
        this.maxBeachUnits = Math.max(1, maxUnits);
        this.maxOceanUnits = Math.max(1, maxUnits);
    }

    /**
     * Memajukan timer produksi dan mengembalikan {@code TerrainZone.BEACH} atau {@code TerrainZone.OCEAN}
     * ketika unit baru harus muncul, atau {@code null} jika belum.
     */
    public TerrainZone tickProduction(double dt, int currentBeachCount, int currentOceanCount) {
        boolean canBeach = currentBeachCount < maxBeachUnits;
        boolean canOcean = currentOceanCount < maxOceanUnits;
        if (!canBeach && !canOcean) {
            return null;
        }

        spawnTimer += dt;
        if (spawnTimer < spawnIntervalSeconds) {
            return null;
        }
        spawnTimer = 0.0;

        TerrainZone chosen;
        if (nextIsOcean && canOcean) {
            chosen = TerrainZone.OCEAN;
        } else if (!nextIsOcean && canBeach) {
            chosen = TerrainZone.BEACH;
        } else if (canBeach) {
            chosen = TerrainZone.BEACH;
        } else {
            chosen = TerrainZone.OCEAN;
        }
        nextIsOcean = !nextIsOcean;
        return chosen;
    }

    @Override
    public String getSpriteKey() {
        return faction == Faction.ECO_WARRIOR ? "bunker_eco" : "bunker_destroyer";
    }

    public void reset() {
        this.spawnTimer = 0.0;
        // Jika kamu punya variabel boolean untuk gantian spawn Pantai/Laut (misal: nextBeach),
        // kamu juga bisa meresetnya di sini, contoh:
        // this.nextBeach = true;
    }
}
