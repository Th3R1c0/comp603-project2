package chess.controller;

import chess.database.*;
import chess.model.*;
import chess.pieces.*;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

/**
 * MVC Controller for the GUI Chess application.
 *
 * Responsibilities:
 *  - Respond to all user actions from the view (button clicks, board clicks)
 *  - Drive game state (Board, Color, move count)
 *  - Persist player stats and saved games via the DAO layer
 *  - Enforce business rules (save auto-deleted on resign/game-over)
 *
 * Design patterns used:
 *  - MVC (Controller layer)
 *  - Factory (via DAOFactory for DAO creation)
 *  - Singleton (DatabaseManager used internally by DAOs)
 */
public class GUIController {

    private final chess.view.GUIDisplay view;
    private final PlayerDAO    playerDAO;
    private final SavedGameDAO savedGameDAO;

    // --- Active match state ---
    private Board   board;
    private Color   currentTurn;
    private int     moveCount;
    private String  whitePlayer;
    private String  blackPlayer;
    private boolean gameActive;

    /**
     * Tracks the save-file name if this game was loaded from a saved game.
     * When the game ends (checkmate, stalemate, resign), the save is deleted
     * automatically so stale saves do not accumulate.
     */
    private String currentSaveName = null;

    private Position            selectedPos;
    private final List<Position> highlighted = new ArrayList<>();

    public GUIController(chess.view.GUIDisplay view) {
        this.view         = view;
        // Use DAOFactory (Factory pattern) — controller is decoupled from Derby specifics
        this.playerDAO    = DAOFactory.createPlayerDAO();
        this.savedGameDAO = DAOFactory.createSavedGameDAO();

        wireListeners();
        refreshSavedGamesList();
    }

    // ----------------------------------------------------------------- Wiring

