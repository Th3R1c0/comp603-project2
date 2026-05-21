package chess.player;

import chess.model.Board;
import chess.model.Color;
import chess.model.Move;

/**
 * Strategy interface for AI move selection.
 * Implementing this allows plugging in different AI strategies
 * without changing AIPlayer — Open/Closed Principle.
 */
public interface IMoveStrategy {
    Move selectMove(Board board, Color color);
}
