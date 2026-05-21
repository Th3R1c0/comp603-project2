package chess.player;

import chess.model.Board;
import chess.model.Color;
import chess.model.Move;
import chess.pieces.Piece;
import java.util.List;

/**
 * Greedy strategy — prefers moves that capture the highest-value enemy piece.
 * Falls back to a random move if no captures are available.
 */
public class GreedyMoveStrategy implements IMoveStrategy {

    private static int pieceValue(Piece p) {
        if (p == null) return 0;
        switch (p.getType()) {
            case "Queen":  return 9;
            case "Rook":   return 5;
            case "Bishop":
            case "Knight": return 3;
            case "Pawn":   return 1;
            default:       return 0;
        }
    }

    @Override
    public Move selectMove(Board board, Color color) {
        List<Move> legal = board.getLegalMoves(color);
        if (legal.isEmpty()) return null;

        Move best      = null;
        int  bestValue = -1;

        for (Move move : legal) {
            Piece target = board.getPiece(move.getTo());
            int   value  = pieceValue(target);
            if (value > bestValue) {
                bestValue = value;
                best      = move;
            }
        }
        return best != null ? best : legal.get(0);
    }
}
