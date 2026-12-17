package model;

import java.util.Random;

/**
 * Musuh pengelana pasir yang menjatuhkan botol plastik, kantong, kaleng, dan tumpukan sampah di pantai.
 */
public class Litterer extends DestroyerUnit {
    public Litterer(double x, double y, Random rng) {
        super(x, y, TerrainZone.BEACH, 56.0, 6.8, 20, 2.5 + rng.nextDouble() * 2.5);
    }

    @Override
    protected PollutionThreat createThreatAt(double tx, double ty, Random rng) {
        int roll = rng.nextInt(10);
        PollutionThreat.Type type;
        if (roll < 3) type = PollutionThreat.Type.PLASTIC_BOTTLE;
        else if (roll < 6) type = PollutionThreat.Type.PLASTIC_BAG;
        else if (roll < 8) type = PollutionThreat.Type.USED_CAN;
        else type = PollutionThreat.Type.TRASH_PILE;
        return new PollutionThreat(type, tx, ty, rng.nextDouble() * 6.28);
    }

    @Override
    public String getSpriteKey() {
        return "litterer";
    }

    @Override
    public String getUnitTitle() {
        return "Pembuang Sampah";
    }

    @Override
    public String getDisplayName() {
        return "Pembuang Sampah";
    }
}
