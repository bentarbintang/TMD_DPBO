package model;

/**
 * Eco Warrior penyelam yang berpatroli di laut untuk membersihkan tumpahan minyak,
 * sampah plastik terapung, dan menghentikan Polluter.
 */
public class OceanCleaner extends EcoWarrior {
    public OceanCleaner(double x, double y, double speedBonusMultiplier) {
        super(x, y, TerrainZone.OCEAN, 90.0 * speedBonusMultiplier);
    }

    @Override
    public String getSpriteKey() {
        return "ocean_cleaner";
    }

    @Override
    public String getUnitTitle() {
        return "Pembersih Laut";
    }

    @Override
    public String getMismatchMessage() {
        return "Pembersih Laut hanya bertugas di laut! Pilih Pembersih Pantai untuk target pantai.";
    }
}
