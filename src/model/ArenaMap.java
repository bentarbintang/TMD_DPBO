package model;

import util.PixelTheme;

import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * Grid tilemap (24x13) yang mengelola zona rerumputan, pasir pantai, dan air laut,
 * mask autotile garis pantai Spritewell 47 ubin, dekorasi pesisir, dan pencarian jalur BFS.
 */
public class ArenaMap {
    public static final int COLS = PixelTheme.GRID_COLS;
    public static final int ROWS = PixelTheme.GRID_ROWS;
    public static final int TILE = PixelTheme.TILE_SIZE;

    /**
     * Dekorasi pesisir yang ditempatkan pada batas luar permainan atau area pasir aman.
     */
    public static class CoastalProp {
        public final String spriteKey;
        public final int col;
        public final int row;
        public final int tileSpan;
        public final boolean blocking;

        public CoastalProp(String spriteKey, int col, int row, int tileSpan, boolean blocking) {
            this.spriteKey = spriteKey;
            this.col = col;
            this.row = row;
            this.tileSpan = tileSpan;
            this.blocking = blocking;
        }
    }

    private final TerrainZone[][] zones = new TerrainZone[ROWS][COLS];
    private final int[][] shoreMasks = new int[ROWS][COLS];
    private final int[][] sandVariant = new int[ROWS][COLS];
    private final boolean[][] blocked = new boolean[ROWS][COLS];
    private final List<CoastalProp> props = new ArrayList<>();

    public ArenaMap() {
        buildTerrainLayout();
        computeAutotileMasks();
        placeDecorations();
        markBunkerFootprints();
    }

