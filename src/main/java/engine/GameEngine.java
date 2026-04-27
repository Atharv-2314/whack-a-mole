package engine;

import model.*;
import ui.GameBoard;
import persistence.HighScoreManager;
import java.util.Random;
import java.util.concurrent.locks.ReentrantLock;

public class GameEngine implements Runnable // CONTROLS THE MAIN GAME //
{
    private final GameBoard board; // REFERENCE TO UI FOR UPDATE VISUALS AND INPUT RECEIVE //
    private final Random rnd = new Random();
    private volatile boolean running = true;

    private final HoleOccupant[] occupants = new HoleOccupant[18]; // ARRAY OF HOLE OCCUPANTS //
    private final ReentrantLock[] locks = new ReentrantLock[18];   // LOCK FOR EACH HOLE FOR THREAD SAFE ACCESS //

    private volatile int score = 0;
    private volatile int timeRemaining;
    private final int tickMillis;

    // Persistence manager for high score
    private final HighScoreManager highScoreManager = new HighScoreManager();

    public GameEngine(GameBoard board, int initialTimeSeconds, int tickMillis) {
        this.board = board;
        this.timeRemaining = initialTimeSeconds;
        this.tickMillis = tickMillis;
        for (int i = 0; i < locks.length; i++) locks[i] = new ReentrantLock();
    }

    public void stop() {
        running = false;
    }

    @Override
    public void run() // MAIN GAME //
    {
        Thread.currentThread().setName("GameEngine");
        board.setGameThread(Thread.currentThread());
        board.updateScore(score);
        board.updateTime(timeRemaining);
        board.updateHighScore(highScoreManager.getHighScore()); // SHOW HIGH SCORE AT START //

        try {
            while (running && timeRemaining > 0 && !Thread.currentThread().isInterrupted()) {
                maybeSpawn(); // RANDOM SPAWN A MOLE //

                for (int i = 0; i < occupants.length; i++) {
                    locks[i].lock();
                    try {
                        HoleOccupant occ = occupants[i];
                        if (occ != null) {
                            occ.tick();
                            if (!occ.isVisible()) {
                                occupants[i] = null;
                                board.clearHole(i);
                            }
                        }
                    } finally {
                        locks[i].unlock();
                    }
                }

                timeRemaining--;
                board.updateTime(timeRemaining);
                Thread.sleep(Math.max(1, tickMillis));
            }
        } catch (InterruptedException e) {
            running = false; // GRACEFUL SHUTDOWN //
        } finally {
            running = false;
            board.updateTime(0);

            // UPDATE PERSISTENCE //
            highScoreManager.addScore("Player", score);

            // GAME OVER SCREEN //
            int topScore = highScoreManager.getHighScore();
            board.updateHighScore(topScore); // REFRESH LABEL //
            board.showGameOver(score, topScore);
        }
    }

    // CALLED BY UI WHEN HOLE CLICKED //
    public void handleUserWhack(int index) {
        if (index < 0 || index >= occupants.length) {
            System.out.println("Ignored click: invalid hole index " + index);
            return;
        }

        locks[index].lock();
        HoleOccupant occ;

        try {
            occ = occupants[index];
            if (occ == null || !occ.isVisible()) {
                System.out.println("Ignored click: no visible occupant at index " + index);
                return;
            }
            occupants[index] = null;
        } finally {
            locks[index].unlock();
        }

        int delta;
        try {
            delta = occ.whack(); // Apply scoring logic
        } catch (Exception e) {
            System.out.println("Error while whacking occupant at index " + index);
            return;
        }

        score += delta;
        board.updateScore(score);
        board.clearHole(index);

        if (delta >= 1000) {
            timeRemaining += 3;
            board.updateTime(timeRemaining);
        }
    }

    private void maybeSpawn() // RANDOM SPAWN NEW OCCUPANT IN EMPTY HOLE //
    {
        final double spawnChance = 0.35;
        if (rnd.nextDouble() > spawnChance) return;

        int attempts = 6;
        while (attempts-- > 0) {
            int idx = rnd.nextInt(occupants.length);
            locks[idx].lock();
            try {
                if (occupants[idx] == null) {
                    HoleOccupant occ = chooseRandomOccupant();
                    if (occ != null) {
                        occ.show();
                        occupants[idx] = occ;
                        board.displayOccupantImage(idx, occ.getImage());
                    }
                    return;
                }
            } finally {
                locks[idx].unlock();
            }
        }
    }

    private HoleOccupant chooseRandomOccupant() // CHOOSE OCCUPANT TYPE //
    {
        double p = rnd.nextDouble();
        if (p < 0.70) return new Mole(3);
        if (p < 0.90) return new Bomb(3);
        return new BonusMole(4);
    }
}