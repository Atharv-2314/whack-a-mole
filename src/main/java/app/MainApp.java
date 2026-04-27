/*

 * NAME: ATHARV KUMAR
 * ROLL NUMBER: 2410110086
 * GRADED ASSIGNMENT 2
 */

package app;

import engine.GameEngine;
import ui.GameBoard;
import persistence.HighScoreManager;
import exceptions.HighScoreException;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainApp
{
    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(() -> {

            final GameEngine[] engineHolder = new GameEngine[1];
            final GameBoard[] boardHolder = new GameBoard[1];

            HighScoreManager highScoreManager = new HighScoreManager();

            // TEMPORARY BOARD FOR ERROR DIALOG //
            GameBoard tempBoard = new GameBoard(null, null);

            try {
                highScoreManager.loadScores();
            } catch (HighScoreException e) {
                JOptionPane.showMessageDialog(tempBoard,
                        "Could not load high scores. Starting fresh.",
                        "High Score Error", JOptionPane.WARNING_MESSAGE);
            }

            tempBoard.dispose(); // Close temp board after dialog

            // CREATE MAIN GAME WINDOW WITH CALLBACKS //
            boardHolder[0] = new GameBoard(
                    index -> {
                        if (engineHolder[0] != null) {
                            engineHolder[0].handleUserWhack(index);
                        }
                    },
                    () -> {
                        GameEngine engine = new GameEngine(boardHolder[0], 30, 100);
                        engineHolder[0] = engine;
                        Thread gameThread = new Thread(engine);
                        boardHolder[0].setGameThread(gameThread);
                        gameThread.start();
                    }
            );

            boardHolder[0].updateHighScore(highScoreManager.getHighScore());

            boardHolder[0].setOnResetEngine(() -> engineHolder[0] = null);

            boardHolder[0].addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    if (engineHolder[0] != null) {
                        engineHolder[0].stop();
                    }
                }
            });

            boardHolder[0].setVisible(true);
        });
    }
}
