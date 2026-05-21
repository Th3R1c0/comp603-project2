package chess.pieces;

import chess.model.Board;
import chess.model.Color;
import chess.model.Position;
import java.util.ArrayList;
import java.util.List;

public class Pawn extends Piece {

    public Pawn(Color color, Position position) {
        super(color, position);
    }

    @Override
    public boolean isValidMove(Position dest, Board board) {
        return getPossibleMoves(board).contains(dest);
    }

    @Override
    public List<Position> getPossibleMoves(Board board) {
        List<Position> moves = new ArrayList<>();
        int row = position.getRow();
        int col = position.getCol();
        int dir = (color == Color.WHITE) ? 1 : -1;

        // One step forward
        Position oneForward = new Position(row + dir, col);
        if (oneForward.isValid() && board.getPiece(oneForward) == null) {
            moves.add(oneForward);
            // Two steps forward from starting rank
            if (!hasMoved) {
                Position twoForward = new Position(row + 2 * dir, col);
                if (twoForward.isValid() && board.getPiece(twoForward) == null) {
                    moves.add(twoForward);
                }
            }
        }

        // Diagonal captures (normal + en passant)
        for (int dc : new int[]{-1, 1}) {
            Position diag = new Position(row + dir, col + dc);
            if (diag.isValid()) {
                Piece target = board.getPiece(diag);
                if (target != null && target.getColor() != color) {
                    moves.add(diag);
                }
                Position ep = board.getEnPassantTarget();
                if (ep != null && ep.equals(diag)) {
                    moves.add(diag);
                }
            }
        }
        return moves;
    }

    @Override public String getSymbol() { return color == Color.WHITE ? "P" : "p"; }
    @Override public String getType()   { return "Pawn"; }

    @Override
    public Piece copy() {
        Pawn p = new Pawn(color, position);
        p.hasMoved = this.hasMoved;
        return p;
    }
}
