package view;

import model.*;
import presenter.GameContract;
import util.AssetManager;
import util.PixelTheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Tampilan permainan yang menggabungkan bilah HUD atas, kanvas arena pesisir interaktif,
 * pemilihan target dengan mouse, dan pintasan papan ketik (Spasi -> Menu Utama, P/Esc -> Jeda).
 */
public class GamePanel extends JPanel {
    private final GameContract.Presenter presenter;
    private final AssetManager assets = AssetManager.getInstance();

    private GameModel model;

    // Komponen HUD
    private final JLabel scoreValueLbl = new JLabel("0 / " + GameModel.TARGET_SCORE);
    private final JLabel destroyerValueLbl = new JLabel("0 / " + GameModel.TARGET_DESTROYERS);
    private final JLabel cleanedValueLbl = new JLabel("0");
    private final JLabel statusHudLbl = new JLabel("AKTIF");
    private final JLabel playerInfoLbl = new JLabel("-");
    private final JProgressBar cleanlinessBar = new JProgressBar(0, 100);
    private final ArenaCanvas canvas = new ArenaCanvas();

    public GamePanel(GameContract.Presenter presenter) {
        this.presenter = presenter;
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(PixelTheme.WINDOW_WIDTH, PixelTheme.WINDOW_HEIGHT));

