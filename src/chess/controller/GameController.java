package chess.controller;

import chess.model.*;
import chess.persistence.IPersistence;
import chess.pieces.*;
import chess.player.*;
import chess.view.CUIDisplay;
import java.util.Scanner;

/**
 * Orchestrates the game loop: turn management, move application,
 * check/checkmate detection, save/load, and promotion handling.
 *
 * Depends on IPlayer and IPersistence abstractions, not concrete classes
 * (Dependency Inversion Principle).
 */
public class GameController {

    private Board        board;
    private IPlayer[]    players;
    private IPersistence persistence;
    private CUIDisplay   display;
    private Scanner      scanner;
    private int          moveCount;
    private boolean      gameOver;

    private static final String SAVE_FILE = "chess_save.txt";

    public GameController(IPlayer[] players, IPersistence persistence,
                          CUIDisplay display, Scanner scanner) {
        this.players     = players;
        this.persistence = persistence;
        this.display     = display;
        this.scanner     = scanner;
        this.board       = new Board();
        this.moveCount   = 0;
        this.gameOver    = false;
    }

    // ----------------------------------------------------------------- startup

    public void startGame() {
        display.printWelcome();
        display.printBoard(board);
        while (!gameOver) {
            playTurn();
        }
    }

    // ---------------------------------------------------------------- game loop

    private void playTurn() {
        IPlayer current = players[moveCount % 2];
        display.printTurn(current.getName(), current.getColor());

        if (board.isInCheck(current.getColor())) {
            display.printCheck(current.getColor());
        }

        HumanPlayer.lastCommand = "";
        Move move = current.makeMove(board);

        // Handle commands returned as null from HumanPlayer
        if (move == null) {
            handleCommand(HumanPlayer.lastCommand, current);
            return;
        }

        // Handle pawn promotion — ask human which piece to promote to
        boolean isPromotion = false;
        Piece movingPiece = board.getPiece(move.getFrom());
        if (movingPiece instanceof Pawn) {
            int promRow = (movingPiece.getColor() == chess.model.Color.WHITE) ? 7 : 0;
            if (move.getTo().getRow() == promRow) {
                isPromotion = true;
            }
        }

        board.applyMove(move);
        moveCount++;

        // Swap in promotion piece
        if (isPromotion) {
            handlePromotion(move, current);
        }

        display.printBoard(board);
        display.printMoveHistory(board.getMoveHistory());

        // Check game-ending conditions for the OTHER player
        IPlayer next = players[moveCount % 2];
        if (board.isCheckmate(next.getColor())) {
            display.printCheckmate(next.getColor());
            gameOver = true;
        } else if (board.isStalemate(next.getColor())) {
            display.printStalemate();
            gameOver = true;
        } else if (board.isInCheck(next.getColor())) {
            display.printCheck(next.getColor());
        }
    }

    // --------------------------------------------------------------- promotion

    private void handlePromotion(Move move, IPlayer player) {
        Piece promoted;
        chess.model.Color color = move.getPiece().getColor();
        Position to = move.getTo();

        if (player instanceof AIPlayer) {
            // AI always promotes to queen
            promoted = new Queen(color, to);
        } else {
            System.out.print("  Pawn promotion! Choose piece (Q/R/B/N): ");
            String choice = scanner.nextLine().trim().toUpperCase();
            switch (choice) {
                case "R": promoted = new Rook  (color, to); break;
                case "B": promoted = new Bishop(color, to); break;
                case "N": promoted = new Knight(color, to); break;
                default:  promoted = new Queen (color, to); break;
            }
        }
        promoted.setHasMoved(true);
        board.setPiece(to, promoted);
        System.out.println("  Promoted to " + promoted.getType() + "!");
    }

    // --------------------------------------------------------------- commands

    private void handleCommand(String command, IPlayer current) {
        switch (command) {
            case "save":
                persistence.save(new GameState(board, current.getColor(), moveCount), SAVE_FILE);
                break;
            case "load":
                GameState gs = persistence.load(SAVE_FILE);
                if (gs != null) {
                    board     = gs.getBoard();
                    moveCount = gs.getMoveCount();
                    display.printBoard(board);
                } else {
                    display.printMessage("No save file found.");
                }
                break;
            case "resign":
                display.printResign(current.getName());
                gameOver = true;
                break;
            default:
                display.printMessage("Unknown command.");
        }
    }
}
