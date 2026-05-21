package chess.pieces;

import chess.model.Board;
import chess.model.Color;
import chess.model.Position;
import java.util.ArrayList;
import java.util.List;

public class Rook extends Piece {

    public Rook(Color color, Position position) {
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
            new int[]{1, -1,  0,  0},
            new int[]{0,  0,  1, -1});
        return moves;
    }

    @Override public String getSymbol() { return color == Color.WHITE ? "R" : "r"; }
    @Override public String getType()   { return "Rook"; }

    @Override
    public Piece copy() {
        Rook r = new Rook(color, position);
        r.hasMoved = this.hasMoved;
        return r;
    }
}
