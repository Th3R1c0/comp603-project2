package chess.persistence;

import chess.model.GameState;

/**
 * Interface for game persistence — allows swapping the storage mechanism
 * without changing GameController (Dependency Inversion Principle).
 */
public interface IPersistence {
    void      save(GameState state, String filename);
    GameState load(String filename);
}
