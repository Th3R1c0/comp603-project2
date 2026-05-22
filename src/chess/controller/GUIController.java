package chess.controller;

import chess.database.*;
import chess.model.*;
import chess.pieces.*;
import chess.rules.MoveValidator;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

/**
 * Controller for the GUI Chess application.
 * Manages game state, user clicks, and database records.
 */
public class GUIController {

    private final chess.view.GUIDisplay view;
    private final PlayerDAO playerDAO;
    private final SavedGameDAO savedGameDAO;

    // --- Active Match State ---
    private Board board;
    private Color currentTurn;
    private int moveCount;
    private String whitePlayer;
    private String blackPlayer;
    private boolean gameActive;

    private Position selectedPos;
    private final List<Position> highlightedDestinations = new ArrayList<>();

    public GUIController(chess.view.GUIDisplay view) {
        this.view = view;
        this.playerDAO = new DerbyPlayerDAO();
        this.savedGameDAO = new DerbySavedGameDAO();

        initController();
        refreshDashboardData();
    }

    private void initController() {
        // Wire Dashboard Listeners
        view.addRegisterBtnListener(e -> handleRegisterPlayer());
        view.addStartMatchListener(e -> handleStartMatch());
        view.addLoadGameListener(e -> handleLoadGame());
        view.addDeleteGameListener(e -> handleDeleteGame());

        // Wire Game Panel Listeners
        view.addSaveGameListener(e -> handleSaveGame());
        view.addResignListener(e -> handleResign());
        view.addExitListener(e -> handleExitToMenu());

        // Wire 64 Chessboard button clicks
        for (int r = 0; r < 8; r++) {
            final int row = r;
            for (int c = 0; c < 8; c++) {
                final int col = c;
                view.addBoardButtonListener(row, col, e -> handleSquareClick(row, col));
            }
        }
    }

    // ------------------------------------------------------------- Dashboard Ops

    private void refreshDashboardData() {
        List<PlayerProfile> players = playerDAO.getAllPlayers();
        view.populatePlayerCombos(players);
        view.updateLeaderboard(players);

        List<SavedGameRecord> saved = savedGameDAO.getAllSavedGames();
        List<String> savedNames = new ArrayList<>();
        for (SavedGameRecord rec : saved) {
            savedNames.add(rec.getGameName() + " (" + rec.getWhitePlayer() + " vs " + rec.getBlackPlayer() + ")");
        }
        view.updateSavedGames(savedNames);
    }

    private void handleRegisterPlayer() {
        String username = view.getNewPlayerName();
        if (username.isEmpty()) {
            view.showMessage("Registration Warning", "Please enter a valid player name.");
            return;
        }
        boolean success = playerDAO.registerPlayer(username);
        if (success) {
            view.showMessage("Registration Success", "Player '" + username + "' registered successfully!");
            view.clearNewPlayerField();
            refreshDashboardData();
        } else {
            view.showMessage("Registration Error", "Registration failed. Player name might already exist.");
        }
    }

    private void handleStartMatch() {
        String white = view.getWhitePlayerSelection();
        String black = view.getBlackPlayerSelection();

        if (white == null || black == null) {
            view.showMessage("Match Warning", "Please register/select two players first.");
            return;
        }
        if (white.equals(black)) {
            view.showMessage("Match Warning", "White and Black players must be different.");
            return;
        }

        // Initialize fresh game state
        this.board = new Board();
        this.currentTurn = Color.WHITE;
        this.moveCount = 0;
        this.whitePlayer = white;
        this.blackPlayer = black;
        this.selectedPos = null;
        this.highlightedDestinations.clear();
        this.gameActive = true;

        setupGameView();
    }

    private void setupGameView() {
        view.setMatchDetails(whitePlayer, blackPlayer);
        view.setTurnIndicator(currentTurn);
        view.setCheckStatus("");
        view.updateBoard(board);
        view.updateMoveHistory(new ArrayList<>());
        view.showGameScreen();
    }

    private void handleLoadGame() {
        String selection = view.getSelectedSavedGame();
        if (selection == null) {
            view.showMessage("Load Game Warning", "Please select a saved session to load.");
            return;
        }
        // Extract raw game name from the combined JList text "name (white vs black)"
        int index = selection.indexOf(" (");
        String gameName = (index != -1) ? selection.substring(0, index) : selection;

        SavedGameRecord record = savedGameDAO.getSavedGame(gameName);
        if (record != null) {
            this.board = record.getGameState().getBoard();
            this.currentTurn = record.getGameState().getCurrentTurn();
            this.moveCount = record.getGameState().getMoveCount();
            this.whitePlayer = record.getWhitePlayer();
            this.blackPlayer = record.getBlackPlayer();
            this.selectedPos = null;
            this.highlightedDestinations.clear();
            this.gameActive = true;

            view.setMatchDetails(whitePlayer, blackPlayer);
            view.setTurnIndicator(currentTurn);
            view.setCheckStatus(board.isInCheck(currentTurn) ? "CHECK!" : "");
            view.updateBoard(board);
            view.updateMoveHistory(board.getMoveHistory());
            view.showGameScreen();
            view.showMessage("Load Success", "Successfully loaded game session '" + gameName + "'.");
        } else {
            view.showMessage("Load Error", "Could not locate saved game details.");
        }
    }

    private void handleDeleteGame() {
        String selection = view.getSelectedSavedGame();
        if (selection == null) {
            view.showMessage("Delete Warning", "Please select a saved session to delete.");
            return;
        }
        int index = selection.indexOf(" (");
        String gameName = (index != -1) ? selection.substring(0, index) : selection;

        if (view.showConfirm("Confirm Delete", "Are you sure you want to delete session '" + gameName + "'?") == JOptionPane.YES_OPTION) {
            boolean success = savedGameDAO.deleteGame(gameName);
            if (success) {
                view.showMessage("Delete Success", "Deleted session successfully.");
                refreshDashboardData();
            } else {
                view.showMessage("Delete Error", "Could not delete session.");
            }
        }
    }

