package exceptions;

/**
 * Thrown when there is an error while loading or saving high scores.
 */

public class HighScoreException extends Exception
{
    public HighScoreException(String message) {
        super(message);
    }
    public HighScoreException(String message, Throwable cause) {
        super(message, cause);
    }
}
