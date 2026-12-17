package model;

import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * Model simulasi inti yang mencakup medan, bunker, unit, ancaman pencemaran,
 * penugasan target, skor, lencana pencapaian, dan aturan kemenangan/kekalahan.
 */
public class GameModel {
    public static final int TARGET_SCORE = 300;
    public static final int TARGET_DESTROYERS = 12;
    public static final int MIN_CLEANLINESS_GAME_OVER = 20;
    public static final int MAX_THREATS_PER_ZONE = 16;

    public interface EventListener {
        void onPlaySfx(String sfxKey);
        void onGameEnded(GameState finalState);
    }

    private final ArenaMap map = new ArenaMap();
    private final Random rng = new Random();

    private final Bunker ecoBunker;
    private final Bunker destroyerBunker;

    private final List<EcoWarrior> ecoWarriors = new ArrayList<>();
    private final List<DestroyerUnit> destroyers = new ArrayList<>();
    private final List<PollutionThreat> threats = new ArrayList<>();
    private final List<VisualEffect> effects = new ArrayList<>();
    private final Set<AchievementBadge> unlockedBadges = new LinkedHashSet<>();

    private volatile GameState gameState = GameState.MAIN_MENU;
    private AchievementRecord currentPlayerRecord;

    private int sessionScore = 0;
    private int destroyersDefeated = 0;
    private int beachTrashCleaned = 0;
    private int oceanTrashCleaned = 0;
    private int oilSpillsCleaned = 0;
    private int cleanlinessBonus = 0;
    private int cleanlinessPercent = 100;

    private EcoWarrior selectedWarrior = null;
    private Targetable hoveredTarget = null;
    private String statusBanner = "Klik musuh atau sampah untuk menentukan target.";
    private boolean statusIsWarning = false;
    private double statusTimer = 0.0;
    private boolean sessionSaved = false;

    private EventListener listener;

    public GameModel() {
        // Bunker Destroyer berada di garis pantai kiri (kolom 1..2, baris 5..6)
        this.destroyerBunker = new Bunker(
                Bunker.Faction.DESTROYER,
                2.0 * ArenaMap.TILE,
                6.0 * ArenaMap.TILE,
                4.8,
                4
        );
        // Bunker Eco Warrior berada di garis pantai kanan (kolom 21..22, baris 5..6)
        this.ecoBunker = new Bunker(
                Bunker.Faction.ECO_WARRIOR,
                22.0 * ArenaMap.TILE,
                6.0 * ArenaMap.TILE,
                4.2,
                4
        );
    }

    public void setEventListener(EventListener listener) {
        this.listener = listener;
    }

    public synchronized void startNewSession(AchievementRecord playerRecord) {
        this.currentPlayerRecord = playerRecord;
        this.ecoWarriors.clear();
        this.destroyers.clear();
        this.threats.clear();
        this.effects.clear();
        this.unlockedBadges.clear();

        // Reset timer & progress bar kedua bunker
        this.ecoBunker.reset();
        this.destroyerBunker.reset();

        this.sessionScore = 0;
        this.destroyersDefeated = 0;
        this.beachTrashCleaned = 0;
        this.oceanTrashCleaned = 0;
        this.oilSpillsCleaned = 0;
        this.cleanlinessBonus = 0;
        this.cleanlinessPercent = 100;
        this.selectedWarrior = null;
        this.hoveredTarget = null;
        this.sessionSaved = false;

        setBanner("Klik musuh atau sampah untuk menentukan target.", false, 6.0);

        // Munculkan pembela dan penyerang awal agar aksi segera dimulai
        spawnEcoUnit(TerrainZone.BEACH);
        spawnEcoUnit(TerrainZone.OCEAN);
        spawnDestroyerUnit(TerrainZone.BEACH);
        spawnDestroyerUnit(TerrainZone.OCEAN);

        // Ancaman lingkungan awal
        Point p1 = map.getRandomValidCenter(TerrainZone.BEACH, rng, 5, 14);
        threats.add(new PollutionThreat(PollutionThreat.Type.PLASTIC_BOTTLE, p1.x, p1.y, 0));
        Point p2 = map.getRandomValidCenter(TerrainZone.OCEAN, rng, 5, 14);
        threats.add(new PollutionThreat(PollutionThreat.Type.OIL_SPILL, p2.x, p2.y, 1.2));

        recalculateCleanliness();
        this.gameState = GameState.PLAYING;
    }

    

