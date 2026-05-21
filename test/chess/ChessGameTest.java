package chess;

import chess.database.*;
import chess.model.*;
import chess.pieces.*;
import chess.persistence.BoardSerializer;
import chess.rules.MoveValidator;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.List;

/**
 * JUnit 4 Test Suite for the Chess application.
 * Covers database operations, serialization, board state,
 * and move/game rule validation.
 */
public class ChessGameTest {

    private PlayerDAO playerDAO;
    private SavedGameDAO savedGameDAO;

    @Before
    public void setUp() {
        // Initialize DAOs - this also initializes DatabaseManager
        playerDAO = new DerbyPlayerDAO();
        savedGameDAO = new DerbySavedGameDAO();
    }

    @After
    public void tearDown() {
        // Clean up any test records we might have created
        List<SavedGameRecord> allGames = savedGameDAO.getAllSavedGames();
        for (SavedGameRecord r : allGames) {
            if (r.getGameName().startsWith("TestGame_")) {
                savedGameDAO.deleteGame(r.getGameName());
            }
        }
    }

    // --- Database & DAO Tests ---

    @Test
    public void testDatabaseConnectionAndTables() {
        DatabaseManager dbm = DatabaseManager.getInstance();
        assertNotNull("DatabaseManager instance should not be null", dbm);
        
        try (Connection conn = dbm.getConnection()) {
            assertNotNull("Should successfully get a SQL connection", conn);
            DatabaseMetaData dbmd = conn.getMetaData();
            
            // Check PLAYERS table exists
            try (ResultSet rs = dbmd.getTables(null, null, "PLAYERS", null)) {
                assertTrue("PLAYERS table must exist in database", rs.next());
            }
            
            // Check SAVED_GAMES table exists
            try (ResultSet rs = dbmd.getTables(null, null, "SAVED_GAMES", null)) {
                assertTrue("SAVED_GAMES table must exist in database", rs.next());
            }
        } catch (Exception e) {
            fail("Database table validation failed with exception: " + e.getMessage());
        }
    }

    @Test
    public void testPlayerDAOOperations() {
        String testUser = "TestUser_" + System.currentTimeMillis();
        
        // Register player
        boolean registered = playerDAO.registerPlayer(testUser);
        assertTrue("Should successfully register a new player profile", registered);
        
        // Duplicate registration should fail
        boolean duplicate = playerDAO.registerPlayer(testUser);
        assertFalse("Registering a duplicate player profile should return false", duplicate);
        
        // Fetch player and check default stats
        PlayerProfile profile = playerDAO.getPlayer(testUser);
        assertNotNull("Player profile should be retrievable", profile);
        assertEquals("Username matches", testUser, profile.getUsername());
        assertEquals("Wins start at 0", 0, profile.getWins());
        assertEquals("Losses start at 0", 0, profile.getLosses());
        assertEquals("Draws start at 0", 0, profile.getDraws());
        
        // Increment statistics
        playerDAO.updateStats(testUser, "win");
        playerDAO.updateStats(testUser, "win");
        playerDAO.updateStats(testUser, "loss");
        playerDAO.updateStats(testUser, "draw");
        
        // Re-fetch and check updated stats
        PlayerProfile updated = playerDAO.getPlayer(testUser);
        assertNotNull(updated);
        assertEquals("Wins should increment to 2", 2, updated.getWins());
        assertEquals("Losses should increment to 1", 1, updated.getLosses());
        assertEquals("Draws should increment to 1", 1, updated.getDraws());
    }

