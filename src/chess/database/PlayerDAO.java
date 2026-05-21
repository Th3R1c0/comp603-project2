package chess.database;

import java.util.List;

/**
 * Data Access Object interface for Players.
 */
public interface PlayerDAO {
    List<PlayerProfile> getAllPlayers();
    PlayerProfile getPlayer(String username);
    boolean registerPlayer(String username);
    void updateStats(String username, String outcome); // "win", "loss", "draw"
}