    public synchronized void update(double dt) {
        if (gameState != GameState.PLAYING) {
            return;
        }

        if (statusTimer > 0.0) {
            statusTimer -= dt;
            if (statusTimer <= 0.0) {
                statusBanner = "Klik musuh atau sampah untuk menentukan target.";
                statusIsWarning = false;
            }
        }

        // 1. Produksi unit otomatis oleh bunker
        int ecoBeach = countEcoByZone(TerrainZone.BEACH);
        int ecoOcean = countEcoByZone(TerrainZone.OCEAN);
        TerrainZone ecoSpawn = ecoBunker.tickProduction(dt, ecoBeach, ecoOcean);
        if (ecoSpawn != null) {
            spawnEcoUnit(ecoSpawn);
        }

        int desBeach = countDestroyerByZone(TerrainZone.BEACH);
        int desOcean = countDestroyerByZone(TerrainZone.OCEAN);
        TerrainZone desSpawn = destroyerBunker.tickProduction(dt, desBeach, desOcean);
        if (desSpawn != null) {
            spawnDestroyerUnit(desSpawn);
        }

        List<CharacterUnit> allUnits = new ArrayList<>();
        allUnits.addAll(ecoWarriors);
        allUnits.addAll(destroyers);

        // 2. Perbarui Eco Warrior dan selesaikan tindakan yang telah selesai
        for (EcoWarrior ew : ecoWarriors) {
            if (!ew.isActive()) continue;
            Targetable completed = ew.updateEco(dt, map, allUnits, rng);
            if (completed != null && completed.isActive()) {
                resolveTargetCompletion(ew, completed);
            }
        }

        // 3. Perbarui Destroyer dan kumpulkan ancaman pencemaran yang dimunculkan
        int beachThreats = countThreatsByZone(TerrainZone.BEACH);
        int oceanThreats = countThreatsByZone(TerrainZone.OCEAN);
        for (DestroyerUnit du : destroyers) {
            if (!du.isActive()) continue;
            boolean canSpawn = (du.getZone() == TerrainZone.BEACH)
                    ? beachThreats < MAX_THREATS_PER_ZONE
                    : oceanThreats < MAX_THREATS_PER_ZONE;
            PollutionThreat created = du.updateDestroyer(dt, map, allUnits, rng, canSpawn);
            if (created != null) {
                threats.add(created);
                if (created.getZone() == TerrainZone.BEACH) beachThreats++;
                else oceanThreats++;
            }
        }

        // 4. Perbarui ancaman dan efek
        for (PollutionThreat pt : threats) {
            pt.update(dt);
        }
        Iterator<VisualEffect> fxIt = effects.iterator();
        while (fxIt.hasNext()) {
            VisualEffect fx = fxIt.next();
            fx.update(dt);
            if (fx.isFinished()) {
                fxIt.remove();
            }
        }

        // Bersihkan referensi yang tidak aktif
        ecoWarriors.removeIf(u -> !u.isActive());
        destroyers.removeIf(u -> !u.isActive());
        threats.removeIf(t -> !t.isActive());
        if (selectedWarrior != null && !selectedWarrior.isActive()) {
            selectedWarrior = null;
        }

        // 5. Hitung ulang kebersihan pantai dan evaluasi kondisi akhir permainan
        recalculateCleanliness();
        checkEndConditions();
    }

    private void resolveTargetCompletion(EcoWarrior actor, Targetable target) {
        if (target instanceof DestroyerUnit enemy) {
            enemy.deactivate();
            destroyersDefeated++;
            int pts = enemy.getScoreReward();
            sessionScore += pts;
            effects.add(new VisualEffect("fx_defeat", enemy.getX(), enemy.getY(),
                    "+" + pts + " (" + enemy.getDisplayName() + ")", false, 0.70));
            emitSfx("sfx_defeat");
            setBanner(actor.getUnitTitle() + " melumpuhkan " + enemy.getDisplayName() + " (+" + pts + ")!", false, 2.4);
        } else if (target instanceof PollutionThreat threat) {
            threat.deactivate();
            int pts = threat.getScoreReward();
            sessionScore += pts;
            if (threat.getType() == PollutionThreat.Type.OIL_SPILL) {
                oilSpillsCleaned++;
            } else if (threat.getZone() == TerrainZone.OCEAN) {
                oceanTrashCleaned++;
            } else {
                beachTrashCleaned++;
            }
            String fxKey = (threat.getZone() == TerrainZone.OCEAN) ? "fx_splash" : "fx_cleanup";
            effects.add(new VisualEffect(fxKey, threat.getX(), threat.getY(),
                    "+" + pts, false, 0.65));
            emitSfx(threat.getZone() == TerrainZone.OCEAN ? "sfx_water_clean" : "sfx_cleanup");
            setBanner(threat.getDisplayName() + " dibersihkan! (+" + pts + ")", false, 2.2);
        }
        evaluateBadges(false);
    }

