package chess.pieces;

import chess.model.Board;
import chess.model.Color;
import chess.model.Position;
import java.util.List;

/**
 * Abstract base class for all chess pieces.
 * Demonstrates abstraction, inheritance, and polymorphism.
 */
public abstract class Piece {

    protected Color    color;
    protected Position position;
    protected boolean  hasMoved;

    public Piece(Color color, Position position) {
        this.color    = color;
        this.position = position;
        this.hasMoved = false;
    }

    public Color    getColor()    { return color; }
    public Position getPosition() { return position; }
    public boolean  hasMoved()    { return hasMoved; }

    public void setPosition(Position position) { this.position = position; }
    public void setHasMoved(boolean hasMoved)  { this.hasMoved = hasMoved; }

    public abstract boolean       isValidMove(Position dest, Board board);
    public abstract List<Position> getPossibleMoves(Board board);
    public abstract String        getSymbol();
    public abstract String        getType();
    public abstract Piece         copy();

    /** Returns true if destination is empty or holds an enemy piece. */
    protected boolean isEmptyOrEnemy(Position dest, Board board) {
        Piece target = board.getPiece(dest);
        return target == null || target.getColor() != this.color;
    }

    /**
     * Adds all sliding moves (rook/bishop/queen) along given direction vectors.
     * Stops when a piece is hit; adds capture if it is an enemy.
     */
    protected void addSlidingMoves(List<Position> moves, Board board,
                                   int[] rowDirs, int[] colDirs) {
        for (int d = 0; d < rowDirs.length; d++) {
            int r = position.getRow() + rowDirs[d];
            int c = position.getCol() + colDirs[d];
            while (r >= 0 && r <= 7 && c >= 0 && c <= 7) {
                Position dest   = new Position(r, c);
                Piece    target = board.getPiece(dest);
                if (target == null) {
                    moves.add(dest);
                } else {
                    if (target.getColor() != this.color) moves.add(dest);
                    break;
                }
                r += rowDirs[d];
                c += colDirs[d];
            }
        }
    }
}
