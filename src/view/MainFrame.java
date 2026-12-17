package view;

import model.AchievementRecord;
import model.GameModel;
import model.GameState;
import presenter.GameContract;
import presenter.GamePresenter;
import util.PixelTheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

/**
 * JFrame desktop utama yang mengelola menu utama, permainan, lapisan jeda, dan layar akhir permainan.
 */
public class MainFrame extends JFrame implements GameContract.View {
    private static final String CARD_MENU = "MENU";
    private static final String CARD_GAME = "GAME";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel rootCards = new JPanel(cardLayout);

    private final GameContract.Presenter presenter;
    private final MainMenuPanel mainMenuPanel;
    private final GamePanel gamePanel;
    private final PauseOverlayPanel pauseOverlayPanel;
    private final EndGamePanel endGamePanel;

    public MainFrame() {
        super("BEACH ECO WARRIOR - Penjaga Pesisir Pantai");
        this.presenter = new GamePresenter(this);
        this.mainMenuPanel = new MainMenuPanel(presenter);
        this.gamePanel = new GamePanel(presenter);
        this.pauseOverlayPanel = new PauseOverlayPanel(presenter);
        this.endGamePanel = new EndGamePanel(presenter);

        pauseOverlayPanel.setVisible(false);
        endGamePanel.setVisible(false);

        JLayeredPane gameLayers = new JLayeredPane() {
            @Override
            public void doLayout() {
                int w = getWidth();
                int h = getHeight();
                for (Component c : getComponents()) {
                    c.setBounds(0, 0, w, h);
                }
            }
        };
        gameLayers.setPreferredSize(new Dimension(PixelTheme.WINDOW_WIDTH, PixelTheme.WINDOW_HEIGHT));
        gameLayers.add(gamePanel, JLayeredPane.DEFAULT_LAYER);
        gameLayers.add(pauseOverlayPanel, JLayeredPane.PALETTE_LAYER);
        gameLayers.add(endGamePanel, JLayeredPane.MODAL_LAYER);

        rootCards.add(mainMenuPanel, CARD_MENU);
        rootCards.add(gameLayers, CARD_GAME);

        setContentPane(rootCards);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                presenter.onQuitClicked();
            }
        });
        setResizable(true);
        pack();
        setMinimumSize(new Dimension(920, 560));
        setLocationRelativeTo(null);

        presenter.initialize();
    }

    @Override
    public void showMainMenu(List<AchievementRecord> leaderboard, String dbStatusMessage) {
        pauseOverlayPanel.setVisible(false);
        endGamePanel.setVisible(false);
        mainMenuPanel.setLeaderboard(leaderboard, dbStatusMessage);
        cardLayout.show(rootCards, CARD_MENU);
    }

    @Override
    public void showGameplay(GameModel model) {
        pauseOverlayPanel.setVisible(false);
        endGamePanel.setVisible(false);
        gamePanel.bindModel(model);
        cardLayout.show(rootCards, CARD_GAME);
        gamePanel.requestFocusInWindow();
    }

    @Override
    public void refreshGameplay() {
        gamePanel.refreshView();
    }

    @Override
    public void showPauseOverlay(boolean visible) {
        pauseOverlayPanel.setVisible(visible);
        if (!visible) {
            gamePanel.requestFocusInWindow();
        }
    }

    @Override
    public void showEndGameOverlay(GameState finalState, GameModel model) {
        pauseOverlayPanel.setVisible(false);
        endGamePanel.updateResults(finalState, model);
        endGamePanel.setVisible(true);
    }

    @Override
    public void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(this, message, "Informasi", JOptionPane.WARNING_MESSAGE);
    }

    @Override
    public void syncAudioControls(float volume, boolean muted) {
        mainMenuPanel.syncAudio(volume, muted);
        pauseOverlayPanel.syncAudio(volume, muted);
    }
}