    private void wireListeners() {
        view.addStartMatchListener(e -> handleStartMatch());
        view.addLoadGameListener(e   -> handleLoadGame());
        view.addDeleteGameListener(e -> handleDeleteGame());
        view.addSaveGameListener(e   -> handleSaveGame());
        view.addResignListener(e     -> handleResign());
        view.addBackMenuListener(e   -> handleBackToMenu());

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                final int row = r, col = c;
                view.addBoardButtonListener(row, col, e -> handleSquareClick(row, col));
            }
        }
    }

    // -------------------------------------------------------------- Menu Ops

    private void refreshSavedGamesList() {
        List<SavedGameRecord> saved = savedGameDAO.getAllSavedGames();
        List<String> names = new ArrayList<>();
        for (SavedGameRecord r : saved) {
            names.add(r.getGameName() + " (" + r.getWhitePlayer() + " vs " + r.getBlackPlayer() + ")");
        }
        view.updateSavedGames(names);
    }

    private void handleStartMatch() {
        String white = view.getWhiteNameInput();
        String black = view.getBlackNameInput();

        if (white.isEmpty()) white = "White";
        if (black.isEmpty()) black = "Black";

        if (white.equalsIgnoreCase(black)) {
            view.showMessage("Warning", "White and Black player names must be different.");
            return;
        }

        // Auto-register players — silently ignored if they already exist
        playerDAO.registerPlayer(white);
        playerDAO.registerPlayer(black);

        this.board          = new Board();
        this.currentTurn    = Color.WHITE;
        this.moveCount      = 0;
        this.whitePlayer    = white;
        this.blackPlayer    = black;
        this.currentSaveName = null;   // fresh game — no associated save file
        this.selectedPos    = null;
        this.highlighted.clear();
        this.gameActive     = true;

        openGameView();
    }

    private void handleLoadGame() {
        String sel = view.getSelectedSavedGame();
        if (sel == null) {
            view.showMessage("Load Game", "Please select a saved game first.");
            return;
        }
        String gameName = stripSuffix(sel);
        SavedGameRecord rec = savedGameDAO.getSavedGame(gameName);
        if (rec == null) {
            view.showMessage("Load Error", "Could not load the selected game.");
            return;
        }

        this.board           = rec.getGameState().getBoard();
        this.currentTurn     = rec.getGameState().getCurrentTurn();
        this.moveCount       = rec.getGameState().getMoveCount();
        this.whitePlayer     = rec.getWhitePlayer();
        this.blackPlayer     = rec.getBlackPlayer();
        this.currentSaveName = gameName;   // remember which save this came from
        this.selectedPos     = null;
        this.highlighted.clear();
        this.gameActive      = true;

        openGameView();
    }

    private void handleDeleteGame() {
        String sel = view.getSelectedSavedGame();
        if (sel == null) {
            view.showMessage("Delete Game", "Please select a saved game first.");
            return;
        }
        String gameName = stripSuffix(sel);
        if (view.showConfirm("Delete Game", "Delete \"" + gameName + "\"?")) {
            savedGameDAO.deleteGame(gameName);
            refreshSavedGamesList();
        }
    }

    // -------------------------------------------------------------- Game Ops

    private void openGameView() {
        view.setMatchTitle(whitePlayer, blackPlayer);
        view.setTurnIndicator(currentTurn, currentPlayerName());
        view.setCheckStatus("");
        view.updateBoard(board);
        view.updateMoveHistory(board.getMoveHistory());
        view.showGameScreen();
    }

    private void handleSquareClick(int row, int col) {
        if (!gameActive) return;
        Position clicked = new Position(row, col);
        Piece p = board.getPiece(clicked);

        // 1. Select own piece
        if (p != null && p.getColor() == currentTurn) {
            selectedPos = clicked;
            highlighted.clear();
            for (Move m : board.getLegalMoves(currentTurn)) {
                if (m.getFrom().equals(selectedPos)) highlighted.add(m.getTo());
            }
            view.updateBoard(board);
            view.highlightSquare(selectedPos, true);
            for (Position dest : highlighted) view.highlightSquare(dest, false);
            return;
        }

        // 2. Execute chosen move
        if (selectedPos != null && highlighted.contains(clicked)) {
            Move chosen = null;
            for (Move m : board.getLegalMoves(currentTurn)) {
                if (m.getFrom().equals(selectedPos) && m.getTo().equals(clicked)) {
                    chosen = m; break;
                }
            }
            if (chosen != null) executeMove(chosen);
            return;
        }

        // 3. Click on empty / enemy with no piece selected — cancel selection
        selectedPos = null;
        highlighted.clear();
        view.updateBoard(board);
    }

    private void executeMove(Move move) {
        board.applyMove(move);

        // Promotion
        if (move.getType() == MoveType.PROMOTION) {
            String choice = view.showPromotionDialog();
            Position to   = move.getTo();
            Piece promoted;
            switch (choice) {
                case "R": promoted = new Rook(currentTurn, to);   break;
                case "B": promoted = new Bishop(currentTurn, to); break;
                case "N": promoted = new Knight(currentTurn, to); break;
                default:  promoted = new Queen(currentTurn, to);  break;
            }
            promoted.setHasMoved(true);
            board.setPiece(to, promoted);
        }

        selectedPos = null;
        highlighted.clear();
        moveCount++;
        currentTurn = currentTurn.opposite();

        view.updateBoard(board);
        view.updateMoveHistory(board.getMoveHistory());
        view.setTurnIndicator(currentTurn, currentPlayerName());

        // Evaluate game-ending conditions
        if (board.isCheckmate(currentTurn)) {
            gameActive = false;
            view.setCheckStatus("Checkmate!");
            String winner = (currentTurn == Color.WHITE) ? blackPlayer : whitePlayer;
            String loser  = (currentTurn == Color.WHITE) ? whitePlayer : blackPlayer;
            playerDAO.updateStats(winner, "win");
            playerDAO.updateStats(loser,  "loss");
            deleteCurrentSaveIfExists();   // game is over — remove the save
            view.showMessage("Game Over", winner + " wins by checkmate!");

        } else if (board.isStalemate(currentTurn)) {
            gameActive = false;
            view.setCheckStatus("Stalemate!");
            playerDAO.updateStats(whitePlayer, "draw");
            playerDAO.updateStats(blackPlayer, "draw");
            deleteCurrentSaveIfExists();   // game is over — remove the save
            view.showMessage("Game Over", "Stalemate — it's a draw!");

        } else if (board.isInCheck(currentTurn)) {
            view.setCheckStatus("Check!");
        } else {
            view.setCheckStatus("");
        }
    }

    private void handleSaveGame() {
        if (!gameActive) {
            view.showMessage("Save Game", "No active game to save.");
            return;
        }

        // First save: ask for a name and lock it in
        if (currentSaveName == null) {
            String name = view.showSaveDialog();
            if (name == null || name.trim().isEmpty()) return;
            currentSaveName = name.trim();
        }

        // Always overwrite the same save slot from here on
        GameState state = new GameState(board, currentTurn, moveCount);
        if (savedGameDAO.saveGame(currentSaveName, whitePlayer, blackPlayer, state)) {
            view.showMessage("Saved", "Game saved as \"" + currentSaveName + "\".");
            refreshSavedGamesList();
        } else {
            view.showMessage("Save Error", "Could not save the game. Check the database connection.");
            currentSaveName = null; // reset so user can try naming it again
        }
    }

    private void handleResign() {
        if (!gameActive) return;
        String resigning = currentPlayerName();
        if (!view.showConfirm("Resign", resigning + " resigns. Are you sure?")) return;

        gameActive = false;
        String winner = (currentTurn == Color.WHITE) ? blackPlayer : whitePlayer;
        String loser  = currentPlayerName();
        playerDAO.updateStats(winner, "win");
        playerDAO.updateStats(loser,  "loss");

        // Business rule: resigning ends the game — delete the associated save if any
        deleteCurrentSaveIfExists();

        view.showMessage("Game Over", loser + " resigned. " + winner + " wins!");

        // Go straight back to menu (game is already over — no second confirm)
        refreshSavedGamesList();
        view.showMenu();
    }

    private void handleBackToMenu() {
        if (gameActive) {
            if (!view.showConfirm("Main Menu", "Return to main menu? Unsaved progress will be lost.")) return;
        }
        gameActive = false;
        refreshSavedGamesList();
        view.showMenu();
    }

    // -------------------------------------------------------------- Helpers

    /**
     * Deletes the save file associated with the current game, if one exists.
     * Called when a game ends definitively (checkmate, stalemate, resign) so
     * that completed games do not persist as resumable saves.
     */
    private void deleteCurrentSaveIfExists() {
        if (currentSaveName != null) {
            savedGameDAO.deleteGame(currentSaveName);
            currentSaveName = null;
        }
    }

    private String currentPlayerName() {
        return (currentTurn == Color.WHITE) ? whitePlayer : blackPlayer;
    }

    /** Strip the " (white vs black)" suffix from a saved-game list display string. */
    private String stripSuffix(String entry) {
        int i = entry.indexOf(" (");
        return (i != -1) ? entry.substring(0, i) : entry;
    }
}
