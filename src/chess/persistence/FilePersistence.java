package chess.persistence;

import chess.model.*;
import chess.pieces.*;
import java.io.*;
import java.util.Scanner;

/**
 * Saves and loads game state to a plain-text file.
 * Format per line: COLOR TYPE ROW COL HASMOVED
 * Header lines store turn and move count.
 */
public class FilePersistence implements IPersistence {

    @Override
    public void save(GameState state, String filename) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            Board board = state.getBoard();
            pw.println("TURN=" + state.getCurrentTurn());
            pw.println("MOVECOUNT=" + state.getMoveCount());
            pw.println("CASTLING=" + board.getCastlingRights().serialize());
            Position ep = board.getEnPassantTarget();
            pw.println("EP=" + (ep != null ? ep.toAlgebraic() : "none"));

            for (int r = 0; r < 8; r++) {
                for (int c = 0; c < 8; c++) {
                    Piece p = board.getPiece(new Position(r, c));
                    if (p != null) {
                        pw.println(p.getColor() + " " + p.getType()
                                + " " + r + " " + c + " " + p.hasMoved());
                    }
                }
            }
            System.out.println("Game saved to: " + filename);
        } catch (IOException e) {
            System.out.println("ERROR: Could not save game — " + e.getMessage());
        }
    }

    @Override
    public GameState load(String filename) {
        try (Scanner sc = new Scanner(new File(filename))) {
            Color  turn      = Color.WHITE;
            int    moveCount = 0;
            CastlingRights cr = new CastlingRights();
            Position ep      = null;
            Board  board     = new Board();

            // Clear the board before loading
            for (int r = 0; r < 8; r++)
                for (int c = 0; c < 8; c++)
                    board.setPiece(new Position(r, c), null);

            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.startsWith("TURN=")) {
                    turn = Color.valueOf(line.substring(5));
                } else if (line.startsWith("MOVECOUNT=")) {
                    moveCount = Integer.parseInt(line.substring(10));
                } else if (line.startsWith("CASTLING=")) {
                    cr = CastlingRights.deserialize(line.substring(9));
                } else if (line.startsWith("EP=")) {
                    String epStr = line.substring(3);
                    ep = epStr.equals("none") ? null : Position.fromAlgebraic(epStr);
                } else {
                    // Piece line: COLOR TYPE ROW COL HASMOVED
                    String[] parts = line.split(" ");
                    if (parts.length < 5) continue;
                    Color    color   = Color.valueOf(parts[0]);
                    String   type    = parts[1];
                    int      row     = Integer.parseInt(parts[2]);
                    int      col     = Integer.parseInt(parts[3]);
                    boolean  moved   = Boolean.parseBoolean(parts[4]);
                    Position pos     = new Position(row, col);
                    Piece    piece   = createPiece(type, color, pos);
                    if (piece != null) {
                        piece.setHasMoved(moved);
                        board.setPiece(pos, piece);
                    }
                }
            }
            System.out.println("Game loaded from: " + filename);
            return new GameState(board, turn, moveCount);
        } catch (FileNotFoundException e) {
            System.out.println("ERROR: Save file not found — " + filename);
            return null;
        }
    }

    private Piece createPiece(String type, Color color, Position pos) {
        switch (type) {
            case "Pawn":   return new Pawn  (color, pos);
            case "Rook":   return new Rook  (color, pos);
            case "Knight": return new Knight(color, pos);
            case "Bishop": return new Bishop(color, pos);
            case "Queen":  return new Queen (color, pos);
            case "King":   return new King  (color, pos);
            default:       return null;
        }
    }
}
