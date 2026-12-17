package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Mengelola koneksi JDBC MySQL ke {@code dbecowarrior} dan memastikan tabel {@code tachievement} tersedia.
 */
public class DatabaseManager {
    private static final String HOST = "localhost";
    private static final String PORT = "3306";
    private static final String DB_NAME = "dbecowarrior";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME
            + "?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private static boolean initialized = false;

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("MySQL JDBC Driver tidak ditemukan di classpath!", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
        if (!initialized) {
            ensureSchema(conn);
            initialized = true;
        }
        return conn;
    }

    private static void ensureSchema(Connection conn) throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS tachievement (
                    username VARCHAR(64) PRIMARY KEY,
                    destroyer INT NOT NULL DEFAULT 0,
                    fire INT NOT NULL DEFAULT 0,
                    achievement INT NOT NULL DEFAULT 0
                )
                """;
        try (Statement st = conn.createStatement()) {
            st.executeUpdate(sql);
        }
    }
}