        add(buildHudBar(), BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);
        registerKeyBindings();
    }

    private JPanel buildHudBar() {
        JPanel hud = new JPanel(new BorderLayout(12, 0));
        hud.setPreferredSize(new Dimension(PixelTheme.WINDOW_WIDTH, PixelTheme.HUD_HEIGHT));
        hud.setBackground(PixelTheme.HUD_BG);
        hud.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, PixelTheme.INK_DARK),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)
        ));

        JPanel statsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        statsRow.setOpaque(false);

        statsRow.add(makeStatChip("icon_score", "Nilai", scoreValueLbl, PixelTheme.GOLD));
        statsRow.add(makeStatChip("icon_destroyer", "Destroyer", destroyerValueLbl, PixelTheme.DANGER_RED));
        statsRow.add(makeStatChip("icon_pollution", "Dibersihkan", cleanedValueLbl, PixelTheme.ECO_BRIGHT));

        // Bilah kebersihan pantai
        JPanel cleanPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        cleanPanel.setOpaque(false);
        JLabel cleanIcon = new JLabel(new ImageIcon(assets.getImage("icon_cleanliness")));
        JLabel cleanTitle = new JLabel("Kebersihan:");
        cleanTitle.setFont(PixelTheme.FONT_SMALL);
        cleanTitle.setForeground(PixelTheme.FOAM_LIGHT);

        cleanlinessBar.setValue(100);
        cleanlinessBar.setStringPainted(true);
        cleanlinessBar.setString("100%");
        cleanlinessBar.setFont(PixelTheme.FONT_SMALL);
        cleanlinessBar.setForeground(PixelTheme.ECO_BRIGHT);
        cleanlinessBar.setBackground(PixelTheme.INK_DARK);
        cleanlinessBar.setPreferredSize(new Dimension(115, 22));

        cleanPanel.add(cleanIcon);
        cleanPanel.add(cleanTitle);
        cleanPanel.add(cleanlinessBar);
        statsRow.add(cleanPanel);

        // Status dan peringkat pemain
        JPanel rightRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 4));
        rightRow.setOpaque(false);

        JPanel stateCol = new JPanel(new GridLayout(2, 1, 0, 2));
        stateCol.setOpaque(false);
        statusHudLbl.setFont(PixelTheme.FONT_SMALL);
        statusHudLbl.setForeground(PixelTheme.SURF_CYAN);
        playerInfoLbl.setFont(PixelTheme.FONT_SMALL);
        playerInfoLbl.setForeground(PixelTheme.SAND_LIGHT);
        stateCol.add(playerInfoLbl);
        stateCol.add(statusHudLbl);
        stateCol.setPreferredSize(new Dimension(230, 38));

        JButton pauseBtn = PixelTheme.createButton("JEDA", PixelTheme.SAND_DARK, PixelTheme.GOLD, PixelTheme.INK_DARK);
        pauseBtn.setFont(PixelTheme.FONT_BODY_BOLD);
        pauseBtn.setFocusable(false);
        pauseBtn.addActionListener(e -> presenter.onPauseToggle());

        rightRow.add(stateCol);
        rightRow.add(pauseBtn);

        hud.add(statsRow, BorderLayout.CENTER);
        hud.add(rightRow, BorderLayout.EAST);
        return hud;
    }

    private JPanel makeStatChip(String iconKey, String title, JLabel valueLbl, Color valueColor) {
        JPanel chip = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        chip.setOpaque(false);
        JLabel icon = new JLabel(new ImageIcon(assets.getImage(iconKey)));
        JPanel textCol = new JPanel();
        textCol.setOpaque(false);
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
        JLabel lbl = new JLabel(title);
        lbl.setFont(PixelTheme.FONT_SMALL);
        lbl.setForeground(PixelTheme.FOAM_LIGHT);
        valueLbl.setFont(PixelTheme.FONT_BODY_BOLD);
        valueLbl.setForeground(valueColor);
        textCol.add(lbl);
        textCol.add(valueLbl);
        chip.add(icon);
        chip.add(textCol);
        return chip;
    }

    private void registerKeyBindings() {
        InputMap im = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();

        im.put(KeyStroke.getKeyStroke("SPACE"), "stopToMenu");
        am.put("stopToMenu", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                presenter.onSpaceStopGame();
            }
        });

        im.put(KeyStroke.getKeyStroke("P"), "togglePause");
        im.put(KeyStroke.getKeyStroke("ESCAPE"), "togglePause");
        am.put("togglePause", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                presenter.onPauseToggle();
            }
        });
    }

    public void bindModel(GameModel model) {
        this.model = model;
        refreshView();
    }

    public void refreshView() {
        if (model == null) return;
        scoreValueLbl.setText(model.getSessionScore() + " / " + GameModel.TARGET_SCORE);
        destroyerValueLbl.setText(model.getDestroyersDefeated() + " / " + GameModel.TARGET_DESTROYERS);
        cleanedValueLbl.setText(String.valueOf(model.getTotalPollutionCleaned()));

        int clean = model.getCleanlinessPercent();
        cleanlinessBar.setValue(clean);
        cleanlinessBar.setString(clean + "%");
        if (clean >= 65) {
            cleanlinessBar.setForeground(PixelTheme.ECO_BRIGHT);
        } else if (clean >= 38) {
            cleanlinessBar.setForeground(PixelTheme.GOLD);
        } else {
            cleanlinessBar.setForeground(PixelTheme.DANGER_RED);
        }

        AchievementRecord rec = model.getCurrentPlayerRecord();
        if (rec != null) {
            playerInfoLbl.setText(rec.getUsername() + " [" + rec.getRankTitle() + "]");
        }
        statusHudLbl.setText("Status: " + model.getGameState().name());
        canvas.repaint();
    }

    /**
     * Kanvas seni piksel 2D khusus untuk menggambar medan, bunker, unit, pencemaran, dan efek.
     */
    private class ArenaCanvas extends JPanel {
        ArenaCanvas() {
            setPreferredSize(new Dimension(PixelTheme.ARENA_WIDTH, PixelTheme.ARENA_HEIGHT));
            setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));

            MouseAdapter mouseHandler = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    int ax = toArenaX(e.getX());
                    int ay = toArenaY(e.getY());
                    presenter.onArenaMouseClicked(ax, ay);
                }

                @Override
                public void mouseMoved(MouseEvent e) {
                    int ax = toArenaX(e.getX());
                    int ay = toArenaY(e.getY());
                    presenter.onArenaMouseMoved(ax, ay);
                }
            };
            addMouseListener(mouseHandler);
            addMouseMotionListener(mouseHandler);
        }

        private int toArenaX(int screenX) {
            return (int) Math.round(screenX * ((double) PixelTheme.ARENA_WIDTH / Math.max(1, getWidth())));
        }

        private int toArenaY(int screenY) {
            return (int) Math.round(screenY * ((double) PixelTheme.ARENA_HEIGHT / Math.max(1, getHeight())));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (model == null) return;

            Graphics2D g2 = (Graphics2D) g.create();
            double sx = (double) getWidth() / PixelTheme.ARENA_WIDTH;
            double sy = (double) getHeight() / PixelTheme.ARENA_HEIGHT;
            g2.scale(sx, sy);

            // 1. Medan dan dekorasi Spritewell
            TerrainRenderer.drawTerrain(g2, model.getMap(), assets);

            // 2. Garis penugasan target aktif
            List<EcoWarrior> ecos = model.getEcoWarriorsSnapshot();
            drawTargetLines(g2, ecos);

            // 3. Ancaman pencemaran
            List<PollutionThreat> threats = model.getThreatsSnapshot();
            for (PollutionThreat pt : threats) {
                if (!pt.isActive()) continue;
                BufferedImage img = assets.getImage(pt.getSpriteKey());
                if (img != null) {
                    int dx = (int) Math.round(pt.getX() - img.getWidth() / 2.0);
                    int dy = (int) Math.round(pt.getY() - img.getHeight() / 2.0 + pt.getRenderOffsetY());
                    g2.drawImage(img, dx, dy, null);
                }
            }

            // 4. Bunker
            drawBunker(g2, model.getDestroyerBunker(), "Bunker Destroyer", PixelTheme.DANGER_RED);
            drawBunker(g2, model.getEcoBunker(), "Bunker Eco Warrior", PixelTheme.ECO_BRIGHT);

            // 5. Karakter (Destroyer dan Eco Warrior)
            List<DestroyerUnit> enemies = model.getDestroyersSnapshot();
            for (DestroyerUnit du : enemies) {
                if (du.isActive()) {
                    drawUnit(g2, du, false);
                }
            }
            EcoWarrior selected = model.getSelectedWarrior();
            for (EcoWarrior ew : ecos) {
                if (ew.isActive()) {
                    drawUnit(g2, ew, ew == selected);
                }
            }

            // 6. Retikel dan label sorotan target yang diarahkan
            Targetable hovered = model.getHoveredTarget();
            if (hovered != null && hovered.isActive()) {
                BufferedImage ring = assets.getImage("target_ring");
                if (ring != null) {
                    g2.drawImage(ring, (int) hovered.getX() - ring.getWidth() / 2,
                            (int) hovered.getY() - ring.getHeight() / 2, null);
                }
                drawTag(g2, hovered.getDisplayName() + " (+" + hovered.getScoreReward() + ")",
                        (int) hovered.getX(), (int) hovered.getY() - 30, PixelTheme.INK_DARK, PixelTheme.GOLD);
            }

            // 7. Efek partikel dan pop-up terapung
            for (VisualEffect fx : model.getEffectsSnapshot()) {
                BufferedImage frame = assets.getFrame(fx.getSheetKey(), 0, fx.getFrameIndex());
                if (frame != null) {
                    g2.drawImage(frame, (int) fx.getX() - frame.getWidth() / 2,
                            (int) fx.getY() - frame.getHeight() / 2, null);
                }
                if (fx.getPopupText() != null) {
                    int floatY = (int) (fx.getY() - 24 - fx.getProgress() * 22);
                    Color txtColor = fx.isWarning() ? PixelTheme.DANGER_RED : PixelTheme.GOLD;
                    drawTag(g2, fx.getPopupText(), (int) fx.getX(), floatY, PixelTheme.INK_DARK, txtColor);
                }
            }

            // 8. Bilah panduan dan umpan balik bawah
            drawBottomOverlay(g2);

            g2.dispose();
        }

        private void drawTargetLines(Graphics2D g2, List<EcoWarrior> ecos) {
            Stroke old = g2.getStroke();
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                    10f, new float[]{6f, 6f}, 0f));
            for (EcoWarrior ew : ecos) {
                Targetable t = ew.getAssignedTarget();
                if (ew.isActive() && t != null && t.isActive()) {
                    g2.setColor(ew.getAllowedZone() == TerrainZone.BEACH
                            ? new Color(124, 196, 90, 175)
                            : new Color(94, 224, 200, 175));
                    g2.drawLine((int) ew.getX(), (int) ew.getY(), (int) t.getX(), (int) t.getY());
                    g2.drawOval((int) t.getX() - 20, (int) t.getY() - 20, 40, 40);
                }
            }
            g2.setStroke(old);
        }

        private void drawBunker(Graphics2D g2, Bunker bunker, String label, Color accent) {
            BufferedImage img = assets.getImage(bunker.getSpriteKey());
            if (img == null) return;
            int dx = (int) (bunker.getX() - img.getWidth() / 2.0);
            int dy = (int) (bunker.getY() - img.getHeight() / 2.0);
            g2.drawImage(img, dx, dy, null);

            // Bilah kemajuan produksi di bawah bunker
            int barW = 76;
            int bx = (int) bunker.getX() - barW / 2;
            int by = dy + img.getHeight() + 3;
            g2.setColor(PixelTheme.INK_DARK);
            g2.fillRect(bx - 1, by - 1, barW + 2, 7);
            g2.setColor(accent);
            g2.fillRect(bx, by, (int) (barW * bunker.getSpawnProgress()), 5);

            drawTag(g2, label, (int) bunker.getX(), dy - 8, PixelTheme.INK_DARK, Color.WHITE);
        }

        private void drawUnit(Graphics2D g2, CharacterUnit unit, boolean isSelected) {
            BufferedImage frame = assets.getFrame(unit.getSpriteKey(), unit.getAnimRow(), unit.getAnimCol());
            if (frame == null) return;
            int w = frame.getWidth();
            int h = frame.getHeight();
            int cx = (int) Math.round(unit.getX());
            int cy = (int) Math.round(unit.getY());

            // Bayangan lembut di bawah unit
            g2.setColor(new Color(15, 17, 34, 65));
            g2.fillOval(cx - 14, cy + 12, 28, 10);

            if (isSelected) {
                g2.setColor(PixelTheme.GOLD);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawOval(cx - 22, cy - 22, 44, 44);
            }

            if (unit.isFacingLeft()) {
                g2.drawImage(frame, cx + w / 2, cy - h / 2, -w, h, null);
            } else {
                g2.drawImage(frame, cx - w / 2, cy - h / 2, null);
            }
        }

        private void drawTag(Graphics2D g2, String text, int cx, int y, Color bg, Color fg) {
            g2.setFont(PixelTheme.FONT_SMALL);
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(text);
            int pad = 6;
            int rx = Math.max(4, Math.min(PixelTheme.ARENA_WIDTH - tw - pad * 2 - 4, cx - tw / 2 - pad));
            int ry = Math.max(4, y - fm.getAscent());
            g2.setColor(new Color(bg.getRed(), bg.getGreen(), bg.getBlue(), 205));
            g2.fillRect(rx, ry, tw + pad * 2, fm.getHeight() + 2);
            g2.setColor(fg);
            g2.drawString(text, rx + pad, ry + fm.getAscent() + 1);
        }

        private void drawBottomOverlay(Graphics2D g2) {
            int barH = 30;
            int y = PixelTheme.ARENA_HEIGHT - barH;
            g2.setColor(new Color(15, 22, 34, 200));
            g2.fillRect(0, y, PixelTheme.ARENA_WIDTH, barH);

            g2.setFont(PixelTheme.FONT_SMALL);
            g2.setColor(model.isStatusWarning() ? PixelTheme.DANGER_RED : PixelTheme.GOLD);
            g2.drawString(model.getStatusBanner(), 14, y + 19);

            String controls = "[SPACE] Menu Utama   |   [P / ESC] Pause";
            int cw = g2.getFontMetrics().stringWidth(controls);
            g2.setColor(PixelTheme.FOAM_LIGHT);
            g2.drawString(controls, PixelTheme.ARENA_WIDTH - cw - 14, y + 19);
        }
    }
}
