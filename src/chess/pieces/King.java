package chess.pieces;

import chess.model.Board;
import chess.model.Color;
import chess.model.Position;
import java.util.ArrayList;
import java.util.List;

public class King extends Piece {

    public King(Color color, Position position) {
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

        // Normal one-square moves in all 8 directions
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue;
                Position dest = new Position(row + dr, col + dc);
                if (dest.isValid() && isEmptyOrEnemy(dest, board)) {
                    moves.add(dest);
                }
            }
        }

        // Castling — only if king has not moved and is not currently in check
        if (!hasMoved && !board.isInCheck(color)) {
            Color enemy = color.opposite();

            // Kingside
            if (board.getCastlingRights().canCastleKingside(color)) {
                Position sq1    = new Position(row, col + 1);
                Position sq2    = new Position(row, col + 2);
                Piece    rook   = board.getPiece(new Position(row, 7));
                if (rook != null && !rook.hasMoved()
                        && board.getPiece(sq1) == null
                        && board.getPiece(sq2) == null
                        && !board.isSquareAttacked(sq1, enemy)
                        && !board.isSquareAttacked(sq2, enemy)) {
                    moves.add(sq2);
                }
            }

            // Queenside
            if (board.getCastlingRights().canCastleQueenside(color)) {
                Position sq1    = new Position(row, col - 1);
                Position sq2    = new Position(row, col - 2);
                Position sq3    = new Position(row, col - 3);
                Piece    rook   = board.getPiece(new Position(row, 0));
                if (rook != null && !rook.hasMoved()
                        && board.getPiece(sq1) == null
                        && board.getPiece(sq2) == null
                        && board.getPiece(sq3) == null
                        && !board.isSquareAttacked(sq1, enemy)
                        && !board.isSquareAttacked(sq2, enemy)) {
                    moves.add(sq2);
                }
            }
        }
        return moves;
    }

    @Override public String getSymbol() { return color == Color.WHITE ? "K" : "k"; }
    @Override public String getType()   { return "King"; }

    @Override
    public Piece copy() {
        King k = new King(color, position);
        k.hasMoved = this.hasMoved;
        return k;
    }
}