    private void evaluateBadges(boolean isVictory) {
        int totalCleaned = getTotalPollutionCleaned();
        if (totalCleaned >= 1) {
            unlockBadge(AchievementBadge.FIRST_CLEANUP);
        }
        if (beachTrashCleaned >= 20) {
            unlockBadge(AchievementBadge.BEACH_GUARDIAN);
        }
        if (oceanTrashCleaned + oilSpillsCleaned >= 20) {
            unlockBadge(AchievementBadge.OCEAN_PROTECTOR);
        }
        if (destroyersDefeated >= 10) {
            unlockBadge(AchievementBadge.DESTROYER_HUNTER);
        }
        if (isVictory && cleanlinessPercent >= 90) {
            unlockBadge(AchievementBadge.PERFECT_GUARDIAN);
        }
    }

    private void unlockBadge(AchievementBadge badge) {
        if (unlockedBadges.add(badge)) {
            effects.add(new VisualEffect("fx_success",
                    ecoBunker.getX(), ecoBunker.getY() - 36,
                    "Badge: " + badge.getTitle() + "!", false, 1.4));
        }
    }

    private void recalculateCleanliness() {
        int penalty = 0;
        for (PollutionThreat pt : threats) {
            if (pt.isActive()) {
                penalty += pt.getPenaltyPercent();
            }
        }
        cleanlinessPercent = Math.max(0, Math.min(100, 100 - penalty));
    }

    private void checkEndConditions() {
        if (cleanlinessPercent <= MIN_CLEANLINESS_GAME_OVER) {
            gameState = GameState.GAME_OVER;
            emitSfx("sfx_gameover");
            if (listener != null) listener.onGameEnded(gameState);
            return;
        }
        if (sessionScore >= TARGET_SCORE || destroyersDefeated >= TARGET_DESTROYERS) {
            if (cleanlinessPercent >= 90) {
                cleanlinessBonus = 100;
            } else if (cleanlinessPercent >= 80) {
                cleanlinessBonus = 50;
            } else if (cleanlinessPercent >= 60) {
                cleanlinessBonus = 25;
            }
            sessionScore += cleanlinessBonus;
            evaluateBadges(true);
            gameState = GameState.VICTORY;
            emitSfx("sfx_victory");
            if (listener != null) listener.onGameEnded(gameState);
        }
    }

    /**
     * Menangani klik mouse pada koordinat piksel arena untuk memilih unit atau menetapkan target.
     */
    public synchronized void handleArenaClick(double px, double py) {
        if (gameState != GameState.PLAYING) {
            return;
        }

        // 1. Periksa apakah pemain mengklik Targetable aktif (musuh Destroyer dahulu, lalu ancaman)
        Targetable clickedTarget = findTargetAt(px, py);
        if (clickedTarget != null) {
            assignTargetToWarrior(clickedTarget);
            return;
        }

        // 2. Periksa apakah pemain mengklik Eco Warrior miliknya untuk memilih/membatalkan pilihan
        for (EcoWarrior ew : ecoWarriors) {
            if (ew.isActive() && ew.contains(px, py, 10)) {
                selectedWarrior = (selectedWarrior == ew) ? null : ew;
                emitSfx("sfx_click");
                if (selectedWarrior != null) {
                    setBanner(selectedWarrior.getUnitTitle() + " dipilih. Klik target di zona "
                            + (selectedWarrior.getAllowedZone() == TerrainZone.BEACH ? "pantai." : "laut."), false, 3.0);
                } else {
                    setBanner("Pilihan unit dibatalkan. Klik target langsung untuk auto-pilih.", false, 2.5);
                }
                return;
            }
        }

        // 3. Klik medan kosong saat unit dikunci -> jelaskan aturan zona/target secara jelas
        if (selectedWarrior != null) {
            TerrainZone clickedZone = map.getZoneAtPixel(px, py);
            if (clickedZone != selectedWarrior.getAllowedZone()) {
                effects.add(new VisualEffect("fx_defeat", px, py, "Zona Tidak Sesuai!", true, 0.75));
                emitSfx("sfx_error");
                setBanner(selectedWarrior.getMismatchMessage(), true, 3.0);
            } else {
                selectedWarrior = null;
                setBanner("Klik musuh atau sampah untuk menentukan target.", false, 2.5);
            }
        }
    }

