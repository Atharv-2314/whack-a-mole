package exceptions;

/**
 * Thrown when the game engine encounters an invalid or inconsistent state.
 */

public class InvalidGameStateException extends RuntimeException
{
    public InvalidGameStateException(String message) { super(message); }
    public InvalidGameStateException(String message, Throwable cause) { super(message, cause); }
}
