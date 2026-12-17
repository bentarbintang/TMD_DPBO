package view;

import model.AchievementRecord;
import model.ArenaMap;
import presenter.GameContract;
import util.AssetManager;
import util.PixelTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Tampilan menu utama yang menampilkan latar pantai Spritewell, masukan username,
 * papan peringkat MySQL lengkap, kontrol audio, serta tindakan bermain dan keluar.
 */
public class MainMenuPanel extends JPanel {
    private final ArenaMap backdropMap = new ArenaMap();
    private final AssetManager assets = AssetManager.getInstance();

    private final JTextField usernameField = new JTextField(18);
    private final DefaultTableModel tableModel;
    private final JTable leaderboardTable;
    private final JLabel dbStatusLabel = new JLabel("Memuat leaderboard...");
    private final JSlider volumeSlider = new JSlider(0, 100, 70);
    private final JButton muteButton;

    private boolean syncingAudio = false;

    public MainMenuPanel(GameContract.Presenter presenter) {
        setLayout(new GridBagLayout());
        setPreferredSize(new Dimension(PixelTheme.WINDOW_WIDTH, PixelTheme.WINDOW_HEIGHT));

        JPanel card = new JPanel(new BorderLayout(0, 14)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(PixelTheme.PANEL_CREAM);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(PixelTheme.pixelBorder(PixelTheme.INK_DARK, PixelTheme.DEEP_TEAL, 20, 26));
        card.setPreferredSize(new Dimension(760, 580));

        // --- Bagian atas: Judul dan subjudul ---
        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("BEACH ECO WARRIOR", SwingConstants.CENTER);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setFont(PixelTheme.FONT_TITLE);
        titleLabel.setForeground(PixelTheme.DEEP_TEAL);
        titleLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        JLabel subtitleLabel = new JLabel("~ Penjaga Pesisir Pantai ~", SwingConstants.CENTER);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitleLabel.setFont(PixelTheme.FONT_SUBTITLE);
        subtitleLabel.setForeground(PixelTheme.ECO_GREEN);
        subtitleLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(4));
        headerPanel.add(subtitleLabel);

        // --- Bilah masukan username ---
        JPanel inputRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        inputRow.setOpaque(false);
        JLabel userLbl = new JLabel("Username:");
        userLbl.setFont(PixelTheme.FONT_BODY_BOLD);
        userLbl.setForeground(PixelTheme.INK_DARK);

        usernameField.setFont(PixelTheme.FONT_HEADER);
        usernameField.setForeground(PixelTheme.INK_DARK);
        usernameField.setBackground(Color.WHITE);
        usernameField.setBorder(PixelTheme.pixelBorder(PixelTheme.INK_DARK, PixelTheme.SAND_DARK, 4, 8));
        usernameField.addActionListener(e -> presenter.onPlayClicked(usernameField.getText()));

        inputRow.add(userLbl);
        inputRow.add(usernameField);

        // --- Tabel papan peringkat (tachievement: username, achievement, destroyer, fire) ---
        String[] cols = {"username", "achievement", "destroyer", "fire (dibersihkan)"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        leaderboardTable = new JTable(tableModel);
        leaderboardTable.setFont(PixelTheme.FONT_BODY);
        leaderboardTable.setRowHeight(26);
        leaderboardTable.setSelectionBackground(PixelTheme.FOAM_LIGHT);
        leaderboardTable.setSelectionForeground(PixelTheme.INK_DARK);
        leaderboardTable.setGridColor(PixelTheme.SAND_DARK);
        leaderboardTable.getTableHeader().setFont(PixelTheme.FONT_BODY_BOLD);
        leaderboardTable.getTableHeader().setBackground(PixelTheme.DEEP_TEAL);
        leaderboardTable.getTableHeader().setForeground(Color.WHITE);
        leaderboardTable.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 1; i < 4; i++) {
            leaderboardTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Mengklik baris pemain yang ada mengisi username secara otomatis
        leaderboardTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int r = leaderboardTable.getSelectedRow();
                if (r >= 0) {
                    Object val = tableModel.getValueAt(r, 0);
                    if (val != null) {
                        usernameField.setText(val.toString());
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(leaderboardTable);
        scrollPane.setBorder(PixelTheme.pixelBorder(PixelTheme.INK_DARK, PixelTheme.OCEAN_TEAL, 2, 2));
        scrollPane.setPreferredSize(new Dimension(680, 230));

        JPanel centerBox = new JPanel(new BorderLayout(0, 10));
        centerBox.setOpaque(false);
        centerBox.add(inputRow, BorderLayout.NORTH);
        centerBox.add(scrollPane, BorderLayout.CENTER);

        dbStatusLabel.setFont(PixelTheme.FONT_SMALL);
        dbStatusLabel.setForeground(PixelTheme.DEEP_TEAL);
        dbStatusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        centerBox.add(dbStatusLabel, BorderLayout.SOUTH);

        // --- Kontrol bawah: Bermain, Keluar, Volume, Kredit ---
        JPanel buttonsRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 4));
        buttonsRow.setOpaque(false);
        JButton playBtn = PixelTheme.createButton("  MULAI  ", PixelTheme.ECO_GREEN, PixelTheme.ECO_BRIGHT, Color.WHITE);
        playBtn.setFont(PixelTheme.FONT_HEADER);
        playBtn.addActionListener(e -> presenter.onPlayClicked(usernameField.getText()));

        JButton quitBtn = PixelTheme.createButton("  KELUAR  ", PixelTheme.DANGER_DARK, PixelTheme.DANGER_RED, Color.WHITE);
        quitBtn.setFont(PixelTheme.FONT_HEADER);
        quitBtn.addActionListener(e -> presenter.onQuitClicked());

        buttonsRow.add(playBtn);
        buttonsRow.add(quitBtn);

        JPanel audioRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 2));
        audioRow.setOpaque(false);
        JLabel volLbl = new JLabel("Volume:");
        volLbl.setFont(PixelTheme.FONT_SMALL);
        volLbl.setForeground(PixelTheme.INK_DARK);

