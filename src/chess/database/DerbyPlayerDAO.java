package chess.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Derby database implementation of PlayerDAO.
 */
public class DerbyPlayerDAO implements PlayerDAO {

    private final DatabaseManager dbManager;

    public DerbyPlayerDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }

    @Override
    public List<PlayerProfile> getAllPlayers() {
        List<PlayerProfile> list = new ArrayList<>();
        String sql = "SELECT username, wins, losses, draws FROM PLAYERS ORDER BY wins DESC, username ASC";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                list.add(new PlayerProfile(
                    rs.getString("username"),
                    rs.getInt("wins"),
                    rs.getInt("losses"),
                    rs.getInt("draws")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all players: " + e.getMessage());
        }
        return list;
    }

    @Override
    public PlayerProfile getPlayer(String username) {
        String sql = "SELECT username, wins, losses, draws FROM PLAYERS WHERE username = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new PlayerProfile(
                        rs.getString("username"),
                        rs.getInt("wins"),
                        rs.getInt("losses"),
                        rs.getInt("draws")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting player " + username + ": " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean registerPlayer(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        username = username.trim();
        if (getPlayer(username) != null) {
            return false; // Player already exists
        }
        String sql = "INSERT INTO PLAYERS (username, wins, losses, draws) VALUES (?, 0, 0, 0)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error registering player " + username + ": " + e.getMessage());
            return false;
        }
    }

    @Override
    public void updateStats(String username, String outcome) {
        String column;
        switch (outcome.toLowerCase()) {
            case "win":
                column = "wins";
                break;
            case "loss":
                column = "losses";
                break;
            case "draw":
                column = "draws";
                break;
            default:
                return;
        }
        String sql = "UPDATE PLAYERS SET " + column + " = " + column + " + 1 WHERE username = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error updating " + outcome + " stats for player " + username + ": " + e.getMessage());
        }
    }
}
