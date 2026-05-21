package chess.player;

import chess.model.Board;
import chess.model.Color;
import chess.model.Move;
import chess.model.Position;
import chess.pieces.Piece;
import chess.rules.MoveValidator;
import java.util.List;
import java.util.Scanner;

/**
 * Human player — reads algebraic notation input from the console.
 * Format: "e2 e4" (from-square space to-square).
 */
public class HumanPlayer implements IPlayer {

    private final String  name;
    private final Color   color;
    private final Scanner scanner;
    private final MoveValidator validator = new MoveValidator();

    public HumanPlayer(String name, Color color, Scanner scanner) {
        this.name    = name;
        this.color   = color;
        this.scanner = scanner;
    }

    @Override public Color  getColor() { return color; }
    @Override public String getName()  { return name; }

    @Override
    public Move makeMove(Board board) {
        while (true) {
            System.out.print(name + " (" + color + ") > Enter move (e.g. e2 e4) or 'save'/'load'/'resign': ");
            String input = scanner.nextLine().trim().toLowerCase();

            // Commands handled by returning a sentinel null with a marker —
            // GameController reads the last raw input itself, so we embed it.
            if (input.equals("resign") || input.equals("save") || input.equals("load")) {
                // Return a special move carrying the command in the piece field trick:
                // we use null move with a flag — easier: throw a checked signal.
                // For simplicity store command in a thread-local via a static field.
                HumanPlayer.lastCommand = input;
                return null;
            }

            String[] parts = input.split("\\s+");
            if (parts.length != 2) {
                System.out.println("  Invalid format. Use: e2 e4");
                continue;
            }

            Position from = Position.fromAlgebraic(parts[0]);
            Position to   = Position.fromAlgebraic(parts[1]);
            if (from == null || to == null) {
                System.out.println("  Invalid square. Columns a-h, rows 1-8.");
                continue;
            }

            Piece piece = board.getPiece(from);
            if (piece == null) {
                System.out.println("  No piece on " + parts[0]);
                continue;
            }
            if (piece.getColor() != color) {
                System.out.println("  That is not your piece.");
                continue;
            }

            Move move = new Move(from, to, piece);
            if (!validator.isLegalMove(move, board)) {
                System.out.println("  Illegal move. Try again.");
                continue;
            }
            return move;
        }
    }

    // Simple static field to pass commands back to GameController
    public static String lastCommand = "";
}
