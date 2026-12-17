package model;

/**
 * Eco Warrior penghuni pasir yang dilengkapi alat pemungut sampah untuk membersihkan sampah pantai dan melawan Litterer.
 */
public class BeachCleaner extends EcoWarrior {
    public BeachCleaner(double x, double y, double speedBonusMultiplier) {
        super(x, y, TerrainZone.BEACH, 94.0 * speedBonusMultiplier);
    }

    @Override
    public String getSpriteKey() {
        return "beach_cleaner";
    }

    @Override
    public String getUnitTitle() {
        return "Pembersih Pantai";
    }

    @Override
    public String getMismatchMessage() {
        return "Pembersih Pantai hanya bertugas di pantai! Pilih Pembersih Laut untuk target laut.";
    }
}
