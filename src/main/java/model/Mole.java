package model;

import javax.swing.*;
import java.awt.Image;

/**
 * Mole is the standard target occupant that appears in a hole.
 * When whacked it awards a fixed positive score.
 * Images are loaded from resources and cached in a static field.
 */

public class Mole extends HoleOccupant
{
    /**
     * Cached Image for the Mole graphic loaded from /assets/mole.png.
     * May be null if the resource cannot be found.
     */

    private static final Image IMAGE;

    static
    {
        Image img = null;

        try
        {
            img = new ImageIcon(Mole.class.getResource("/assets/mole.png")).getImage();
        }

        catch (Exception e)
        {
            // Resource missing or unreadable; IMAGE remains null.
        }

        IMAGE = img;
    }

    /**
     * Construct a Mole with the specified lifespan (in ticks).
     * The Mole starts hidden; call show() when spawning.
     *
     * @param lifeSpan number of engine ticks the Mole remains visible when shown; minimum 1
     */

    public Mole(int lifeSpan) { super(lifeSpan); }

    /**
     * Called when the player whacks this Mole.
     *
     * @return the score delta produced by whacking this Mole (positive value)
     */

    @Override
    public int whack() { return 100; }

    /**
     * Return the Image used to render this Mole.
     *
     * @return the cached Image, or null if the resource could not be loaded
     */

    @Override
    public Image getImage() { return IMAGE; }
}