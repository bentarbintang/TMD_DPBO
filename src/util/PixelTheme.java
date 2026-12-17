package util;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

/**
 * Palet seni piksel pesisir, tipografi, dan pembantu gaya Swing bersama.
 */
public final class PixelTheme {
    public static final int NATIVE_TILE = 16;
    public static final int SCALE = 3;
    public static final int TILE_SIZE = NATIVE_TILE * SCALE; // 48 px

    public static final int GRID_COLS = 24;
    public static final int GRID_ROWS = 13;
    public static final int ARENA_WIDTH = GRID_COLS * TILE_SIZE;  // 1152 px
    public static final int ARENA_HEIGHT = GRID_ROWS * TILE_SIZE; // 624 px
    public static final int HUD_HEIGHT = 64;
    public static final int WINDOW_WIDTH = ARENA_WIDTH;
    public static final int WINDOW_HEIGHT = ARENA_HEIGHT + HUD_HEIGHT; // 688 px

    // Warna UI yang diselaraskan dengan Spritewell
    public static final Color INK_DARK = new Color(15, 17, 34);
    public static final Color DEEP_TEAL = new Color(31, 110, 102);
    public static final Color OCEAN_TEAL = new Color(42, 157, 143);
    public static final Color SURF_CYAN = new Color(94, 224, 200);
    public static final Color FOAM_LIGHT = new Color(180, 245, 230);
    public static final Color SAND_DARK = new Color(184, 146, 90);
    public static final Color SAND_MID = new Color(232, 204, 142);
    public static final Color SAND_LIGHT = new Color(255, 242, 196);
    public static final Color ECO_GREEN = new Color(63, 138, 67);
    public static final Color ECO_BRIGHT = new Color(124, 196, 90);
    public static final Color DANGER_RED = new Color(216, 82, 90);
    public static final Color DANGER_DARK = new Color(150, 40, 52);
    public static final Color GOLD = new Color(255, 214, 107);
    public static final Color PANEL_CREAM = new Color(255, 246, 218, 250);
    public static final Color HUD_BG = new Color(18, 34, 48, 242);

    public static final Font FONT_TITLE = new Font("Monospaced", Font.BOLD, 38);
    public static final Font FONT_SUBTITLE = new Font("Monospaced", Font.BOLD, 16);
    public static final Font FONT_HEADER = new Font("Monospaced", Font.BOLD, 18);
    public static final Font FONT_BODY = new Font("Monospaced", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font("Monospaced", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Monospaced", Font.BOLD, 11);

    private PixelTheme() {
    }

    public static Border pixelBorder(Color outer, Color inner, int padV, int padH) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(outer, 3),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(inner, 2),
                        BorderFactory.createEmptyBorder(padV, padH, padV, padH)
                )
        );
    }

    public static JButton createButton(String text, Color bg, Color hoverBg, Color fg) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Color fill = getModel().isPressed() ? bg.darker()
                        : (getModel().isRollover() ? hoverBg : bg);
                g2.setColor(fill);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Sorotan atas tajam dan bayangan bawah untuk bevel tombol retro
                g2.setColor(new Color(255, 255, 255, 70));
                g2.fillRect(3, 3, getWidth() - 6, 3);
                g2.setColor(new Color(0, 0, 0, 75));
                g2.fillRect(3, getHeight() - 6, getWidth() - 6, 3);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setFocusPainted(false);
        btn.setForeground(fg);
        btn.setFont(FONT_BODY_BOLD);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INK_DARK, 3),
                BorderFactory.createEmptyBorder(8, 18, 8, 18)
        ));
        return btn;
    }
}
