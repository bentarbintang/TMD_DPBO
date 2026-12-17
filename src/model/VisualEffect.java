package model;

import util.PixelTheme;

/**
 * Efek piksel animasi empat frame beserta teks nilai atau status terapung opsional.
 */
public class VisualEffect {
    private final String sheetKey;
    private final double x;
    private final double y;
    private final String popupText;
    private final boolean warning;
    private double elapsed = 0.0;
    private final double duration;

    public VisualEffect(String sheetKey, double x, double y, String popupText, boolean warning, double duration) {
        this.sheetKey = sheetKey;
        this.x = x;
        this.y = y;
        this.popupText = popupText;
        this.warning = warning;
        this.duration = duration;
    }

    public void update(double dt) {
        elapsed += dt;
    }

    public boolean isFinished() {
        return elapsed >= duration;
    }

    public String getSheetKey() {
        return sheetKey;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public String getPopupText() {
        return popupText;
    }

    public boolean isWarning() {
        return warning;
    }

    public double getProgress() {
        return Math.min(1.0, elapsed / duration);
    }

    public int getFrameIndex() {
        int idx = (int) (getProgress() * 4);
        return Math.max(0, Math.min(3, idx));
    }

    public int getDrawSize() {
        return 16 * PixelTheme.SCALE;
    }
}
