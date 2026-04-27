package model;

import javax.swing.*;
import java.awt.Image;

/**
 * BonusMole is the additional target occupant that appears in a hole.
 * When whacked it awards a fixed extra positive score.
 * Images are loaded from resources and cached in a static field.
 */

public class BonusMole extends HoleOccupant
{
    /**
     * Cached Image for the BonusMole graphic loaded from /assets/bonus.png.
     * May be null if the resource cannot be found.
     */

    private static final Image IMAGE;

    static
    {
        Image img = null;

        try
        {
            img = new ImageIcon(BonusMole.class.getResource("/assets/bonus.png")).getImage();
        }

        catch (Exception e)
        {
            // Resource missing or unreadable; IMAGE remains null.
        }

        IMAGE = img;
    }

    /**
     * Construct a BonusMole with the specified lifespan (in ticks).
     * The BonusMole starts hidden; call show() when spawning.
     *
     * @param lifeSpan number of engine ticks the BonusMole remains visible when shown; minimum 1
     */

    public BonusMole(int lifeSpan) { super(lifeSpan); }

    /**
     * Called when the player whacks this BonusMole.
     *
     * @return the score delta produced by whacking this BonusMole (extra positive value)
     */

    @Override
    public int whack() { return 300; }

    /**
     * Return the Image used to render this BonusMole.
     *
     * @return the cached Image, or null if the resource could not be loaded
     */

    @Override
    public Image getImage() { return IMAGE; }
}