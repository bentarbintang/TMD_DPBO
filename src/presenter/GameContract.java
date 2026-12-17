package presenter;

import model.AchievementRecord;
import model.GameModel;
import model.GameState;

import java.util.List;

/**
 * Kontrak MVP yang memisahkan tampilan Swing dari simulasi permainan dan penyimpanan database.
 */
public interface GameContract {
    interface View {
        void showMainMenu(List<AchievementRecord> leaderboard, String dbStatusMessage);
        void showGameplay(GameModel model);
        void refreshGameplay();
        void showPauseOverlay(boolean visible);
        void showEndGameOverlay(GameState finalState, GameModel model);
        void showErrorDialog(String message);
        void syncAudioControls(float volume, boolean muted);
    }

    interface Presenter {
        void initialize();
        void onPlayClicked(String rawUsername);
        void onArenaMouseClicked(int x, int y);
        void onArenaMouseMoved(int x, int y);
        void onPauseToggle();
        void onResumeClicked();
        void onRestartClicked();
        void onReturnToMainMenu();
        void onSpaceStopGame();
        void onQuitClicked();
        void onVolumeChanged(float volume);
        void onMuteToggled();
    }
}
