package database;

import model.AchievementRecord;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Objek akses data untuk tabel {@code tachievement(username, destroyer, fire, achievement)}.
 * <p>
 * Kolom {@code fire} menyimpan total pencemaran lingkungan yang dibersihkan (sampah pantai + laut dan tumpahan minyak)
 * sebagai adaptasi pesisir dari spesifikasi DPBO.
 */
public class AchievementDAO {

    public List<AchievementRecord> getAllLeaderboard() throws SQLException {
        List<AchievementRecord> list = new ArrayList<>();
        String sql = "SELECT username, destroyer, fire, achievement FROM tachievement "
                + "ORDER BY achievement DESC, destroyer DESC, fire DESC, username ASC";
        try (Connection conn = DatabaseManager.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new AchievementRecord(
                        rs.getString("username"),
                        rs.getInt("destroyer"),
                        rs.getInt("fire"),
                        rs.getInt("achievement")
                ));
            }
        }
        return list;
    }

    public AchievementRecord findByUsername(String username) throws SQLException {
        String sql = "SELECT username, destroyer, fire, achievement FROM tachievement WHERE username = ?";
        try (Connection conn = DatabaseManager.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new AchievementRecord(
                            rs.getString("username"),
                            rs.getInt("destroyer"),
                            rs.getInt("fire"),
                            rs.getInt("achievement")
                    );
                }
            }
        }
        return null;
    }

    /**
     * Menambahkan baris pemain baru hanya jika username belum ada di {@code tachievement}.
     */
    public AchievementRecord registerIfAbsent(String username) throws SQLException {
        AchievementRecord existing = findByUsername(username);
        if (existing != null) {
            return existing;
        }
        String insert = "INSERT INTO tachievement (username, destroyer, fire, achievement) VALUES (?, 0, 0, 0)";
        try (Connection conn = DatabaseManager.getConnection();
            PreparedStatement ps = conn.prepareStatement(insert)) {
            ps.setString(1, username);
            ps.executeUpdate();
        }
        return new AchievementRecord(username, 0, 0, 0);
    }

    public void accumulateSession(String username, int addedDestroyer, int addedFire, int addedAchievement)
            throws SQLException {
        String sql = "UPDATE tachievement SET destroyer = destroyer + ?, fire = fire + ?, achievement = achievement + ? "
                + "WHERE username = ?";
        try (Connection conn = DatabaseManager.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, addedDestroyer);
            ps.setInt(2, addedFire);
            ps.setInt(3, addedAchievement);
            ps.setString(4, username);
            ps.executeUpdate();
        }
    }
}
