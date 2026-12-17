package util;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Pemuat sprite dan set ubin utama dengan penskalaan tetangga terdekat serta pencarian autotile Spritewell.
 */
public class AssetManager {
    private static AssetManager instance;

    private final Map<String, BufferedImage> cache = new HashMap<>();
    private final Map<Integer, BufferedImage> shoreTiles = new HashMap<>();
    private final Map<String, BufferedImage[][]> sheetCache = new HashMap<>();

    // Bitmask 8-bit 47 ubin -> indeks Spritewell shore_XX_1.png
    // Bit: U=1, TL=2, T=4, BD=8, B=16, BL=32, L=64, KB=128
    private static final int[] MASK_TO_SHORE_INDEX = new int[256];
    static {
        for (int i = 0; i < 256; i++) {
            MASK_TO_SHORE_INDEX[i] = 46; // air terbuka bawaan
        }
        int[][] pairs = {
            {0, 0}, {1, 1}, {4, 2}, {5, 3}, {7, 4}, {16, 5}, {17, 6}, {20, 7},
            {21, 8}, {23, 9}, {28, 10}, {29, 11}, {31, 12}, {64, 13}, {65, 14},
            {68, 15}, {69, 16}, {71, 17}, {80, 18}, {81, 19}, {84, 20}, {85, 21},
            {87, 22}, {92, 23}, {93, 24}, {95, 25}, {112, 26}, {113, 27}, {116, 28},
            {117, 29}, {119, 30}, {124, 31}, {125, 32}, {127, 33}, {193, 34},
            {197, 35}, {199, 36}, {209, 37}, {213, 38}, {215, 39}, {221, 40},
            {223, 41}, {241, 42}, {245, 43}, {247, 44}, {253, 45}, {255, 46}
        };
        for (int[] p : pairs) {
            MASK_TO_SHORE_INDEX[p[0]] = p[1];
        }
    }

    private AssetManager() {
        preloadAll();
    }

    public static synchronized AssetManager getInstance() {
        if (instance == null) {
            instance = new AssetManager();
        }
        return instance;
    }

    private void preloadAll() {
        // Ubin medan (16x16 -> 48x48)
        loadScaled("grass_01", "terrain/tiles/grass_01.png", PixelTheme.SCALE);
        loadScaled("sand_01", "terrain/tiles/sand_01.png", PixelTheme.SCALE);
        loadScaled("sand_02", "terrain/tiles/sand_02.png", PixelTheme.SCALE);

        for (int i = 0; i <= 46; i++) {
            String key = String.format("shore_%02d", i);
            String rel = String.format("terrain/tiles/shore_%02d_1.png", i);
            BufferedImage img = loadScaled(key, rel, PixelTheme.SCALE);
            shoreTiles.put(i, img);
        }

        // Dekorasi
        loadScaled("palm_short", "terrain/props/palm_short.png", PixelTheme.SCALE);
        loadScaled("crab_1", "terrain/props/crab_1.png", PixelTheme.SCALE);
        loadScaled("sandcastle", "terrain/props/sandcastle.png", PixelTheme.SCALE);
        loadScaled("starfish", "terrain/props/starfish.png", PixelTheme.SCALE);

        // Bunker (32x32 -> 96x96)
        loadScaled("bunker_eco", "bunker/bunker_eco_warrior.png", PixelTheme.SCALE);
        loadScaled("bunker_destroyer", "bunker/bunker_destroyer.png", PixelTheme.SCALE);

        // Lembar sprite karakter (4 kolom x 3 baris berukuran 16x16)
        loadSheet("beach_cleaner", "characters/beach_cleaner_sheet.png", 16, 16, 4, 3, PixelTheme.SCALE);
        loadSheet("ocean_cleaner", "characters/ocean_cleaner_sheet.png", 16, 16, 4, 3, PixelTheme.SCALE);
        loadSheet("litterer", "characters/litterer_sheet.png", 16, 16, 4, 3, PixelTheme.SCALE);
        loadSheet("polluter", "characters/polluter_sheet.png", 16, 16, 4, 3, PixelTheme.SCALE);

        // Objek pencemaran
        loadScaled("plastic_bottle", "pollution/plastic_bottle.png", PixelTheme.SCALE);
        loadScaled("plastic_bag", "pollution/plastic_bag.png", PixelTheme.SCALE);
        loadScaled("used_can", "pollution/used_can.png", PixelTheme.SCALE);
        loadScaled("trash_pile", "pollution/trash_pile.png", PixelTheme.SCALE);
        loadScaled("oil_spill", "pollution/oil_spill.png", PixelTheme.SCALE);
        loadScaled("floating_trash", "pollution/floating_trash.png", PixelTheme.SCALE);

        // Lembar efek (4 kolom x 1 baris berukuran 16x16)
        loadSheet("fx_cleanup", "effects/fx_cleanup.png", 16, 16, 4, 1, PixelTheme.SCALE);
        loadSheet("fx_splash", "effects/fx_splash.png", 16, 16, 4, 1, PixelTheme.SCALE);
        loadSheet("fx_success", "effects/fx_success.png", 16, 16, 4, 1, PixelTheme.SCALE);
        loadSheet("fx_defeat", "effects/fx_defeat.png", 16, 16, 4, 1, PixelTheme.SCALE);

        // Ikon UI
        loadScaled("icon_score", "ui/icon_score.png", 2);
        loadScaled("icon_destroyer", "ui/icon_destroyer.png", 2);
        loadScaled("icon_pollution", "ui/icon_pollution.png", 2);
        loadScaled("icon_cleanliness", "ui/icon_cleanliness.png", 2);
        loadScaled("target_ring", "ui/target_ring.png", PixelTheme.SCALE);
    }

