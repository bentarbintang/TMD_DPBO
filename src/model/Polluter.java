package model;

import java.util.Random;

/**
 * Musuh pengelana laut yang membuang tumpahan minyak dan sampah plastik terapung ke laut.
 */
public class Polluter extends DestroyerUnit {
    public Polluter(double x, double y, Random rng) {
        super(x, y, TerrainZone.OCEAN, 52.0, 7.4, 25, 3.0 + rng.nextDouble() * 2.5);
    }

    @Override
    protected PollutionThreat createThreatAt(double tx, double ty, Random rng) {
        PollutionThreat.Type type = (rng.nextInt(10) < 5)
                ? PollutionThreat.Type.OIL_SPILL
                : PollutionThreat.Type.FLOATING_TRASH;
        return new PollutionThreat(type, tx, ty, rng.nextDouble() * 6.28);
    }

    @Override
    public String getSpriteKey() {
        return "polluter";
    }

    @Override
    public String getUnitTitle() {
        return "Pencemar";
    }

    @Override
    public String getDisplayName() {
        return "Pencemar";
    }
}
