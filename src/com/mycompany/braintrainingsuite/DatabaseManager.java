package com.mycompany.braintrainingsuite;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Database connectivity layer (SQLite + JDBC).
 *
 * The database file "brain_training.db" is created automatically in the
 * project folder the first time the program runs. No separate database
 * server or manual setup is required.
 */
public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:brain_training.db";

    public DatabaseManager() {
        initializeDatabase();
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    /** Creates the tables if they do not already exist. */
    public final void initializeDatabase() {
        String playersTable = "CREATE TABLE IF NOT EXISTS players (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, age INTEGER NOT NULL, total_score INTEGER NOT NULL DEFAULT 0, games_played INTEGER NOT NULL DEFAULT 0)";
        String sessionsTable = "CREATE TABLE IF NOT EXISTS game_sessions (id INTEGER PRIMARY KEY AUTOINCREMENT, player_id INTEGER NOT NULL, game_name TEXT NOT NULL, score INTEGER NOT NULL, played_at TEXT NOT NULL, FOREIGN KEY (player_id) REFERENCES players(id))";
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.execute(playersTable);
            stmt.execute(sessionsTable);
        } catch (SQLException e) {
            throw new RuntimeException("Database initialize nahi ho saka: " + e.getMessage(), e);
        }
    }

    /** Inserts a new player and returns it with its generated database id. */
    public Player addPlayer(String name, int age) {
        String sql = "INSERT INTO players(name, age, total_score, games_played) VALUES(?, ?, 0, 0)";
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setInt(2, age);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                int id = keys.next() ? keys.getInt(1) : 0;
                return new Player(id, name, age, 0, 0);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Player save nahi ho saka: " + e.getMessage(), e);
        }
    }

    /** Returns every registered player from the database. */
    public List<Player> getAllPlayers() {
        List<Player> players = new ArrayList<>();
        String sql = "SELECT id, name, age, total_score, games_played FROM players ORDER BY id";
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                players.add(new Player(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getInt("total_score"),
                        rs.getInt("games_played")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Players load nahi ho sakay: " + e.getMessage(), e);
        }
        return players;
    }

    /**
     * Saves one finished game session and updates the player's total score
     * and games-played count in the same transaction.
     */
    public void saveGameSession(Player player, String gameName, int score) {
        String insertSession = "INSERT INTO game_sessions(player_id, game_name, score, played_at) VALUES(?, ?, ?, ?)";
        String updatePlayer = "UPDATE players SET total_score = total_score + ?, games_played = games_played + 1 WHERE id = ?";
        String playedAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(insertSession);
                 PreparedStatement ps2 = conn.prepareStatement(updatePlayer)) {
                ps1.setInt(1, player.getId());
                ps1.setString(2, gameName);
                ps1.setInt(3, score);
                ps1.setString(4, playedAt);
                ps1.executeUpdate();

                ps2.setInt(1, score);
                ps2.setInt(2, player.getId());
                ps2.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Game session save nahi ho saka: " + e.getMessage(), e);
        }
        player.addScore(score);
    }

    /** One row of a player's game history. */
    public static class SessionRecord {
        private final String gameName;
        private final int score;
        private final String playedAt;
        public SessionRecord(String gameName, int score, String playedAt) {
            this.gameName = gameName;
            this.score = score;
            this.playedAt = playedAt;
        }
        public String gameName() { return gameName; }
        public int score() { return score; }
        public String playedAt() { return playedAt; }
    }

    public List<SessionRecord> getPlayerHistory(int playerId) {
        List<SessionRecord> history = new ArrayList<>();
        String sql = "SELECT game_name, score, played_at FROM game_sessions WHERE player_id = ? ORDER BY id DESC";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, playerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    history.add(new SessionRecord(rs.getString("game_name"), rs.getInt("score"), rs.getString("played_at")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("History load nahi ho saki: " + e.getMessage(), e);
        }
        return history;
    }

    /** Game-wise statistics for one player, built from saved sessions. */
    public List<GameStats> getPlayerGameStats(int playerId) {
        String[] gameNames = {"Memory Matrix Game", "Mental Math Game", "Number Sequence Game", "Word Analogies Game"};
        List<GameStats> statsList = new ArrayList<>();
        for (String gameName : gameNames) {
            statsList.add(new GameStats(gameName));
        }
        String sql = "SELECT game_name, score, played_at FROM game_sessions WHERE player_id = ? ORDER BY id";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, playerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    for (GameStats stats : statsList) {
                        if (stats.getGameName().equals(rs.getString("game_name"))) {
                            stats.addScore(rs.getInt("score"), rs.getString("played_at"));
                        }
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Statistics load nahi ho sakay: " + e.getMessage(), e);
        }
        return statsList;
    }
}
