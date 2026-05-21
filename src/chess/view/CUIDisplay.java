package chess.view;

import chess.model.Board;
import chess.model.Color;
import chess.model.Move;
import chess.model.Position;
import chess.pieces.Piece;
import java.util.List;

/**
 * Handles all console output for the game.
 * Single Responsibility: display only — no game logic.
 */
public class CUIDisplay {

    private static final String SEPARATOR =
        "  +----+----+----+----+----+----+----+----+";

    /** Prints the board from White's perspective (rank 8 at top). */
    public void printBoard(Board board) {
        System.out.println();
        System.out.println(SEPARATOR);
        for (int row = 7; row >= 0; row--) {
            System.out.print((row + 1) + " |");
            for (int col = 0; col < 8; col++) {
                Piece p = board.getPiece(new Position(row, col));
                String cell = (p == null) ? " .  " : " " + p.getSymbol() + "  ";
                System.out.print(cell + "|");
            }
            System.out.println();
            System.out.println(SEPARATOR);
        }
        System.out.println("     a    b    c    d    e    f    g    h");
        System.out.println();
    }

    public void printMessage(String msg) {
        System.out.println("  >> " + msg);
    }

    public void printTurn(String playerName, Color color) {
        System.out.println("========================================");
        System.out.println("  " + playerName + "'s turn (" + color + ")");
        System.out.println("========================================");
    }

    public void printCheck(Color color) {
        System.out.println("  *** " + color + " is in CHECK! ***");
    }

    public void printCheckmate(Color loser) {
        System.out.println();
        System.out.println("  *** CHECKMATE! " + loser + " loses. " + loser.opposite() + " wins! ***");
    }

    public void printStalemate() {
        System.out.println();
        System.out.println("  *** STALEMATE! The game is a draw. ***");
    }

    public void printResign(String playerName) {
        System.out.println();
        System.out.println("  " + playerName + " resigned. Game over.");
    }

    public void printMoveHistory(List<Move> history) {
        System.out.println("--- Move History ---");
        if (history.isEmpty()) {
            System.out.println("  (no moves yet)");
            return;
        }
        for (int i = 0; i < history.size(); i++) {
            if (i % 2 == 0) System.out.print("  " + ((i / 2) + 1) + ". ");
            System.out.print(history.get(i) + "  ");
            if (i % 2 == 1) System.out.println();
        }
        System.out.println();
        System.out.println("--------------------");
    }

    public void printWelcome() {
        System.out.println("============================================");
        System.out.println("         JAVA CHESS — COMP603/ENSE600       ");
        System.out.println("============================================");
        System.out.println("  Uppercase = White, Lowercase = Black");
        System.out.println("  K=King  Q=Queen  R=Rook  B=Bishop  N=Knight  P=Pawn");
        System.out.println("  Commands: 'save', 'load', 'resign'");
        System.out.println("============================================");
        System.out.println();
    }
}
