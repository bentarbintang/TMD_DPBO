package presenter;

import database.AchievementDAO;
import model.AchievementRecord;
import model.GameModel;
import model.GameState;
import util.AudioManager;

import javax.swing.*;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

/**
 * Presenter MVP yang mengoordinasikan thread loop permainan Runnable, masukan pengguna, audio, dan penyimpanan MySQL.
 */
public class GamePresenter implements GameContract.Presenter, Runnable, GameModel.EventListener {
    private final GameContract.View view;
    private final GameModel model;
    private final AchievementDAO dao;
    private final AudioManager audio;

    private Thread loopThread;
    private volatile boolean running = false;

    public GamePresenter(GameContract.View view) {
        this.view = view;
        this.model = new GameModel();
        this.dao = new AchievementDAO();
        this.audio = AudioManager.getInstance();
        this.model.setEventListener(this);
    }

    @Override
    public void initialize() {
        loadAndShowMainMenu();
        view.syncAudioControls(audio.getVolume(), audio.isMuted());
    }

    private void loadAndShowMainMenu() {
        try {
            List<AchievementRecord> records = dao.getAllLeaderboard();
            view.showMainMenu(records, "Terhubung ke MySQL: dbecowarrior.tachievement (" + records.size() + " pemain)");
        } catch (SQLException ex) {
            view.showMainMenu(Collections.emptyList(),
                    "Peringatan DB: Gagal terhubung ke MySQL dbecowarrior (" + ex.getMessage() + ")");
        }
        audio.playBgm("bgm_menu");
    }

    @Override
    public void onPlayClicked(String rawUsername) {
        String username = (rawUsername == null) ? "" : rawUsername.trim();
        if (username.isEmpty()) {
            audio.playSfx("sfx_error");
            view.showErrorDialog("Silakan masukkan Username terlebih dahulu sebelum menekan Mulai!");
            return;
        }
        if (username.length() > 32) {
            username = username.substring(0, 32);
        }

        audio.playSfx("sfx_click");
        AchievementRecord record;
        try {
            record = dao.registerIfAbsent(username);
        } catch (SQLException ex) {
            view.showErrorDialog("Gagal menyimpan/memuat username ke database MySQL:\n" + ex.getMessage());
            return;
        }

        model.startNewSession(record);
        view.showGameplay(model);
        view.showPauseOverlay(false);
        audio.playBgm("bgm_game");
        startGameLoop();
    }

    private synchronized void startGameLoop() {
        if (loopThread != null && loopThread.isAlive()) {
            return;
        }
        running = true;
        loopThread = new Thread(this, "BeachEcoWarrior-GameLoop");
        loopThread.setDaemon(true);
        loopThread.start();
    }

    private synchronized void stopGameLoop() {
        running = false;
        if (loopThread != null) {
            try {
                loopThread.join(400);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            loopThread = null;
        }
    }

    @Override
    public void run() {
        long prevTime = System.nanoTime();
        final long targetFrameNanos = 1_000_000_000L / 60L;

        while (running) {
            long now = System.nanoTime();
            double dt = (now - prevTime) / 1_000_000_000.0;
            prevTime = now;
            if (dt > 0.05) {
                dt = 0.05;
            }

            if (model.getGameState() == GameState.PLAYING) {
                model.update(dt);
                SwingUtilities.invokeLater(view::refreshGameplay);
            }

            long elapsed = System.nanoTime() - now;
            long sleepMillis = (targetFrameNanos - elapsed) / 1_000_000L;
            if (sleepMillis > 0) {
                try {
                    Thread.sleep(sleepMillis);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    @Override
    public void onArenaMouseClicked(int x, int y) {
        model.handleArenaClick(x, y);
        view.refreshGameplay();
    }

    @Override
    public void onArenaMouseMoved(int x, int y) {
        model.handleArenaHover(x, y);
    }

    @Override
    public void onPauseToggle() {
        GameState state = model.getGameState();
        if (state == GameState.PLAYING) {
            model.setGameState(GameState.PAUSED);
            audio.playSfx("sfx_click");
            view.syncAudioControls(audio.getVolume(), audio.isMuted());
            view.showPauseOverlay(true);
            view.refreshGameplay();
        } else if (state == GameState.PAUSED) {
            onResumeClicked();
        }
    }

    @Override
    public void onResumeClicked() {
        if (model.getGameState() == GameState.PAUSED) {
            audio.playSfx("sfx_click");
            model.setGameState(GameState.PLAYING);
            view.showPauseOverlay(false);
            view.refreshGameplay();
        }
    }

    @Override
    public void onRestartClicked() {
        audio.playSfx("sfx_click");
        persistSessionIfNeeded();
        AchievementRecord latest = model.getCurrentPlayerRecord();
        if (latest != null) {
            try {
                AchievementRecord refreshed = dao.findByUsername(latest.getUsername());
                if (refreshed != null) {
                    latest = refreshed;
                }
            } catch (SQLException ignored) {
            }
        }
        model.startNewSession(latest);
        view.showGameplay(model);
        view.showPauseOverlay(false);
        audio.playBgm("bgm_game");
        startGameLoop();
    }

    @Override
    public void onSpaceStopGame() {
        GameState state = model.getGameState();
        if (state == GameState.PLAYING || state == GameState.PAUSED) {
            audio.playSfx("sfx_click");
            onReturnToMainMenu();
        }
    }

    @Override
    public void onReturnToMainMenu() {
        audio.playSfx("sfx_click");
        stopGameLoop();
        persistSessionIfNeeded();
        model.setGameState(GameState.MAIN_MENU);
        loadAndShowMainMenu();
    }

    @Override
    public void onQuitClicked() {
        audio.playSfx("sfx_click");
        stopGameLoop();
        persistSessionIfNeeded();
        audio.stopBgm();
        System.exit(0);
    }

    @Override
    public void onVolumeChanged(float volume) {
        audio.setVolume(volume);
        view.syncAudioControls(audio.getVolume(), audio.isMuted());
    }

    @Override
    public void onMuteToggled() {
        audio.setMuted(!audio.isMuted());
        view.syncAudioControls(audio.getVolume(), audio.isMuted());
    }

    private void persistSessionIfNeeded() {
        if (model.isSessionSaved()) {
            return;
        }
        AchievementRecord rec = model.getCurrentPlayerRecord();
        if (rec == null) {
            return;
        }
        int des = model.getDestroyersDefeated();
        int pol = model.getTotalPollutionCleaned();
        int pts = model.getSessionScore();
        model.markSessionSaved();
        if (des == 0 && pol == 0 && pts == 0) {
            return;
        }
        try {
            dao.accumulateSession(rec.getUsername(), des, pol, pts);
            rec.addSessionStats(des, pol, pts);
        } catch (SQLException ex) {
            SwingUtilities.invokeLater(() ->
                    view.showErrorDialog("Gagal menyimpan hasil ke MySQL:\n" + ex.getMessage()));
        }
    }

    @Override
    public void onPlaySfx(String sfxKey) {
        audio.playSfx(sfxKey);
    }

    @Override
    public void onGameEnded(GameState finalState) {
        running = false; // Hentikan loop thread dengan bersih
        persistSessionIfNeeded();
        SwingUtilities.invokeLater(() -> {
            view.refreshGameplay();
            view.showEndGameOverlay(finalState, model);
        });
    }
}
