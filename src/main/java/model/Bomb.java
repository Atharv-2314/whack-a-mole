package model;

import javax.swing.*;
import java.awt.Image;

/**
 * Bomb is the negative occupant that appears in a hole.
 * When whacked it awards a fixed negative score.
 * Images are loaded from resources and cached in a static field.
 */

public class Bomb extends HoleOccupant
{
    /**
     * Cached Image for the Bomb graphic loaded from /assets/bomb.png.
     * May be null if the resource cannot be found.
     */

    private static final Image IMAGE;

    static
    {
        Image img = null;

        try
        {
            img = new ImageIcon(Bomb.class.getResource("/assets/bomb.png")).getImage();
        }

        catch (Exception e)
        {
            // Resource missing or unreadable; IMAGE remains null.
        }

        IMAGE = img;
    }

    /**
     * Construct a bomb with the specified lifespan (in ticks).
     * The bomb starts hidden; call show() when spawning.
     *
     * @param lifeSpan number of engine ticks the bomb remains visible when shown; minimum 1
     */

    public Bomb(int lifeSpan) { super(lifeSpan); }

    /**
     * Called when the player whacks this bomb.
     *
     * @return the score delta produced by whacking this bomb (negative value)
     */

    @Override
    public int whack() { return -200; }

    /**
     * Return the Image used to render this bomb.
     *
     * @return the cached Image, or null if the resource could not be loaded
     */

    @Override
    public Image getImage() { return IMAGE; }
}
