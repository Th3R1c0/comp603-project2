package chess.database;

import chess.model.GameState;
import chess.persistence.BoardSerializer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Derby database implementation of SavedGameDAO.
 */
public class DerbySavedGameDAO implements SavedGameDAO {

    private final DatabaseManager dbManager;

    public DerbySavedGameDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }

    @Override
    public List<SavedGameRecord> getAllSavedGames() {
        List<SavedGameRecord> list = new ArrayList<>();
        String sql = "SELECT game_name, white_player, black_player, board_state, current_turn, move_count FROM SAVED_GAMES ORDER BY save_time DESC";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String gameName = rs.getString("game_name");
                String white = rs.getString("white_player");
                String black = rs.getString("black_player");
                String stateStr = rs.getString("board_state");
                GameState state = BoardSerializer.deserialize(stateStr);
                
                list.add(new SavedGameRecord(gameName, white, black, state));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all saved games: " + e.getMessage());
        }
        return list;
    }

    @Override
    public SavedGameRecord getSavedGame(String gameName) {
        String sql = "SELECT game_name, white_player, black_player, board_state FROM SAVED_GAMES WHERE game_name = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, gameName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String white = rs.getString("white_player");
                    String black = rs.getString("black_player");
                    String stateStr = rs.getString("board_state");
                    GameState state = BoardSerializer.deserialize(stateStr);
                    return new SavedGameRecord(gameName, white, black, state);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting saved game " + gameName + ": " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean saveGame(String gameName, String whitePlayer, String blackPlayer, GameState state) {
        if (gameName == null || gameName.trim().isEmpty() || state == null) {
            return false;
        }
        gameName = gameName.trim();
        String serializedState = BoardSerializer.serialize(state);
        String turnStr = state.getCurrentTurn().toString();
        int moveCount = state.getMoveCount();

        boolean exists = (getSavedGame(gameName) != null);
        String sql;
        if (exists) {
            sql = "UPDATE SAVED_GAMES SET white_player = ?, black_player = ?, board_state = ?, current_turn = ?, move_count = ?, save_time = CURRENT_TIMESTAMP WHERE game_name = ?";
        } else {
            sql = "INSERT INTO SAVED_GAMES (white_player, black_player, board_state, current_turn, move_count, game_name) VALUES (?, ?, ?, ?, ?, ?)";
        }

        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, whitePlayer);
            ps.setString(2, blackPlayer);
            ps.setString(3, serializedState);
            ps.setString(4, turnStr);
            ps.setInt(5, moveCount);
            ps.setString(6, gameName);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error saving game " + gameName + ": " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteGame(String gameName) {
        String sql = "DELETE FROM SAVED_GAMES WHERE game_name = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, gameName);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting game " + gameName + ": " + e.getMessage());
            return false;
        }
    }
}
