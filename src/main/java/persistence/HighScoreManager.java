package persistence;

import exceptions.HighScoreException;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages saving and loading of high scores using Java serialization.
 */

public class HighScoreManager
{
    private static final String FILE_NAME = "scores.dat";

    /**
     * Save the given list of PlayerScore objects to disk.
     *
     * @param scores the list of scores to save
     * @throws HighScoreException if saving fails
     */

    public void saveScores(List<PlayerScore> scores) throws HighScoreException
    {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME)))
        {
            oos.writeObject(scores);
        }

        catch (IOException e)
        {
            throw new HighScoreException("Failed to save scores", e);
        }
    }

    /**
     * Load the list of PlayerScore objects from disk.
     *
     * @return the list of scores, or an empty list if none exist
     * @throws HighScoreException if loading fails
     */

    @SuppressWarnings("unchecked")
    public List<PlayerScore> loadScores() throws HighScoreException
    {
        File file = new File(FILE_NAME);

        if (!file.exists())
        {
            return new ArrayList<>(); // no scores yet
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file)))
        {
            Object obj = ois.readObject();

            if (obj instanceof List<?>)
            {
                return (List<PlayerScore>) obj;
            }

            else
            {
                throw new HighScoreException("Invalid data format in " + FILE_NAME);
            }

        }

        catch (EOFException e)
        {
            // file is empty — treat as no scores
            return new ArrayList<>();
        }

        catch (IOException | ClassNotFoundException e)
        {
            throw new HighScoreException("Failed to load scores", e);
        }
    }

    /**
     * Convenience method: return the highest score from the file.
     *
     * @return the top score, or 0 if no scores exist
     */

    public int getHighScore()
    {
        try {
            return loadScores().stream()
                    .mapToInt(PlayerScore::getScore)
                    .max()
                    .orElse(0);
        }

        catch (HighScoreException e)
        {
            // if loading fails, treat as no scores
            return 0;
        }
    }

    /**
     * Convenience method: add a new score and persist it.
     *
     * @param playerName the player's name
     * @param score the score to add
     */

    public void addScore(String playerName, int score)
    {
        try
        {
            List<PlayerScore> scores = loadScores();
            scores.add(new PlayerScore(playerName, score));
            saveScores(scores);
        }

        catch (HighScoreException e)
        {
            e.printStackTrace(); // log and continue
        }
    }
}