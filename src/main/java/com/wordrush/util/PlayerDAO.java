package com.wordrush.util;

import com.wordrush.model.Player;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;
import java.time.LocalDateTime;

/**
 * Data Access Object for the players table.
 * All DB logic for auth lives here, not in controllers.
 */
public class PlayerDAO {

    /**
     * Register a new player. Returns the created Player, or null if username taken.
     * Password is hashed with BCrypt before storage.
     */
    public static Player register(String username, String plainPassword) throws SQLException {
        Connection conn = DatabaseConnection.getConnection();

        // Check if username already exists
        String checkSql = "SELECT id FROM players WHERE username = ?";
        try (PreparedStatement check = conn.prepareStatement(checkSql)) {
            check.setString(1, username);
            ResultSet rs = check.executeQuery();
            if (rs.next()) return null; // username taken
        }

        String hash = BCrypt.hashpw(plainPassword, BCrypt.gensalt());
        String insertSql = "INSERT INTO players (username, password_hash) VALUES (?, ?) RETURNING id, created_at";

        try (PreparedStatement stmt = conn.prepareStatement(insertSql)) {
            stmt.setString(1, username);
            stmt.setString(2, hash);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Player p = new Player();
                p.setId(rs.getInt("id"));
                p.setUsername(username);
                p.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                return p;
            }
        }
        return null;
    }

    /**
     * Attempt login. Returns the Player on success, null on bad credentials.
     */
    public static Player login(String username, String plainPassword) throws SQLException {
        Connection conn = DatabaseConnection.getConnection();
        String sql = "SELECT id, username, password_hash, created_at FROM players WHERE username = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String storedHash = rs.getString("password_hash");
                if (BCrypt.checkpw(plainPassword, storedHash)) {
                    Player p = new Player();
                    p.setId(rs.getInt("id"));
                    p.setUsername(rs.getString("username"));
                    p.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    return p;
                }
            }
        }
        return null; // wrong username or password
    }

    /**
     * Get the personal best WPM for a player (used in Lobby screen).
     */
    public static int getPersonalBestWpm(int playerId) throws SQLException {
        Connection conn = DatabaseConnection.getConnection();
        String sql = "SELECT COALESCE(MAX(wpm), 0) AS best FROM match_history WHERE player_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, playerId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("best");
        }
        return 0;
    }
}
