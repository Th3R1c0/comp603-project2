package chess.player;

import chess.model.Board;
import chess.model.Color;
import chess.model.Move;

/**
 * Interface for any player (human or AI).
 * Allows GameController to treat both interchangeably — Open/Closed Principle.
 */
public interface IPlayer {
    Color  getColor();
    String getName();
    Move   makeMove(Board board);
}
