package chess.database;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Singleton database connection manager for Embedded Apache Derby.
 * Automatically initializes tables on first load.
 */
public class DatabaseManager {

    private static DatabaseManager instance;
    private static final String DB_URL = "jdbc:derby:chessDB;create=true";
    private static final String DRIVER = "org.apache.derby.jdbc.EmbeddedDriver";

    private DatabaseManager() {
        try {
            // Load embedded Derby driver
            Class.forName(DRIVER);
            initializeDatabase();
        } catch (ClassNotFoundException e) {
            System.err.println("Derby driver not found on classpath: " + e.getMessage());
        }
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    private void initializeDatabase() {
        try (Connection conn = getConnection()) {
            if (!tableExists(conn, "PLAYERS")) {
                createPlayersTable(conn);
            }
            if (!tableExists(conn, "SAVED_GAMES")) {
                createSavedGamesTable(conn);
            }
        } catch (SQLException e) {
            System.err.println("Failed to initialize database tables: " + e.getMessage());
        }
    }

    private boolean tableExists(Connection conn, String tableName) throws SQLException {
        DatabaseMetaData meta = conn.getMetaData();
        try (ResultSet rs = meta.getTables(null, null, tableName.toUpperCase(), null)) {
            return rs.next();
        }
    }

    private void createPlayersTable(Connection conn) throws SQLException {
        String sql = "CREATE TABLE PLAYERS ("
                   + "username VARCHAR(50) PRIMARY KEY, "
                   + "wins INT DEFAULT 0, "
                   + "losses INT DEFAULT 0, "
                   + "draws INT DEFAULT 0"
                   + ")";
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
            System.out.println("Created PLAYERS table.");
            
            // Insert some default mock players for quick testing
            stmt.executeUpdate("INSERT INTO PLAYERS (username, wins, losses, draws) VALUES ('Alice', 10, 5, 2)");
            stmt.executeUpdate("INSERT INTO PLAYERS (username, wins, losses, draws) VALUES ('Bob', 5, 10, 2)");
            stmt.executeUpdate("INSERT INTO PLAYERS (username, wins, losses, draws) VALUES ('Charlie', 2, 2, 0)");
        }
    }

    private void createSavedGamesTable(Connection conn) throws SQLException {
        String sql = "CREATE TABLE SAVED_GAMES ("
                   + "game_name VARCHAR(100) PRIMARY KEY, "
                   + "white_player VARCHAR(50), "
                   + "black_player VARCHAR(50), "
                   + "board_state VARCHAR(3000), "
                   + "current_turn VARCHAR(10), "
                   + "move_count INT, "
                   + "save_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                   + ")";
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
            System.out.println("Created SAVED_GAMES table.");
        }
    }

    /**
     * Shut down the embedded Derby database engine.
     * Expected behavior: throws SQLException with SQLState "XJ015" or "08006".
     */
    public static void shutdown() {
        try {
            DriverManager.getConnection("jdbc:derby:;shutdown=true");
        } catch (SQLException se) {
            if (se.getSQLState().equals("XJ015") || se.getSQLState().equals("08006")) {
                System.out.println("Derby shut down successfully.");
            } else {
                System.err.println("Derby shut down with an error: " + se.getMessage());
            }
        }
    }
}
