package chess.database;

/**
 * Factory pattern implementation for creating DAO instances.
 * Centralises DAO creation and decouples the controller from
 * concrete Derby implementations.
 *
 * Design pattern: Factory (Creational)
 */
public class DAOFactory {

    /** Returns the concrete PlayerDAO backed by Apache Derby. */
    public static PlayerDAO createPlayerDAO() {
        return new DerbyPlayerDAO();
    }

    /** Returns the concrete SavedGameDAO backed by Apache Derby. */
    public static SavedGameDAO createSavedGameDAO() {
        return new DerbySavedGameDAO();
    }

    // Prevent instantiation — this is a utility factory class
    private DAOFactory() {}
}
