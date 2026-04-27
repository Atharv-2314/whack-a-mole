package persistence;

import java.io.Serializable;

public class PlayerScore implements Serializable
{
    private static final long serialVersionUID = 1L;
    private final String playerName;
    private final int score;

    public PlayerScore(String playerName, int score)
    {
        this.playerName = playerName;
        this.score = score;
    }

    public String getPlayerName() { return playerName; }
    public int getScore() { return score; }
}