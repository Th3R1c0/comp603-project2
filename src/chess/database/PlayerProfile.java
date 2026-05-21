package chess.database;

/**
 * Represents a player's stats loaded from the database.
 */
public class PlayerProfile {
    private final String username;
    private int wins;
    private int losses;
    private int draws;

    public PlayerProfile(String username, int wins, int losses, int draws) {
        this.username = username;
        this.wins = wins;
        this.losses = losses;
        this.draws = draws;
    }

    public String getUsername() { return username; }
    public int getWins() { return wins; }
    public int getLosses() { return losses; }
    public int getDraws() { return draws; }

    public void addWin() { wins++; }
    public void addLoss() { losses++; }
    public void addDraw() { draws++; }
}
