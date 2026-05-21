package chess.pieces;

import chess.model.Board;
import chess.model.Color;
import chess.model.Position;
import java.util.ArrayList;
import java.util.List;

public class Bishop extends Piece {

    public Bishop(Color color, Position position) {
        super(color, position);
    }

    @Override
    public boolean isValidMove(Position dest, Board board) {
        return getPossibleMoves(board).contains(dest);
    }

    @Override
    public List<Position> getPossibleMoves(Board board) {
        List<Position> moves = new ArrayList<>();
        addSlidingMoves(moves, board,
            new int[]{ 1,  1, -1, -1},
            new int[]{ 1, -1,  1, -1});
        return moves;
    }

    @Override public String getSymbol() { return color == Color.WHITE ? "B" : "b"; }
    @Override public String getType()   { return "Bishop"; }

    @Override
    public Piece copy() {
        Bishop b = new Bishop(color, position);
        b.hasMoved = this.hasMoved;
        return b;
    }
}
