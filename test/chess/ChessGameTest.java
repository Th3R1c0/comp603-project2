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
 * JUnit 4 test suite for the Chess application.
 *
 * Coverage:
 *  - Database connectivity and schema (testDatabaseConnectionAndTables)
 *  - PlayerDAO CRUD and statistics (testPlayerDAOOperations)
 *  - SavedGameDAO save / load / delete (testSavedGameDAOOperations)
 *  - Board initial setup (testBoardInitialPosition)
 *  - MoveValidator legal / illegal moves (testMoveValidatorLegalMove)
 *  - Checkmate detection via Fool's Mate (testCheckmateDetection)
 *  - Business rule: resign deletes associated saved game (testResignDeletesSave)
 */
public class ChessGameTest {

    private static final String TEST_PREFIX = "TestGame_";
    private static final String TEST_USER   = "TestUser_";

    private PlayerDAO    playerDAO;
    private SavedGameDAO savedGameDAO;

    @Before
    public void setUp() {
        // DAOFactory (Factory pattern) creates concrete Derby implementations
        playerDAO    = DAOFactory.createPlayerDAO();
        savedGameDAO = DAOFactory.createSavedGameDAO();
    }

    @After
    public void tearDown() {
        // Remove any saved games created by these tests
        for (SavedGameRecord r : savedGameDAO.getAllSavedGames()) {
            if (r.getGameName().startsWith(TEST_PREFIX)) {
                savedGameDAO.deleteGame(r.getGameName());
            }
        }
    }

    // ============================================================ DB / DAO ==

    /**
     * Verify the DatabaseManager singleton connects successfully and
     * that the required tables (PLAYERS, SAVED_GAMES) exist.
     */
    @Test
    public void testDatabaseConnectionAndTables() {
        DatabaseManager dbm = DatabaseManager.getInstance();
        assertNotNull("DatabaseManager instance must not be null", dbm);

        try (Connection conn = dbm.getConnection()) {
            assertNotNull("Should obtain a JDBC connection", conn);
            DatabaseMetaData meta = conn.getMetaData();

            try (ResultSet rs = meta.getTables(null, null, "PLAYERS", null)) {
                assertTrue("PLAYERS table must exist", rs.next());
            }
            try (ResultSet rs = meta.getTables(null, null, "SAVED_GAMES", null)) {
                assertTrue("SAVED_GAMES table must exist", rs.next());
            }
        } catch (Exception e) {
            fail("Database validation threw: " + e.getMessage());
        }
    }

    /**
     * Verify PlayerDAO: register, prevent duplicates, retrieve, update stats.
     */
    @Test
    public void testPlayerDAOOperations() {
        String user = TEST_USER + System.currentTimeMillis();

        assertTrue("First registration must succeed",    playerDAO.registerPlayer(user));
        assertFalse("Duplicate registration must fail",  playerDAO.registerPlayer(user));

        PlayerProfile profile = playerDAO.getPlayer(user);
        assertNotNull("Profile must be retrievable",         profile);
        assertEquals("Username must match",           user,  profile.getUsername());
        assertEquals("Wins default to 0",                0,  profile.getWins());
        assertEquals("Losses default to 0",              0,  profile.getLosses());
        assertEquals("Draws default to 0",               0,  profile.getDraws());

        playerDAO.updateStats(user, "win");
        playerDAO.updateStats(user, "win");
        playerDAO.updateStats(user, "loss");
        playerDAO.updateStats(user, "draw");

        PlayerProfile updated = playerDAO.getPlayer(user);
        assertEquals("Wins should be 2",    2, updated.getWins());
        assertEquals("Losses should be 1",  1, updated.getLosses());
        assertEquals("Draws should be 1",   1, updated.getDraws());
    }

