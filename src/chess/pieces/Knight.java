package chess.pieces;

import chess.model.Board;
import chess.model.Color;
import chess.model.Position;
import java.util.ArrayList;
import java.util.List;

public class Knight extends Piece {

    public Knight(Color color, Position position) {
        super(color, position);
    }

    @Override
    public boolean isValidMove(Position dest, Board board) {
        return getPossibleMoves(board).contains(dest);
    }

    @Override
    public List<Position> getPossibleMoves(Board board) {
        List<Position> moves  = new ArrayList<>();
        int row = position.getRow();
        int col = position.getCol();
        int[][] deltas = {{2,1},{2,-1},{-2,1},{-2,-1},{1,2},{1,-2},{-1,2},{-1,-2}};
        for (int[] d : deltas) {
            Position dest = new Position(row + d[0], col + d[1]);
            if (dest.isValid() && isEmptyOrEnemy(dest, board)) {
                moves.add(dest);
            }
        }
        return moves;
    }

    @Override public String getSymbol() { return color == Color.WHITE ? "N" : "n"; }
    @Override public String getType()   { return "Knight"; }

    @Override
    public Piece copy() {
        Knight k = new Knight(color, position);
        k.hasMoved = this.hasMoved;
        return k;
    }
}
