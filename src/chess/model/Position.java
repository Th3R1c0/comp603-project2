package chess.model;

public class Position {

    private final int row;
    private final int col;

    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }

    public boolean isValid() {
        return row >= 0 && row <= 7 && col >= 0 && col <= 7;
    }

    /** Parses algebraic notation like "e2". Returns null if invalid. */
    public static Position fromAlgebraic(String s) {
        if (s == null) return null;
        s = s.trim().toLowerCase();
        if (s.length() != 2) return null;
        int col = s.charAt(0) - 'a';
        int row = s.charAt(1) - '1';
        Position p = new Position(row, col);
        return p.isValid() ? p : null;
    }

    public String toAlgebraic() {
        return "" + (char) ('a' + col) + (char) ('1' + row);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Position)) return false;
        Position p = (Position) o;
        return row == p.row && col == p.col;
    }

    @Override
    public int hashCode() {
        return row * 8 + col;
    }

    @Override
    public String toString() {
        return toAlgebraic();
    }
}
