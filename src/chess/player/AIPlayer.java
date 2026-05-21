package chess.player;

import chess.model.Board;
import chess.model.Color;
import chess.model.Move;

/**
 * AI player that delegates move selection to an IMoveStrategy.
 * Swapping the strategy (Random vs Greedy) requires no changes here.
 */
public class AIPlayer implements IPlayer {

    private final Color          color;
    private final IMoveStrategy  strategy;

    public AIPlayer(Color color, IMoveStrategy strategy) {
        this.color    = color;
        this.strategy = strategy;
    }

    @Override public Color  getColor() { return color; }
    @Override public String getName()  { return "AI (" + color + ")"; }

    @Override
    public Move makeMove(Board board) {
        System.out.println("AI is thinking...");
        try { Thread.sleep(600); } catch (InterruptedException ignored) {}
        Move move = strategy.selectMove(board, color);
        if (move != null) System.out.println("AI plays: " + move);
        return move;
    }
}
