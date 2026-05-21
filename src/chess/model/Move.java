package chess.model;

import chess.pieces.Piece;

/**
 * Represents a single chess move, including metadata needed to undo it.
 */
public class Move {

    private final Position from;
    private final Position to;
    private final Piece piece;
    private Piece capturedPiece;
    private MoveType type;
    private Piece promotionPiece;
    // Saved state for undo
    private Position savedEnPassantTarget;
    private CastlingRights savedCastlingRights;

    public Move(Position from, Position to, Piece piece) {
        this.from = from;
        this.to   = to;
        this.piece = piece;
        this.type  = MoveType.NORMAL;
    }

    public Position    getFrom()            { return from; }
    public Position    getTo()              { return to; }
    public Piece       getPiece()           { return piece; }
    public Piece       getCapturedPiece()   { return capturedPiece; }
    public MoveType    getType()            { return type; }
    public Piece       getPromotionPiece()  { return promotionPiece; }
    public Position    getSavedEnPassant()  { return savedEnPassantTarget; }
    public CastlingRights getSavedCastling(){ return savedCastlingRights; }

    public void setCapturedPiece(Piece p)          { this.capturedPiece = p; }
    public void setType(MoveType t)                { this.type = t; }
    public void setPromotionPiece(Piece p)         { this.promotionPiece = p; }
    public void setSavedEnPassant(Position p)      { this.savedEnPassantTarget = p; }
    public void setSavedCastling(CastlingRights cr){ this.savedCastlingRights = cr; }

    @Override
    public String toString() {
        return piece.getSymbol() + " " + from.toAlgebraic() + "->" + to.toAlgebraic();
    }
}