    @Test
    public void testSavedGameDAOOperations() {
        String gameName = "TestGame_" + System.currentTimeMillis();
        String p1 = "PlayerOne";
        String p2 = "PlayerTwo";
        
        // Setup initial board state
        Board board = new Board();
        GameState state = new GameState(board, Color.WHITE, 0);
        
        // Save game session
        boolean saved = savedGameDAO.saveGame(gameName, p1, p2, state);
        assertTrue("Game session should save successfully", saved);
        
        // Load game session
        SavedGameRecord loadedRecord = savedGameDAO.getSavedGame(gameName);
        assertNotNull("Saved game should be retrievable", loadedRecord);
        assertEquals("White player matches", p1, loadedRecord.getWhitePlayer());
        assertEquals("Black player matches", p2, loadedRecord.getBlackPlayer());
        
        GameState loadedState = loadedRecord.getGameState();
        assertNotNull("Game state should be loaded", loadedState);
        assertEquals("Turn matches", Color.WHITE, loadedState.getCurrentTurn());
        assertEquals("Move count matches", 0, loadedState.getMoveCount());
        
        // Delete game session
        boolean deleted = savedGameDAO.deleteGame(gameName);
        assertTrue("Game session should be deleted successfully", deleted);
        
        // Verify it no longer exists
        assertNull("Deleted session should return null", savedGameDAO.getSavedGame(gameName));
    }

    // --- Chess Rules & Board Business Logic Tests ---

    @Test
    public void testBoardInitialPosition() {
        Board board = new Board();
        
        // Check White back-rank pieces
        Piece wRook = board.getPiece(new Position(0, 0));
        assertNotNull("Piece at a1 must not be null", wRook);
        assertEquals("Piece at a1 should be White", Color.WHITE, wRook.getColor());
        assertEquals("Piece at a1 should be a Rook", "Rook", wRook.getType());

        Piece wKing = board.getPiece(new Position(0, 4));
        assertNotNull("Piece at e1 must not be null", wKing);
        assertEquals("Piece at e1 should be a King", "King", wKing.getType());
        
        // Check Black back-rank pieces
        Piece bKing = board.getPiece(new Position(7, 4));
        assertNotNull("Piece at e8 must not be null", bKing);
        assertEquals("Piece at e8 should be Black", Color.BLACK, bKing.getColor());
        
        // Check empty squares
        Piece emptySquare = board.getPiece(new Position(4, 4));
        assertNull("Square e5 should be empty initially", emptySquare);
    }

    @Test
    public void testMoveValidatorLegalMove() {
        Board board = new Board();
        MoveValidator validator = new MoveValidator();
        
        // White pawn double-push (e2 -> e4)
        Position from = new Position(1, 4); // e2
        Position to = new Position(3, 4);   // e4
        Piece pawn = board.getPiece(from);
        
        Move pawnMove = new Move(from, to, pawn);
        assertTrue("Pawn e2-e4 double push should be valid for White", validator.isLegalMove(pawnMove, board));
        
        // Illegal pawn diagonal move into empty space (e2 -> d3)
        Position illegalTo = new Position(2, 3); // d3
        Move illegalMove = new Move(from, illegalTo, pawn);
        assertFalse("Pawn e2-d3 diagonal move into empty square should be invalid", validator.isLegalMove(illegalMove, board));
    }

    @Test
    public void testCheckmateDetection() {
        Board board = new Board();
        
        // Set up standard "Fool's Mate" where Black checkmates White in 2 moves
        // 1. f3 e6
        // 2. g4 Qh4#
        
        // Move White f-pawn: f2 -> f3
        board.applyMove(new Move(new Position(1, 5), new Position(2, 5), board.getPiece(new Position(1, 5))));
        // Move Black e-pawn: e7 -> e6
        board.applyMove(new Move(new Position(6, 4), new Position(5, 4), board.getPiece(new Position(6, 4))));
        // Move White g-pawn: g2 -> g4
        board.applyMove(new Move(new Position(1, 6), new Position(3, 6), board.getPiece(new Position(1, 6))));
        // Move Black Queen: d8 -> h4
        board.applyMove(new Move(new Position(7, 3), new Position(3, 7), board.getPiece(new Position(7, 3))));

        // White King is now on e1 (0,4)
        assertTrue("White should be in check", board.isInCheck(Color.WHITE));
        assertTrue("White should be checkmated (Fool's Mate)", board.isCheckmate(Color.WHITE));
    }
}