    // ---------------------------------------------------------------- Match Ops

    private void handleSquareClick(int row, int col) {
        if (!gameActive) return;

        Position clickedPos = new Position(row, col);

        // Scenario 1: Select Piece of current color
        Piece p = board.getPiece(clickedPos);
        if (p != null && p.getColor() == currentTurn) {
            // Select piece
            selectedPos = clickedPos;
            highlightedDestinations.clear();
            
            // Find valid move destinations
            List<Move> legalMoves = board.getLegalMoves(currentTurn);
            for (Move m : legalMoves) {
                if (m.getFrom().equals(selectedPos)) {
                    highlightedDestinations.add(m.getTo());
                }
            }

            // Redraw and Highlight
            view.updateBoard(board);
            view.highlightSquare(selectedPos, true);
            for (Position dest : highlightedDestinations) {
                view.highlightSquare(dest, false);
            }
            return;
        }

        // Scenario 2: Make Move with selected piece
        if (selectedPos != null) {
            if (highlightedDestinations.contains(clickedPos)) {
                // Find matched move from legal list
                Move chosenMove = null;
                for (Move m : board.getLegalMoves(currentTurn)) {
                    if (m.getFrom().equals(selectedPos) && m.getTo().equals(clickedPos)) {
                        chosenMove = m;
                        break;
                    }
                }

                if (chosenMove != null) {
                    executeMove(chosenMove);
                }
            } else {
                // Clicked an invalid square - cancel selection
                selectedPos = null;
                highlightedDestinations.clear();
                view.updateBoard(board);
            }
        }
    }

    private void executeMove(Move move) {
        // Apply move
        board.applyMove(move);

        // Check for promotion swap
        if (move.getType() == MoveType.PROMOTION) {
            String choice = view.showPromotionDialog();
            Piece promoted;
            Position to = move.getTo();
            switch (choice) {
                case "R": promoted = new Rook(currentTurn, to); break;
                case "B": promoted = new Bishop(currentTurn, to); break;
                case "N": promoted = new Knight(currentTurn, to); break;
                default:  promoted = new Queen(currentTurn, to); break;
            }
            promoted.setHasMoved(true);
            board.setPiece(to, promoted);
        }

        // Reset Selection
        selectedPos = null;
        highlightedDestinations.clear();
        moveCount++;

        // Switch color
        currentTurn = currentTurn.opposite();

        // Refresh board
        view.updateBoard(board);
        view.updateMoveHistory(board.getMoveHistory());
        view.setTurnIndicator(currentTurn);

        // Check Game Ending States
        if (board.isCheckmate(currentTurn)) {
            view.setCheckStatus("CHECKMATE!");
            gameActive = false;
            
            // White has opposite turn now, so white won if turn is BLACK, black won if turn is WHITE
            String winner = (currentTurn == Color.BLACK) ? whitePlayer : blackPlayer;
            String loser = (currentTurn == Color.BLACK) ? blackPlayer : whitePlayer;
            
            playerDAO.updateStats(winner, "win");
            playerDAO.updateStats(loser, "loss");

            view.showMessage("Checkmate", "Checkmate! " + winner + " wins!");
        } else if (board.isStalemate(currentTurn)) {
            view.setCheckStatus("STALEMATE!");
            gameActive = false;

            playerDAO.updateStats(whitePlayer, "draw");
            playerDAO.updateStats(blackPlayer, "draw");

            view.showMessage("Stalemate", "Stalemate! The match ends in a draw.");
        } else if (board.isInCheck(currentTurn)) {
            view.setCheckStatus("CHECK!");
        } else {
            view.setCheckStatus("");
        }
    }

    private void handleSaveGame() {
        if (!gameActive) {
            view.showMessage("Save Warning", "No active game session to save.");
            return;
        }
        String saveName = view.showSaveGameDialog();
        if (saveName == null || saveName.trim().isEmpty()) {
            return; // Canceled
        }
        saveName = saveName.trim();
        GameState state = new GameState(board, currentTurn, moveCount);
        boolean success = savedGameDAO.saveGame(saveName, whitePlayer, blackPlayer, state);
        if (success) {
            view.showMessage("Save Success", "Successfully saved match as '" + saveName + "'!");
            refreshDashboardData();
        } else {
            view.showMessage("Save Error", "Could not save match. Check if name already exists.");
        }
    }

    private void handleResign() {
        if (!gameActive) return;
        if (view.showConfirm("Resign Confirmation", "Are you sure you want to resign the match?") == JOptionPane.YES_OPTION) {
            gameActive = false;
            // The active player resigned, so opposite player wins
            String winner = (currentTurn == Color.WHITE) ? blackPlayer : whitePlayer;
            String loser = (currentTurn == Color.WHITE) ? whitePlayer : blackPlayer;

            playerDAO.updateStats(winner, "win");
            playerDAO.updateStats(loser, "loss");

            view.showMessage("Resignation", loser + " resigned. " + winner + " wins!");
            handleExitToMenu();
        }
    }

    private void handleExitToMenu() {
        if (gameActive) {
            if (view.showConfirm("Exit Confirmation", "Are you sure you want to exit? Unsaved progress will be lost.") != JOptionPane.YES_OPTION) {
                return;
            }
        }
        gameActive = false;
        refreshDashboardData();
        view.showDashboard();
    }
}
