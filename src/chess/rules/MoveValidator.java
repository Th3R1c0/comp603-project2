package chess.rules;

import chess.model.Board;
import chess.model.Move;
import chess.pieces.Piece;

/**
 * Separated from Board to satisfy the Single Responsibility Principle.
 * MoveValidator decides whether a move is legal (i.e., does not leave
 * the moving player's own king in check).
 */
public class MoveValidator {

    /**
     * Returns true if the move is legal on the given board.
     * A move is legal if:
     *  1. The piece at 'from' exists and belongs to the moving side.
     *  2. The destination is in the piece's possible-move list.
     *  3. Executing the move does not leave the moving king in check.
     */
    public boolean isLegalMove(Move move, Board board) {
        Piece piece = board.getPiece(move.getFrom());
        if (piece == null) return false;
        if (!piece.getPossibleMoves(board).contains(move.getTo())) return false;
        return !wouldLeaveKingInCheck(move, board);
    }

    /**
     * Deep-clones the board, applies the move on the clone, then checks
     * whether the moving player's king is in check on the clone.
     */
    public boolean wouldLeaveKingInCheck(Move move, Board board) {
        Board clone = new Board(board);
        Piece clonedPiece = clone.getPiece(move.getFrom());
        if (clonedPiece == null) return true;
        Move cloneMove = new Move(move.getFrom(), move.getTo(), clonedPiece);
        clone.applyMove(cloneMove);
        return clone.isInCheck(clonedPiece.getColor());
    }
}