    private BufferedImage readRawImage(String relativeAssetPath) {
        String cpPath = "/assets/" + relativeAssetPath;
        try (InputStream is = AssetManager.class.getResourceAsStream(cpPath)) {
            if (is != null) {
                return ImageIO.read(is);
            }
        } catch (IOException ignored) {
        }
        File[] candidates = {
                new File("src/assets/" + relativeAssetPath),
                new File("assets/" + relativeAssetPath)
        };
        for (File f : candidates) {
            if (f.exists()) {
                try {
                    return ImageIO.read(f);
                } catch (IOException ignored) {
                }
            }
        }
        // Gambar pengganti jika aset tidak ditemukan
        BufferedImage fallback = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = fallback.createGraphics();
        g.setColor(Color.MAGENTA);
        g.fillRect(0, 0, 16, 16);
        g.dispose();
        return fallback;
    }

    private BufferedImage scaleNearest(BufferedImage src, int scale) {
        int w = src.getWidth() * scale;
        int h = src.getHeight() * scale;
        BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = dst.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return dst;
    }

    private BufferedImage loadScaled(String key, String relPath, int scale) {
        BufferedImage scaled = scaleNearest(readRawImage(relPath), scale);
        cache.put(key, scaled);
        return scaled;
    }

    private void loadSheet(String key, String relPath, int fw, int fh, int cols, int rows, int scale) {
        BufferedImage raw = readRawImage(relPath);
        BufferedImage[][] grid = new BufferedImage[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                BufferedImage sub = raw.getSubimage(c * fw, r * fh, fw, fh);
                grid[r][c] = scaleNearest(sub, scale);
            }
        }
        sheetCache.put(key, grid);
    }

    public BufferedImage getImage(String key) {
        return cache.get(key);
    }

    public BufferedImage getShoreTileForMask(int mask) {
        int idx = MASK_TO_SHORE_INDEX[mask & 0xFF];
        return shoreTiles.getOrDefault(idx, shoreTiles.get(46));
    }

    public BufferedImage getFrame(String sheetKey, int row, int col) {
        BufferedImage[][] grid = sheetCache.get(sheetKey);
        if (grid == null) {
            return null;
        }
        int r = Math.max(0, Math.min(row, grid.length - 1));
        int c = Math.max(0, Math.min(col, grid[r].length - 1));
        return grid[r][c];
    }
}
