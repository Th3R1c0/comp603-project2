package chess.model;

import chess.pieces.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages the 8x8 board grid, piece positions, move history,
 * en passant state, castling rights, and game-state detection.
 *
 * Single Responsibility: Board only manages state.
 * Move legality is delegated to MoveValidator.
 */
public class Board {

    private Piece[][]     grid;
    private List<Move>    moveHistory;
    private Position      enPassantTarget;
    private CastlingRights castlingRights;

    // ------------------------------------------------------------------ setup

    public Board() {
        grid           = new Piece[8][8];
        moveHistory    = new ArrayList<>();
        castlingRights = new CastlingRights();
        setupInitialPosition();
    }

    /** Deep-copy constructor used by MoveValidator to test moves safely. */
    public Board(Board other) {
        grid = new Piece[8][8];
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++)
                if (other.grid[r][c] != null)
                    grid[r][c] = other.grid[r][c].copy();
        moveHistory     = new ArrayList<>();          // history not needed for checks
        enPassantTarget = other.enPassantTarget;
        castlingRights  = other.castlingRights.copy();
    }

    private void setupInitialPosition() {
        // White back rank (row 0 = rank 1)
        grid[0][0] = new Rook  (Color.WHITE, new Position(0, 0));
        grid[0][1] = new Knight(Color.WHITE, new Position(0, 1));
        grid[0][2] = new Bishop(Color.WHITE, new Position(0, 2));
        grid[0][3] = new Queen (Color.WHITE, new Position(0, 3));
        grid[0][4] = new King  (Color.WHITE, new Position(0, 4));
        grid[0][5] = new Bishop(Color.WHITE, new Position(0, 5));
        grid[0][6] = new Knight(Color.WHITE, new Position(0, 6));
        grid[0][7] = new Rook  (Color.WHITE, new Position(0, 7));
        for (int c = 0; c < 8; c++)
            grid[1][c] = new Pawn(Color.WHITE, new Position(1, c));

        // Black back rank (row 7 = rank 8)
        grid[7][0] = new Rook  (Color.BLACK, new Position(7, 0));
        grid[7][1] = new Knight(Color.BLACK, new Position(7, 1));
        grid[7][2] = new Bishop(Color.BLACK, new Position(7, 2));
        grid[7][3] = new Queen (Color.BLACK, new Position(7, 3));
        grid[7][4] = new King  (Color.BLACK, new Position(7, 4));
        grid[7][5] = new Bishop(Color.BLACK, new Position(7, 5));
        grid[7][6] = new Knight(Color.BLACK, new Position(7, 6));
        grid[7][7] = new Rook  (Color.BLACK, new Position(7, 7));
        for (int c = 0; c < 8; c++)
            grid[6][c] = new Pawn(Color.BLACK, new Position(6, c));
    }

    // ---------------------------------------------------------------- getters

    public Piece         getPiece(Position pos)    { return pos.isValid() ? grid[pos.getRow()][pos.getCol()] : null; }
    public Position      getEnPassantTarget()      { return enPassantTarget; }
    public CastlingRights getCastlingRights()      { return castlingRights; }
    public List<Move>    getMoveHistory()          { return moveHistory; }

    public void setEnPassantTarget(Position pos)   { this.enPassantTarget = pos; }
    public void setCastlingRights(CastlingRights cr) { this.castlingRights = cr; }

    public void setPiece(Position pos, Piece piece) {
        grid[pos.getRow()][pos.getCol()] = piece;
        if (piece != null) piece.setPosition(pos);
    }

    // --------------------------------------------------------------- applyMove

    public void applyMove(Move move) {
        // Save undo state into the move object
        move.setSavedEnPassant(enPassantTarget);
        move.setSavedCastling(castlingRights.copy());

        Position from  = move.getFrom();
        Position to    = move.getTo();
        Piece    piece = getPiece(from);

        // Record normal capture
        Piece captured = getPiece(to);
        move.setCapturedPiece(captured);

        enPassantTarget = null;   // reset each move

        // ---- Pawn special moves ----
        if (piece instanceof Pawn) {
            int rowDiff = Math.abs(to.getRow() - from.getRow());
            if (rowDiff == 2) {
                // Double push — set en passant target square
                int epRow = (from.getRow() + to.getRow()) / 2;
                enPassantTarget = new Position(epRow, from.getCol());
            }
            // En passant capture
            if (from.getCol() != to.getCol() && captured == null) {
                move.setType(MoveType.EN_PASSANT);
                Position capturedPawnPos = new Position(from.getRow(), to.getCol());
                move.setCapturedPiece(getPiece(capturedPawnPos));
                setPiece(capturedPawnPos, null);
            }
            // Pawn promotion
            int promotionRow = (piece.getColor() == Color.WHITE) ? 7 : 0;
            if (to.getRow() == promotionRow && move.getType() == MoveType.NORMAL) {
                move.setType(MoveType.PROMOTION);
            }
        }

        // ---- King special moves (castling) ----
        if (piece instanceof King) {
            castlingRights.revokeAll(piece.getColor());
            int colDiff = to.getCol() - from.getCol();
            if (colDiff == 2) {
                move.setType(MoveType.CASTLE_KINGSIDE);
                Position rookFrom = new Position(from.getRow(), 7);
                Position rookTo   = new Position(from.getRow(), 5);
                Piece rook = getPiece(rookFrom);
                setPiece(rookFrom, null);
                setPiece(rookTo, rook);
                if (rook != null) rook.setHasMoved(true);
            } else if (colDiff == -2) {
                move.setType(MoveType.CASTLE_QUEENSIDE);
                Position rookFrom = new Position(from.getRow(), 0);
                Position rookTo   = new Position(from.getRow(), 3);
                Piece rook = getPiece(rookFrom);
                setPiece(rookFrom, null);
                setPiece(rookTo, rook);
                if (rook != null) rook.setHasMoved(true);
            }
        }

        // Revoke castling rights if a rook moves
        if (piece instanceof Rook) {
            if (from.equals(new Position(0, 0))) castlingRights.revokeQueenside(Color.WHITE);
            if (from.equals(new Position(0, 7))) castlingRights.revokeKingside(Color.WHITE);
            if (from.equals(new Position(7, 0))) castlingRights.revokeQueenside(Color.BLACK);
            if (from.equals(new Position(7, 7))) castlingRights.revokeKingside(Color.BLACK);
        }

        // Move the piece
        setPiece(from, null);
        if (move.getType() == MoveType.PROMOTION) {
            // Default promote to Queen; GameController will replace if needed
            Piece queen = new Queen(piece.getColor(), to);
            queen.setHasMoved(true);
            setPiece(to, queen);
        } else {
            setPiece(to, piece);
            piece.setHasMoved(true);
        }

        moveHistory.add(move);
    }

    // --------------------------------------------------------------- detection

    /** Returns true if the given color's king is currently in check. */
    public boolean isInCheck(Color color) {
        Position kingPos = findKing(color);
        if (kingPos == null) return false;
        return isSquareAttacked(kingPos, color.opposite());
    }

    /** Returns true if the given color has no legal moves and is in check. */
    public boolean isCheckmate(Color color) {
        return isInCheck(color) && getLegalMoves(color).isEmpty();
    }

    /** Returns true if the given color has no legal moves but is NOT in check. */
    public boolean isStalemate(Color color) {
        return !isInCheck(color) && getLegalMoves(color).isEmpty();
    }

    /** Returns all legal moves for the given color (moves that don't leave king in check). */
    public List<Move> getLegalMoves(Color color) {
        chess.rules.MoveValidator validator = new chess.rules.MoveValidator();
        List<Move> legal = new ArrayList<>();
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece piece = grid[r][c];
                if (piece == null || piece.getColor() != color) continue;
                Position from = new Position(r, c);
                for (Position to : piece.getPossibleMoves(this)) {
                    Move move = new Move(from, to, piece);
                    if (validator.isLegalMove(move, this)) {
                        legal.add(move);
                    }
                }
            }
        }
        return legal;
    }

    /** Returns true if the given square is attacked by attackerColor. */
    public boolean isSquareAttacked(Position pos, Color attackerColor) {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = grid[r][c];
                if (p == null || p.getColor() != attackerColor) continue;
                // King uses special check to avoid infinite recursion — check raw moves
                if (p instanceof King) {
                    int dr = Math.abs(pos.getRow() - r);
                    int dc = Math.abs(pos.getCol() - c);
                    if (dr <= 1 && dc <= 1 && (dr + dc > 0)) return true;
                } else {
                    if (p.getPossibleMoves(this).contains(pos)) return true;
                }
            }
        }
        return false;
    }

    private Position findKing(Color color) {
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++) {
                Piece p = grid[r][c];
                if (p instanceof King && p.getColor() == color)
                    return new Position(r, c);
            }
        return null;
    }
}
