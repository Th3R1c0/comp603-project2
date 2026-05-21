package chess.database;

import chess.model.GameState;
import java.util.List;

/**
 * Data Access Object interface for Saved Games.
 */
public interface SavedGameDAO {
    List<SavedGameRecord> getAllSavedGames();
    SavedGameRecord getSavedGame(String gameName);
    boolean saveGame(String gameName, String whitePlayer, String blackPlayer, GameState state);
    boolean deleteGame(String gameName);
}