    private void buildTerrainLayout() {
        // Garis pantai alami sinusoidal yang memisahkan Pantai (pasir) dan Laut (air)
        // Baris 0..1: latar rerumputan, baris 2..(coastRow-1): Pantai, baris coastRow..12: Laut
        int[] coastRowByCol = {
            6, 6, 6, 6, 6,
            7, 7, 7, 7, 7,
            6, 6, 6, 6,
            7, 7, 7, 7, 7,
            6, 6, 6, 6, 6
        };

        Random rng = new Random(202607);
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (r <= 1) {
                    zones[r][c] = TerrainZone.GRASS;
                    blocked[r][c] = true;
                } else if (r < coastRowByCol[c]) {
                    zones[r][c] = TerrainZone.BEACH;
                } else {
                    zones[r][c] = TerrainZone.OCEAN;
                }
                // Bintik pasir alami yang lembut (80% sand_01, 20% sand_02)
                sandVariant[r][c] = (rng.nextInt(10) < 2) ? 2 : 1;
            }
        }
    }

    private boolean isWaterAt(int r, int c) {
        if (c < 0) c = 0;
        if (c >= COLS) c = COLS - 1;
        if (r < 0) return false;
        if (r >= ROWS) return true;
        return zones[r][c] == TerrainZone.OCEAN;
    }

    private void computeAutotileMasks() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (zones[r][c] != TerrainZone.OCEAN) {
                    shoreMasks[r][c] = -1;
                    continue;
                }
                boolean n = isWaterAt(r - 1, c);
                boolean e = isWaterAt(r, c + 1);
                boolean s = isWaterAt(r + 1, c);
                boolean w = isWaterAt(r, c - 1);
                boolean ne = n && e && isWaterAt(r - 1, c + 1);
                boolean se = s && e && isWaterAt(r + 1, c + 1);
                boolean sw = s && w && isWaterAt(r + 1, c - 1);
                boolean nw = n && w && isWaterAt(r - 1, c - 1);

                int mask = 0;
                if (n) mask |= 1;
                if (ne) mask |= 2;
                if (e) mask |= 4;
                if (se) mask |= 8;
                if (s) mask |= 16;
                if (sw) mask |= 32;
                if (w) mask |= 64;
                if (nw) mask |= 128;
                shoreMasks[r][c] = mask;
            }
        }
    }

    private void placeDecorations() {
        // Pohon kelapa di sepanjang batas atas rerumputan-pasir (mempertahankan jalur pantai tengah terbuka)
        int[] palmCols = {1, 6, 11, 16, 21};
        for (int pc : palmCols) {
            props.add(new CoastalProp("palm_short", pc, 0, 2, false));
            // Blokir hanya ubin dasar batang pada baris 1 (yang sudah berupa rerumputan)
            blocked[1][pc] = true;
        }
        // Dekorasi pesisir ditempatkan dekat tepi atau sudut yang tidak mengganggu
        props.add(new CoastalProp("sandcastle", 9, 2, 1, true));
        blocked[2][9] = true;
        props.add(new CoastalProp("sandcastle", 14, 2, 1, true));
        blocked[2][14] = true;

        // Hewan kecil dan detail nonpenghalang di pasir serta tepi dangkal
        props.add(new CoastalProp("crab_1", 4, 3, 1, false));
        props.add(new CoastalProp("crab_1", 19, 3, 1, false));
        props.add(new CoastalProp("starfish", 7, 5, 1, false));
        props.add(new CoastalProp("starfish", 16, 5, 1, false));
    }

    private void markBunkerFootprints() {
        // Bunker Destroyer: kolom 1..2, baris 5..6
        for (int r = 5; r <= 6; r++) {
            for (int c = 1; c <= 2; c++) {
                blocked[r][c] = true;
            }
        }
        // Bunker Eco Warrior: kolom 21..22, baris 5..6
        for (int r = 5; r <= 6; r++) {
            for (int c = 21; c <= 22; c++) {
                blocked[r][c] = true;
            }
        }
    }

    public TerrainZone getZone(int row, int col) {
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) {
            return TerrainZone.GRASS;
        }
        return zones[row][col];
    }

    public TerrainZone getZoneAtPixel(double px, double py) {
        int c = (int) (px / TILE);
        int r = (int) (py / TILE);
        return getZone(r, c);
    }

    public int getShoreMask(int row, int col) {
        return shoreMasks[row][col];
    }

    public int getSandVariant(int row, int col) {
        return sandVariant[row][col];
    }

    public boolean isBlocked(int row, int col) {
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) {
            return true;
        }
        return blocked[row][col];
    }

    public boolean isWalkableForZone(int row, int col, TerrainZone allowedZone) {
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) {
            return false;
        }
        return zones[row][col] == allowedZone && !blocked[row][col];
    }

    public List<CoastalProp> getProps() {
        return Collections.unmodifiableList(props);
    }

    public Point getRandomValidCenter(TerrainZone zone, Random rng, int minCol, int maxCol) {
        List<Point> candidates = new ArrayList<>();
        for (int r = 0; r < ROWS; r++) {
            for (int c = Math.max(0, minCol); c <= Math.min(COLS - 1, maxCol); c++) {
                if (isWalkableForZone(r, c, zone)) {
                    candidates.add(new Point(c * TILE + TILE / 2, r * TILE + TILE / 2));
                }
            }
        }
        if (candidates.isEmpty()) {
            return new Point(COLS * TILE / 2, ROWS * TILE / 2);
        }
        return candidates.get(rng.nextInt(candidates.size()));
    }

    /**
     * Pencari jalur BFS grid yang membatasi gerak secara ketat di dalam {@code zone} dan menghindari rintangan.
     */
    public List<Point> findPath(double startX, double startY, double goalX, double goalY, TerrainZone zone) {
        int sc = clampCol((int) (startX / TILE));
        int sr = clampRow((int) (startY / TILE));
        int gc = clampCol((int) (goalX / TILE));
        int gr = clampRow((int) (goalY / TILE));

        if (!isWalkableForZone(sr, sc, zone)) {
            int[] near = findNearestWalkableCell(sr, sc, zone);
            sr = near[0];
            sc = near[1];
        }
        if (!isWalkableForZone(gr, gc, zone)) {
            int[] near = findNearestWalkableCell(gr, gc, zone);
            gr = near[0];
            gc = near[1];
        }

        if (sr == gr && sc == gc) {
            return Collections.singletonList(new Point((int) goalX, (int) goalY));
        }

        boolean[][] visited = new boolean[ROWS][COLS];
        int[][] parentR = new int[ROWS][COLS];
        int[][] parentC = new int[ROWS][COLS];
        for (int r = 0; r < ROWS; r++) {
            Arrays.fill(parentR[r], -1);
            Arrays.fill(parentC[r], -1);
        }

        ArrayDeque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{sr, sc});
        visited[sr][sc] = true;

        int[][] dirs = {{-1,0},{1,0},{0,-1},{0,1},{-1,-1},{-1,1},{1,-1},{1,1}};
        boolean found = false;

        while (!queue.isEmpty()) {
            int[] cur = queue.poll();
            int cr = cur[0], cc = cur[1];
            if (cr == gr && cc == gc) {
                found = true;
                break;
            }
            for (int[] d : dirs) {
                int nr = cr + d[0];
                int nc = cc + d[1];
                if (!isWalkableForZone(nr, nc, zone) || visited[nr][nc]) {
                    continue;
                }
                // Mencegah pemotongan sudut diagonal melalui ubin terblokir atau zona yang salah
                if (d[0] != 0 && d[1] != 0) {
                    if (!isWalkableForZone(cr + d[0], cc, zone) || !isWalkableForZone(cr, cc + d[1], zone)) {
                        continue;
                    }
                }
                visited[nr][nc] = true;
                parentR[nr][nc] = cr;
                parentC[nr][nc] = cc;
                queue.add(new int[]{nr, nc});
            }
        }

        if (!found) {
            return Collections.singletonList(new Point(gc * TILE + TILE / 2, gr * TILE + TILE / 2));
        }

        LinkedList<Point> path = new LinkedList<>();
        int cr = gr, cc = gc;
        while (!(cr == sr && cc == sc)) {
            path.addFirst(new Point(cc * TILE + TILE / 2, cr * TILE + TILE / 2));
            int pr = parentR[cr][cc];
            int pc = parentC[cr][cc];
            cr = pr;
            cc = pc;
        }
        // Ganti titik tujuan akhir dengan piksel target tepat jika berada di dalam sel layak dilewati
        if (!path.isEmpty() && isWalkableForZone(clampRow((int)(goalY / TILE)), clampCol((int)(goalX / TILE)), zone)) {
            path.removeLast();
            path.addLast(new Point((int) goalX, (int) goalY));
        }
        return path;
    }

    private int[] findNearestWalkableCell(int r, int c, TerrainZone zone) {
        int bestR = r, bestC = c;
        double bestDist = Double.MAX_VALUE;
        for (int rr = 0; rr < ROWS; rr++) {
            for (int cc = 0; cc < COLS; cc++) {
                if (isWalkableForZone(rr, cc, zone)) {
                    double d = Math.hypot(rr - r, cc - c);
                    if (d < bestDist) {
                        bestDist = d;
                        bestR = rr;
                        bestC = cc;
                    }
                }
            }
        }
        return new int[]{bestR, bestC};
    }

    private int clampRow(int r) {
        return Math.max(0, Math.min(ROWS - 1, r));
    }

    private int clampCol(int c) {
        return Math.max(0, Math.min(COLS - 1, c));
    }
}
