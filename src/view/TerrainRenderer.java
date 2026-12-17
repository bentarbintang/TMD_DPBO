package view;

import model.ArenaMap;
import model.TerrainZone;
import util.AssetManager;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Perender bersama untuk grid medan Spritewell Shorewell dan dekorasi pantai.
 */
public final class TerrainRenderer {
    private TerrainRenderer() {
    }

    public static void drawTerrain(Graphics2D g2, ArenaMap map, AssetManager assets) {
        int tile = ArenaMap.TILE;
        BufferedImage grass = assets.getImage("grass_01");
        BufferedImage sand1 = assets.getImage("sand_01");
        BufferedImage sand2 = assets.getImage("sand_02");

        for (int r = 0; r < ArenaMap.ROWS; r++) {
            for (int c = 0; c < ArenaMap.COLS; c++) {
                int px = c * tile;
                int py = r * tile;
                TerrainZone z = map.getZone(r, c);
                BufferedImage img;
                if (z == TerrainZone.GRASS) {
                    img = grass;
                } else if (z == TerrainZone.BEACH) {
                    img = (map.getSandVariant(r, c) == 2) ? sand2 : sand1;
                } else {
                    img = assets.getShoreTileForMask(map.getShoreMask(r, c));
                }
                if (img != null) {
                    g2.drawImage(img, px, py, null);
                }
            }
        }

        // Gambar detail pantai yang tidak menghalangi terlebih dahulu (kepiting dan bintang laut), lalu istana pasir/pohon kelapa
        for (ArenaMap.CoastalProp prop : map.getProps()) {
            BufferedImage img = assets.getImage(prop.spriteKey);
            if (img == null) continue;
            int px = prop.col * tile;
            int py = prop.row * tile;
            g2.drawImage(img, px, py, null);
        }
    }
}
