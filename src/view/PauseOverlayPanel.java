package view;

import presenter.GameContract;
import util.PixelTheme;

import javax.swing.*;
import java.awt.*;

/**
 * Lapisan menu jeda semi-transparan yang menghentikan permainan dan menyediakan
 * melanjutkan, memulai ulang, menu utama, keluar, serta pengaturan volume audio.
 */
public class PauseOverlayPanel extends JPanel {
    private final JSlider volumeSlider = new JSlider(0, 100, 70);
    private final JButton muteButton;
    private boolean syncingAudio = false;

    public PauseOverlayPanel(GameContract.Presenter presenter) {
        setLayout(new GridBagLayout());
        setOpaque(false);

        JPanel card = new JPanel();
        card.setBackground(PixelTheme.PANEL_CREAM);
        card.setBorder(PixelTheme.pixelBorder(PixelTheme.INK_DARK, PixelTheme.DEEP_TEAL, 22, 32));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("PERMAINAN DIJEDA");
        title.setFont(PixelTheme.FONT_TITLE.deriveFont(28f));
        title.setForeground(PixelTheme.DEEP_TEAL);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel hint = new JLabel("Tekan Lanjut atau [P / ESC] untuk melanjutkan");
        hint.setFont(PixelTheme.FONT_SMALL);
        hint.setForeground(PixelTheme.INK_DARK);
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton resumeBtn = PixelTheme.createButton("LANJUT", PixelTheme.ECO_GREEN, PixelTheme.ECO_BRIGHT, Color.WHITE);
        JButton restartBtn = PixelTheme.createButton("ULANGI", PixelTheme.OCEAN_TEAL, PixelTheme.SURF_CYAN, Color.WHITE);
        JButton menuBtn = PixelTheme.createButton("MENU UTAMA", PixelTheme.SAND_DARK, PixelTheme.GOLD, PixelTheme.INK_DARK);
        JButton quitBtn = PixelTheme.createButton("KELUAR", PixelTheme.DANGER_DARK, PixelTheme.DANGER_RED, Color.WHITE);

        Dimension btnSize = new Dimension(230, 42);
        for (JButton b : new JButton[]{resumeBtn, restartBtn, menuBtn, quitBtn}) {
            b.setMaximumSize(btnSize);
            b.setPreferredSize(btnSize);
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        resumeBtn.addActionListener(e -> presenter.onResumeClicked());
        restartBtn.addActionListener(e -> presenter.onRestartClicked());
        menuBtn.addActionListener(e -> presenter.onReturnToMainMenu());
        quitBtn.addActionListener(e -> presenter.onQuitClicked());

        JPanel volPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
        volPanel.setOpaque(false);
        JLabel volLbl = new JLabel("Volume:");
        volLbl.setFont(PixelTheme.FONT_SMALL);
        volLbl.setForeground(PixelTheme.INK_DARK);

        volumeSlider.setOpaque(false);
        volumeSlider.setPreferredSize(new Dimension(130, 24));
        volumeSlider.addChangeListener(e -> {
            if (!syncingAudio) {
                presenter.onVolumeChanged(volumeSlider.getValue() / 100.0f);
            }
        });

        muteButton = PixelTheme.createButton("NYALA", PixelTheme.DEEP_TEAL, PixelTheme.OCEAN_TEAL, Color.WHITE);
        muteButton.setFont(PixelTheme.FONT_SMALL);
        muteButton.addActionListener(e -> presenter.onMuteToggled());

        volPanel.add(volLbl);
        volPanel.add(volumeSlider);
        volPanel.add(muteButton);

        card.add(title);
        card.add(Box.createVerticalStrut(6));
        card.add(hint);
        card.add(Box.createVerticalStrut(18));
        card.add(resumeBtn);
        card.add(Box.createVerticalStrut(10));
        card.add(restartBtn);
        card.add(Box.createVerticalStrut(10));
        card.add(menuBtn);
        card.add(Box.createVerticalStrut(10));
        card.add(quitBtn);
        card.add(Box.createVerticalStrut(14));
        card.add(volPanel);

        add(card);
    }

    public void syncAudio(float volume, boolean muted) {
        syncingAudio = true;
        volumeSlider.setValue(Math.round(volume * 100));
        muteButton.setText(muted ? "MATI" : "NYALA");
        syncingAudio = false;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(new Color(15, 22, 34, 155));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }
}
