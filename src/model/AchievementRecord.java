package model;

/**
 * Merepresentasikan baris pencapaian permanen pemain dalam tabel MySQL {@code tachievement}.
 * <p>
 * Catatan pemetaan kolom untuk Beach Eco Warrior:
 * - {@code destroyer}: total musuh Litterer dan Polluter yang dikalahkan.
 * - {@code fire}: adaptasi kolom pemadaman kebakaran DPBO untuk menghitung total
 *   ancaman pencemaran lingkungan yang dibersihkan (sampah pantai + laut dan tumpahan minyak).
 * - {@code achievement}: total skor pencapaian kumulatif yang diperoleh lintas sesi.
 */
public class AchievementRecord {
    private final String username;
    private int destroyer;
    private int fire;
    private int achievement;

    public AchievementRecord(String username, int destroyer, int fire, int achievement) {
        this.username = username;
        this.destroyer = destroyer;
        this.fire = fire;
        this.achievement = achievement;
    }

    public String getUsername() {
        return username;
    }

    public int getDestroyer() {
        return destroyer;
    }

    public int getFire() {
        return fire;
    }

    public int getAchievement() {
        return achievement;
    }

    public void addSessionStats(int addedDestroyer, int addedPollutionCleaned, int addedScore) {
        this.destroyer += addedDestroyer;
        this.fire += addedPollutionCleaned;
        this.achievement += addedScore;
    }

    /**
     * Manfaat kemajuan berdasarkan skor pencapaian permanen (sesuai spesifikasi DPBO).
     */
    public String getRankTitle() {
        if (achievement >= 1000) return "Komandan Ekologi";
        if (achievement >= 500) return "Penjaga Ombak";
        if (achievement >= 200) return "Pramuka Pesisir";
        return "Kadet Pantai";
    }

    public double getSpeedBonusMultiplier() {
        if (achievement >= 1000) return 1.15;
        if (achievement >= 500) return 1.10;
        if (achievement >= 200) return 1.05;
        return 1.00;
    }
}