    /**
     * Verify SavedGameDAO: save a game state, retrieve it, and delete it.
     */
    @Test
    public void testSavedGameDAOOperations() {
        String name = TEST_PREFIX + System.currentTimeMillis();

        Board board = new Board();
        GameState state = new GameState(board, Color.WHITE, 0);

        assertTrue("Save must succeed", savedGameDAO.saveGame(name, "Alice", "Bob", state));

        SavedGameRecord rec = savedGameDAO.getSavedGame(name);
        assertNotNull("Record must be retrievable",        rec);
        assertEquals("White player must match", "Alice",   rec.getWhitePlayer());
        assertEquals("Black player must match", "Bob",     rec.getBlackPlayer());

        GameState loaded = rec.getGameState();
        assertNotNull("GameState must be present",              loaded);
        assertEquals("Turn must be WHITE", Color.WHITE,         loaded.getCurrentTurn());
        assertEquals("Move count must be 0", 0,                 loaded.getMoveCount());

        assertTrue("Delete must succeed",                       savedGameDAO.deleteGame(name));
        assertNull("Record must be gone after delete",          savedGameDAO.getSavedGame(name));
    }

    // ======================================================== Board / Rules ==

    /**
     * Verify the standard starting position: piece types and colours on key squares.
     */
    @Test
    public void testBoardInitialPosition() {
        Board board = new Board();

        Piece wRook = board.getPiece(new Position(0, 0));
        assertNotNull("a1 must have a piece",                           wRook);
        assertEquals("a1 must be White",   Color.WHITE,                 wRook.getColor());
        assertEquals("a1 must be a Rook",  "Rook",                      wRook.getType());

        Piece wKing = board.getPiece(new Position(0, 4));
        assertNotNull("e1 must have a piece",                           wKing);
        assertEquals("e1 must be the King", "King",                     wKing.getType());

        Piece bKing = board.getPiece(new Position(7, 4));
        assertNotNull("e8 must have a piece",                           bKing);
        assertEquals("e8 must be Black",   Color.BLACK,                 bKing.getColor());

        assertNull("e5 must be empty at start", board.getPiece(new Position(4, 4)));
    }

    /**
     * Verify MoveValidator accepts a legal pawn double-push and rejects
     * an illegal diagonal move onto an empty square.
     */
    @Test
    public void testMoveValidatorLegalAndIllegalMove() {
        Board board = new Board();
        MoveValidator validator = new MoveValidator();

        Position e2 = new Position(1, 4);
        Position e4 = new Position(3, 4);
        Position d3 = new Position(2, 3);
        Piece pawn  = board.getPiece(e2);

        assertTrue("e2-e4 double push must be legal",
                   validator.isLegalMove(new Move(e2, e4, pawn), board));
        assertFalse("e2-d3 diagonal onto empty square must be illegal",
                   validator.isLegalMove(new Move(e2, d3, pawn), board));
    }

    /**
     * Verify checkmate detection using Fool's Mate (fastest possible checkmate).
     * Sequence: 1.f3 e6  2.g4 Qh4#
     */
    @Test
    public void testCheckmateDetectionFoolsMate() {
        Board board = new Board();

        // 1. f3
        board.applyMove(new Move(new Position(1,5), new Position(2,5), board.getPiece(new Position(1,5))));
        // 1... e6
        board.applyMove(new Move(new Position(6,4), new Position(5,4), board.getPiece(new Position(6,4))));
        // 2. g4
        board.applyMove(new Move(new Position(1,6), new Position(3,6), board.getPiece(new Position(1,6))));
        // 2... Qh4#
        board.applyMove(new Move(new Position(7,3), new Position(3,7), board.getPiece(new Position(7,3))));

        assertTrue("White must be in check after Fool's Mate",      board.isInCheck(Color.WHITE));
        assertTrue("White must be checkmated after Fool's Mate",    board.isCheckmate(Color.WHITE));
    }

    /**
     * Business-rule test: saving a game and then deleting it (simulating resign)
     * must leave no record in the database — the save must not be retrievable.
     */
    @Test
    public void testResignDeletesAssociatedSave() {
        String name = TEST_PREFIX + "resign_" + System.currentTimeMillis();

        Board board = new Board();
        GameState state = new GameState(board, Color.WHITE, 4);
        assertTrue("Game must save before resign", savedGameDAO.saveGame(name, "Rico", "Kasumi", state));
        assertNotNull("Save must exist before resign", savedGameDAO.getSavedGame(name));

        // Simulate resign: delete the save (mirrors deleteCurrentSaveIfExists in GUIController)
        boolean deleted = savedGameDAO.deleteGame(name);
        assertTrue("Resign must successfully delete the save", deleted);
        assertNull("Save must not exist after resign", savedGameDAO.getSavedGame(name));
    }
}