    public synchronized void handleArenaHover(double px, double py) {
        if (gameState != GameState.PLAYING) {
            hoveredTarget = null;
            return;
        }
        hoveredTarget = findTargetAt(px, py);
    }

    private Targetable findTargetAt(double px, double py) {
        for (DestroyerUnit du : destroyers) {
            if (du.isActive() && du.contains(px, py, 12)) {
                return du;
            }
        }
        for (PollutionThreat pt : threats) {
            if (pt.isActive() && pt.contains(px, py, 12)) {
                return pt;
            }
        }
        return null;
    }

    private void assignTargetToWarrior(Targetable target) {
        // Jika pemain mengunci unit dari zona yang salah, berikan umpan balik ketidakcocokan yang jelas
        if (selectedWarrior != null && selectedWarrior.getAllowedZone() != target.getZone()) {
            effects.add(new VisualEffect("fx_defeat", target.getX(), target.getY(), "Salah Zona!", true, 0.8));
            emitSfx("sfx_error");
            setBanner(selectedWarrior.getMismatchMessage(), true, 3.2);
            return;
        }

        EcoWarrior chosen = null;
        if (selectedWarrior != null && selectedWarrior.getAllowedZone() == target.getZone()) {
            chosen = selectedWarrior;
        } else {
            chosen = findNearestEcoWarrior(target.getZone(), target.getX(), target.getY());
        }

        if (chosen == null) {
            String needed = (target.getZone() == TerrainZone.BEACH) ? "Pembersih Pantai" : "Pembersih Laut";
            effects.add(new VisualEffect("fx_defeat", target.getX(), target.getY(), "Tunggu " + needed, true, 0.75));
            emitSfx("sfx_error");
            setBanner("Belum ada " + needed + " aktif! Menunggu produksi dari Bunker...", true, 2.8);
            return;
        }

        chosen.assignTarget(target, map);
        selectedWarrior = null;
        effects.add(new VisualEffect("fx_success", target.getX(), target.getY(), null, false, 0.40));
        emitSfx("sfx_assign");
        setBanner(chosen.getUnitTitle() + " menuju " + target.getDisplayName() + "!", false, 2.0);
    }

    private EcoWarrior findNearestEcoWarrior(TerrainZone zone, double tx, double ty) {
        EcoWarrior bestIdle = null;
        double bestIdleDist = Double.MAX_VALUE;
        EcoWarrior bestAny = null;
        double bestAnyDist = Double.MAX_VALUE;

        for (EcoWarrior ew : ecoWarriors) {
            if (!ew.isActive() || ew.getAllowedZone() != zone) {
                continue;
            }
            double d = Math.hypot(ew.getX() - tx, ew.getY() - ty);
            if (ew.isIdle() && d < bestIdleDist) {
                bestIdleDist = d;
                bestIdle = ew;
            }
            if (d < bestAnyDist) {
                bestAnyDist = d;
                bestAny = ew;
            }
        }
        return (bestIdle != null) ? bestIdle : bestAny;
    }

    private void spawnEcoUnit(TerrainZone zone) {
        double mult = (currentPlayerRecord != null) ? currentPlayerRecord.getSpeedBonusMultiplier() : 1.0;
        if (zone == TerrainZone.BEACH) {
            double sx = 20.5 * ArenaMap.TILE;
            double sy = (4.2 + rng.nextDouble() * 1.1) * ArenaMap.TILE;
            ecoWarriors.add(new BeachCleaner(sx, sy, mult));
        } else if (zone == TerrainZone.OCEAN) {
            double sx = 20.5 * ArenaMap.TILE;
            double sy = (7.4 + rng.nextDouble() * 2.0) * ArenaMap.TILE;
            ecoWarriors.add(new OceanCleaner(sx, sy, mult));
        }
    }

