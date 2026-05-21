package chess.player;

import chess.model.Board;
import chess.model.Color;
import chess.model.Move;
import java.util.List;
import java.util.Random;

/**
 * Picks a random legal move. Simple but demonstrates the Strategy Pattern.
 */
public class RandomMoveStrategy implements IMoveStrategy {

    private final Random rng = new Random();

    @Override
    public Move selectMove(Board board, Color color) {
        List<Move> legal = board.getLegalMoves(color);
        if (legal.isEmpty()) return null;
        return legal.get(rng.nextInt(legal.size()));
    }
}
