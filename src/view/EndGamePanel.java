package view;

import model.AchievementBadge;
import model.GameModel;
import model.GameState;
import presenter.GameContract;
import util.PixelTheme;

import javax.swing.*;
import java.awt.*;
import java.util.Set;

/**
 * Lapisan kemenangan atau permainan selesai yang menampilkan statistik pantai akhir,
 * lencana, tombol bermain lagi, dan menu utama.
 */
public class EndGamePanel extends JPanel {
    private final JLabel resultTitle = new JLabel("", SwingConstants.CENTER);
    private final JLabel resultSubtitle = new JLabel("", SwingConstants.CENTER);
    private final JLabel statsArea = new JLabel("", SwingConstants.CENTER);
    private final JLabel badgesArea = new JLabel("", SwingConstants.CENTER);

    public EndGamePanel(GameContract.Presenter presenter) {
        setLayout(new GridBagLayout());
        setOpaque(false);

        JPanel card = new JPanel();
        card.setBackground(PixelTheme.PANEL_CREAM);
        card.setBorder(PixelTheme.pixelBorder(PixelTheme.INK_DARK, PixelTheme.DEEP_TEAL, 24, 34));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(540, 440));

        resultTitle.setFont(PixelTheme.FONT_TITLE.deriveFont(32f));
        resultTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        resultSubtitle.setFont(PixelTheme.FONT_BODY_BOLD);
        resultSubtitle.setForeground(PixelTheme.INK_DARK);
        resultSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        statsArea.setFont(PixelTheme.FONT_BODY_BOLD);
        statsArea.setForeground(PixelTheme.INK_DARK);
        statsArea.setAlignmentX(Component.CENTER_ALIGNMENT);

        badgesArea.setFont(PixelTheme.FONT_SMALL);
        badgesArea.setForeground(PixelTheme.DEEP_TEAL);
        badgesArea.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 4));
        btnRow.setOpaque(false);
        JButton playAgainBtn = PixelTheme.createButton("MAIN LAGI", PixelTheme.ECO_GREEN, PixelTheme.ECO_BRIGHT, Color.WHITE);
        playAgainBtn.setFont(PixelTheme.FONT_HEADER);
        playAgainBtn.addActionListener(e -> presenter.onRestartClicked());

        JButton menuBtn = PixelTheme.createButton("MENU UTAMA", PixelTheme.DEEP_TEAL, PixelTheme.OCEAN_TEAL, Color.WHITE);
        menuBtn.setFont(PixelTheme.FONT_HEADER);
        menuBtn.addActionListener(e -> presenter.onReturnToMainMenu());

        btnRow.add(playAgainBtn);
        btnRow.add(menuBtn);

        card.add(resultTitle);
        card.add(Box.createVerticalStrut(4));
        card.add(resultSubtitle);
        card.add(Box.createVerticalStrut(14));
        card.add(statsArea);
        card.add(Box.createVerticalStrut(12));
        card.add(badgesArea);
        card.add(Box.createVerticalStrut(18));
        card.add(btnRow);

        add(card);
    }

    public void updateResults(GameState finalState, GameModel model) {
        boolean victory = (finalState == GameState.VICTORY);
        if (victory) {
            resultTitle.setText("KEMENANGAN!");
            resultTitle.setForeground(PixelTheme.ECO_GREEN);
            resultSubtitle.setText("Pantai dan laut berhasil diselamatkan dari pencemaran!");
        } else {
            resultTitle.setText("PERMAINAN SELESAI");
            resultTitle.setForeground(PixelTheme.DANGER_RED);
            resultSubtitle.setText("Kebersihan pantai turun di bawah batas aman (" + GameModel.MIN_CLEANLINESS_GAME_OVER + "%).");
        }

        int totalTrash = model.getBeachTrashCleaned() + model.getOceanTrashCleaned();
        String bonusText = (model.getCleanlinessBonus() > 0)
                ? " (+Bonus Kebersihan: " + model.getCleanlinessBonus() + ")"
                : "";
        String playerName = (model.getCurrentPlayerRecord() != null)
                ? model.getCurrentPlayerRecord().getUsername()
                : "-";

        statsArea.setText("<html><div style='text-align:center; line-height:1.5;'>"
                + "Pemain: <b>" + playerName + "</b><br>"
                + "Total Achievement Sesi: <b>" + model.getSessionScore() + "</b>" + bonusText + "<br>"
                + "Total Musuh Dikalahkan (Destroyer): <b>" + model.getDestroyersDefeated() + "</b><br>"
                + "Total Sampah Dibersihkan (Pantai + Laut): <b>" + totalTrash + "</b>"
                + " (" + model.getBeachTrashCleaned() + " pantai, " + model.getOceanTrashCleaned() + " laut)<br>"
                + "Total Tumpahan Minyak Dibersihkan: <b>" + model.getOilSpillsCleaned() + "</b><br>"
                + "Kebersihan Pantai Akhir: <b>" + model.getCleanlinessPercent() + "%</b>"
                + "</div></html>");

        Set<AchievementBadge> badges = model.getUnlockedBadgesSnapshot();
        if (badges.isEmpty()) {
            badgesArea.setText("<html><div style='text-align:center;'>Achievement Khusus: Belum terbuka pada sesi ini</div></html>");
        } else {
            StringBuilder sb = new StringBuilder("<html><div style='text-align:center;'><b>Achievement Khusus Terbuka:</b><br>");
            for (AchievementBadge b : badges) {
                sb.append("★ ").append(b.getTitle()).append(" ");
            }
            sb.append("</div></html>");
            badgesArea.setText(sb.toString());
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(new Color(15, 22, 34, 170));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }
}