    private void spawnDestroyerUnit(TerrainZone zone) {
        if (zone == TerrainZone.BEACH) {
            double sx = 3.5 * ArenaMap.TILE;
            double sy = (4.2 + rng.nextDouble() * 1.1) * ArenaMap.TILE;
            destroyers.add(new Litterer(sx, sy, rng));
        } else if (zone == TerrainZone.OCEAN) {
            double sx = 3.5 * ArenaMap.TILE;
            double sy = (7.4 + rng.nextDouble() * 2.0) * ArenaMap.TILE;
            destroyers.add(new Polluter(sx, sy, rng));
        }
    }

    private int countEcoByZone(TerrainZone zone) {
        int c = 0;
        for (EcoWarrior u : ecoWarriors) {
            if (u.isActive() && u.getAllowedZone() == zone) c++;
        }
        return c;
    }

    private int countDestroyerByZone(TerrainZone zone) {
        int c = 0;
        for (DestroyerUnit u : destroyers) {
            if (u.isActive() && u.getAllowedZone() == zone) c++;
        }
        return c;
    }

    private int countThreatsByZone(TerrainZone zone) {
        int c = 0;
        for (PollutionThreat t : threats) {
            if (t.isActive() && t.getZone() == zone) c++;
        }
        return c;
    }

    private void setBanner(String msg, boolean warning, double duration) {
        this.statusBanner = msg;
        this.statusIsWarning = warning;
        this.statusTimer = duration;
    }

    private void emitSfx(String key) {
        if (listener != null) {
            listener.onPlaySfx(key);
        }
    }

    public synchronized void setGameState(GameState state) {
        this.gameState = state;
    }

    public GameState getGameState() {
        return gameState;
    }

    public ArenaMap getMap() {
        return map;
    }

    public Bunker getEcoBunker() {
        return ecoBunker;
    }

    public Bunker getDestroyerBunker() {
        return destroyerBunker;
    }

    public synchronized List<EcoWarrior> getEcoWarriorsSnapshot() {
        return new ArrayList<>(ecoWarriors);
    }

    public synchronized List<DestroyerUnit> getDestroyersSnapshot() {
        return new ArrayList<>(destroyers);
    }

    public synchronized List<PollutionThreat> getThreatsSnapshot() {
        return new ArrayList<>(threats);
    }

    public synchronized List<VisualEffect> getEffectsSnapshot() {
        return new ArrayList<>(effects);
    }

    public synchronized Set<AchievementBadge> getUnlockedBadgesSnapshot() {
        return new LinkedHashSet<>(unlockedBadges);
    }

    public AchievementRecord getCurrentPlayerRecord() {
        return currentPlayerRecord;
    }

    public int getSessionScore() {
        return sessionScore;
    }

    public int getDestroyersDefeated() {
        return destroyersDefeated;
    }

    public int getBeachTrashCleaned() {
        return beachTrashCleaned;
    }

    public int getOceanTrashCleaned() {
        return oceanTrashCleaned;
    }

    public int getOilSpillsCleaned() {
        return oilSpillsCleaned;
    }

    public int getTotalPollutionCleaned() {
        return beachTrashCleaned + oceanTrashCleaned + oilSpillsCleaned;
    }

    public int getCleanlinessBonus() {
        return cleanlinessBonus;
    }

    public int getCleanlinessPercent() {
        return cleanlinessPercent;
    }

    public EcoWarrior getSelectedWarrior() {
        return selectedWarrior;
    }

    public Targetable getHoveredTarget() {
        return hoveredTarget;
    }

    public String getStatusBanner() {
        return statusBanner;
    }

    public boolean isStatusWarning() {
        return statusIsWarning;
    }

    public synchronized boolean isSessionSaved() {
        return sessionSaved;
    }

    public synchronized void markSessionSaved() {
        this.sessionSaved = true;
    }

    public void setSpawnIntervals(double ecoSeconds, double destroyerSeconds) {
        ecoBunker.setSpawnIntervalSeconds(ecoSeconds);
        destroyerBunker.setSpawnIntervalSeconds(destroyerSeconds);
    }
}
