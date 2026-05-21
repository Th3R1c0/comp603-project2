package chess.model;

/**
 * Snapshot of the game state — used for save/load.
 */
public class GameState {

    private final Board board;
    private final Color currentTurn;
    private final int moveCount;

    public GameState(Board board, Color currentTurn, int moveCount) {
        this.board       = board;
        this.currentTurn = currentTurn;
        this.moveCount   = moveCount;
    }

    public Board  getBoard()       { return board; }
    public Color  getCurrentTurn() { return currentTurn; }
    public int    getMoveCount()   { return moveCount; }
}
