package chess.model;

public class CastlingRights {

    private boolean whiteKingside;
    private boolean whiteQueenside;
    private boolean blackKingside;
    private boolean blackQueenside;

    public CastlingRights() {
        whiteKingside = true;
        whiteQueenside = true;
        blackKingside = true;
        blackQueenside = true;
    }

    public CastlingRights(boolean wk, boolean wq, boolean bk, boolean bq) {
        this.whiteKingside  = wk;
        this.whiteQueenside = wq;
        this.blackKingside  = bk;
        this.blackQueenside = bq;
    }

    public boolean canCastleKingside(Color color) {
        return color == Color.WHITE ? whiteKingside : blackKingside;
    }

    public boolean canCastleQueenside(Color color) {
        return color == Color.WHITE ? whiteQueenside : blackQueenside;
    }

    public void revokeKingside(Color color) {
        if (color == Color.WHITE) whiteKingside = false;
        else blackKingside = false;
    }

    public void revokeQueenside(Color color) {
        if (color == Color.WHITE) whiteQueenside = false;
        else blackQueenside = false;
    }

    public void revokeAll(Color color) {
        revokeKingside(color);
        revokeQueenside(color);
    }

    public CastlingRights copy() {
        return new CastlingRights(whiteKingside, whiteQueenside, blackKingside, blackQueenside);
    }

    /** Serialise to 4-char string for save/load */
    public String serialize() {
        return (whiteKingside  ? "1" : "0")
             + (whiteQueenside ? "1" : "0")
             + (blackKingside  ? "1" : "0")
             + (blackQueenside ? "1" : "0");
    }

    public static CastlingRights deserialize(String s) {
        return new CastlingRights(
            s.charAt(0) == '1', s.charAt(1) == '1',
            s.charAt(2) == '1', s.charAt(3) == '1');
    }
}
