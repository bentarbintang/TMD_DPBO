package model;

/**
 * Lencana pencapaian khusus yang dapat dibuka selama permainan.
 */
public enum AchievementBadge {
    FIRST_CLEANUP("Pembersihan Pertama", "Bersihkan ancaman lingkungan pertama"),
    OCEAN_PROTECTOR("Pelindung Laut", "Bersihkan 20 ancaman laut"),
    BEACH_GUARDIAN("Penjaga Pantai", "Bersihkan 20 sampah pantai"),
    DESTROYER_HUNTER("Pemburu Destroyer", "Lumpuhkan 10 musuh Destroyer"),
    PERFECT_GUARDIAN("Penjaga Sempurna", "Menang dengan kebersihan pantai >= 90%");

    private final String title;
    private final String description;

    AchievementBadge(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }
}
