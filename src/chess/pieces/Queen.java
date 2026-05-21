package chess.pieces;

import chess.model.Board;
import chess.model.Color;
import chess.model.Position;
import java.util.ArrayList;
import java.util.List;

public class Queen extends Piece {

    public Queen(Color color, Position position) {
        super(color, position);
    }

    @Override
    public boolean isValidMove(Position dest, Board board) {
        return getPossibleMoves(board).contains(dest);
    }

    @Override
    public List<Position> getPossibleMoves(Board board) {
        List<Position> moves = new ArrayList<>();
        // Combines rook + bishop directions
        addSlidingMoves(moves, board,
            new int[]{ 1, -1,  0,  0,  1,  1, -1, -1},
            new int[]{ 0,  0,  1, -1,  1, -1,  1, -1});
        return moves;
    }

    @Override public String getSymbol() { return color == Color.WHITE ? "Q" : "q"; }
    @Override public String getType()   { return "Queen"; }

    @Override
    public Piece copy() {
        Queen q = new Queen(color, position);
        q.hasMoved = this.hasMoved;
        return q;
    }
}
