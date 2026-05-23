package com.wordrush.util;

import com.wordrush.model.MatchHistory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the match_history table.
 */
public class MatchHistoryDAO {

    /**
     * Save a completed game session to the database.
     */
    public static void saveMatch(int playerId, int wpm, double accuracy,
                                  String difficulty, int wordsDestroyed,
                                  int wordsMissed, int score) throws SQLException {
        Connection conn = DatabaseConnection.getConnection();
        String sql = """
            INSERT INTO match_history
                (player_id, wpm, accuracy, difficulty, words_destroyed, words_missed, score)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, playerId);
            stmt.setInt(2, wpm);
            stmt.setDouble(3, accuracy);
            stmt.setString(4, difficulty);
            stmt.setInt(5, wordsDestroyed);
            stmt.setInt(6, wordsMissed);
            stmt.setInt(7, score);
            stmt.executeUpdate();
        }
    }

    /**
     * Fetch all match history for a player, newest first.
     */
    public static List<MatchHistory> getHistoryForPlayer(int playerId) throws SQLException {
        Connection conn = DatabaseConnection.getConnection();
        String sql = """
            SELECT id, wpm, accuracy, difficulty, words_destroyed, words_missed, score, played_at
            FROM match_history
            WHERE player_id = ?
            ORDER BY played_at DESC
            """;
        List<MatchHistory> list = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, playerId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("played_at");
                LocalDateTime ldt = ts != null ? ts.toLocalDateTime() : null;
                list.add(new MatchHistory(
                    rs.getInt("id"),
                    rs.getInt("wpm"),
                    rs.getDouble("accuracy"),
                    rs.getString("difficulty"),
                    rs.getInt("words_destroyed"),
                    rs.getInt("words_missed"),
                    rs.getInt("score"),
                    ldt
                ));
            }
        }
        return list;
    }
}
