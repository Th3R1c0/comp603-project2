package chess.persistence;

import chess.model.*;
import chess.pieces.*;
import java.io.BufferedReader;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.PrintWriter;
import java.util.Scanner;

/**
 * Utility to serialize/deserialize GameState to/from a String.
 * Reuses the serialization format of FilePersistence.
 */
public class BoardSerializer {

    public static String serialize(GameState state) {
        StringWriter sw = new StringWriter();
        try (PrintWriter pw = new PrintWriter(sw)) {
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
        }
        return sw.toString();
    }

    public static GameState deserialize(String data) {
        if (data == null || data.trim().isEmpty()) {
            return null;
        }
        try (Scanner sc = new Scanner(new StringReader(data))) {
            Color turn = Color.WHITE;
            int moveCount = 0;
            CastlingRights cr = new CastlingRights();
            Position ep = null;
            Board board = new Board();

            // Clear the board before loading
            for (int r = 0; r < 8; r++) {
                for (int c = 0; c < 8; c++) {
                    board.setPiece(new Position(r, c), null);
                }
            }

            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;
                if (line.startsWith("TURN=")) {
                    turn = Color.valueOf(line.substring(5));
                } else if (line.startsWith("MOVECOUNT=")) {
                    moveCount = Integer.parseInt(line.substring(10));
                } else if (line.startsWith("CASTLING=")) {
                    // Temporarily set castling rights - we will overwrite board's castling rights
                    cr = CastlingRights.deserialize(line.substring(9));
                } else if (line.startsWith("EP=")) {
                    String epStr = line.substring(3);
                    ep = epStr.equals("none") ? null : Position.fromAlgebraic(epStr);
                } else {
                    // Piece line: COLOR TYPE ROW COL HASMOVED
                    String[] parts = line.split(" ");
                    if (parts.length < 5) continue;
                    Color color = Color.valueOf(parts[0]);
                    String type = parts[1];
                    int row = Integer.parseInt(parts[2]);
                    int col = Integer.parseInt(parts[3]);
                    boolean moved = Boolean.parseBoolean(parts[4]);
                    Position pos = new Position(row, col);
                    Piece piece = createPiece(type, color, pos);
                    if (piece != null) {
                        piece.setHasMoved(moved);
                        board.setPiece(pos, piece);
                    }
                }
            }

            // Restore castling rights and en passant target
            board.setCastlingRights(cr);
            board.setEnPassantTarget(ep);
            
            return new GameState(board, turn, moveCount);
        } catch (Exception e) {
            System.err.println("Error deserializing board: " + e.getMessage());
            return null;
        }
    }

    private static Piece createPiece(String type, Color color, Position pos) {
        switch (type) {
            case "Pawn":   return new Pawn(color, pos);
            case "Rook":   return new Rook(color, pos);
            case "Knight": return new Knight(color, pos);
            case "Bishop": return new Bishop(color, pos);
            case "Queen":  return new Queen(color, pos);
            case "King":   return new King(color, pos);
            default:       return null;
        }
    }
}