        volumeSlider.setOpaque(false);
        volumeSlider.setPreferredSize(new Dimension(140, 24));
        volumeSlider.addChangeListener(e -> {
            if (!syncingAudio) {
                presenter.onVolumeChanged(volumeSlider.getValue() / 100.0f);
            }
        });

        muteButton = PixelTheme.createButton("Suara: ON", PixelTheme.OCEAN_TEAL, PixelTheme.SURF_CYAN, Color.WHITE);
        muteButton.setFont(PixelTheme.FONT_SMALL);
        muteButton.addActionListener(e -> presenter.onMuteToggled());

        audioRow.add(volLbl);
        audioRow.add(volumeSlider);
        audioRow.add(muteButton);

        JLabel creditLbl = new JLabel(
                "Seni oleh Spritewell (https://spritewell.itch.io)  |  Kolom fire = pencemaran dibersihkan",
                SwingConstants.CENTER
        );
        creditLbl.setFont(PixelTheme.FONT_SMALL);
        creditLbl.setForeground(new Color(70, 75, 90));
        creditLbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        JPanel footerPanel = new JPanel();
        footerPanel.setOpaque(false);
        footerPanel.setLayout(new BoxLayout(footerPanel, BoxLayout.Y_AXIS));
        footerPanel.add(buttonsRow);
        footerPanel.add(Box.createVerticalStrut(4));
        footerPanel.add(audioRow);
        footerPanel.add(Box.createVerticalStrut(6));
        creditLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        footerPanel.add(creditLbl);

        card.add(headerPanel, BorderLayout.NORTH);
        card.add(centerBox, BorderLayout.CENTER);
        card.add(footerPanel, BorderLayout.SOUTH);

        add(card);
    }

    public void setLeaderboard(List<AchievementRecord> records, String statusMessage) {
        tableModel.setRowCount(0);
        for (AchievementRecord r : records) {
            tableModel.addRow(new Object[]{
                    r.getUsername(),
                    r.getAchievement(),
                    r.getDestroyer(),
                    r.getFire()
            });
        }
        dbStatusLabel.setText(statusMessage);
    }

    public void syncAudio(float volume, boolean muted) {
        syncingAudio = true;
        volumeSlider.setValue(Math.round(volume * 100));
        muteButton.setText(muted ? "Suara: OFF" : "Suara: ON");
        syncingAudio = false;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        // Gambar medan pantai Spritewell dengan skala yang rapi di seluruh latar menu
        double sx = (double) getWidth() / PixelTheme.ARENA_WIDTH;
        double sy = (double) getHeight() / PixelTheme.ARENA_HEIGHT;
        g2.scale(sx, sy);
        TerrainRenderer.drawTerrain(g2, backdropMap, assets);
        // Warna pantai yang lembut agar kartu menu tampak jelas
        g2.setColor(new Color(15, 25, 38, 65));
        g2.fillRect(0, 0, PixelTheme.ARENA_WIDTH, PixelTheme.ARENA_HEIGHT);
        g2.dispose();
    }
}
