package model;
import java.awt.Image;

/**
 * Abstract base for any object that can appear in a hole.
 * Subclasses must implement whack() and getImage().
 */

public abstract class HoleOccupant
{
    protected boolean visible;
    protected int timeRemaining;
    protected final int lifeSpan;

    /**
     * Construct an occupant with the given lifespan (in ticks).
     * The occupant starts hidden; caller should call show() when spawning.
     */

    protected HoleOccupant(int lifeSpan)
    {
        this.lifeSpan = Math.max(1, lifeSpan);
        this.timeRemaining = this.lifeSpan;
        this.visible = false;
    }

    /** Make the occupant visible and reset its timer. */

    public void show()
    {
        this.visible = true;
        this.timeRemaining = this.lifeSpan;
    }

    /** Hide the occupant immediately. */

    public void hide() { this.visible = false; }

    /** Return whether the occupant is currently visible. */

    public boolean isVisible() { return visible; }

    /**
     * Called once per engine tick. Decrements remaining time by one tick.
     * When timeRemaining reaches zero the occupant hides itself.
     */

    public void tick()
    {
        if (!visible) return;
        timeRemaining = Math.max(0, timeRemaining - 1);
        if (timeRemaining == 0) hide();
    }

    /** Called when the player clicks this occupant. Return score. */

    public abstract int whack();

    /** Return the image used to render this occupant (AWT Image here). */
    public abstract Image getImage();
}
