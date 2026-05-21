package chess.database;

import chess.model.GameState;

/**
 * Model class representing a saved chess game record in the database.
 */
public class SavedGameRecord {
    private final String gameName;
    private final String whitePlayer;
    private final String blackPlayer;
    private final GameState gameState;

    public SavedGameRecord(String gameName, String whitePlayer, String blackPlayer, GameState gameState) {
        this.gameName = gameName;
        this.whitePlayer = whitePlayer;
        this.blackPlayer = blackPlayer;
        this.gameState = gameState;
    }

    public String getGameName() { return gameName; }
    public String getWhitePlayer() { return whitePlayer; }
    public String getBlackPlayer() { return blackPlayer; }
    public GameState getGameState() { return gameState; }
}
