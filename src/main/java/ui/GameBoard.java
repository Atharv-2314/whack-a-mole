package ui;

import model.HoleOccupant;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;

public class GameBoard extends JFrame {
    // CALLBACK INTERFACE FOR WIRING TO ENGINE //
    public interface OnHoleClick {
        void onHoleClicked(int index);
    }

    public interface OnStart {
        void onStart();
    }

    public void setOnStart(OnStart callback) {
        this.onStart = callback;
    }

    public void setOnResetEngine(Runnable r) {
        this.onResetEngine = r;
    }

    public void setOnHoleClick(OnHoleClick callback) {
        this.onHoleClick = callback;
    }

    private OnHoleClick onHoleClick;
    private OnStart onStart;
    private Runnable onResetEngine;

    private static final long serialVersionUID = 1L;
    private static final ImageIcon EMPTY_ICON;
    public static final int HOLE_COUNT = 18;

    static {
        ImageIcon tmp;
        try {
            tmp = new ImageIcon(GameBoard.class.getResource("/assets/empty.png"));
        } catch (Exception e) {
            Image placeholder = new BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB);
            tmp = new ImageIcon(placeholder);
        }
        EMPTY_ICON = tmp;
    }

    private final HoleLabel[] holeLabels = new HoleLabel[HOLE_COUNT];
    private final JLabel scoreLabel = new JLabel("Score: 0", SwingConstants.CENTER);
    private final JLabel highScoreLabel = new JLabel("High Score: 0", SwingConstants.LEFT); // NEW
    private final JLabel timeLabel = new JLabel("Time: 0", SwingConstants.RIGHT);

    private volatile Thread gameThread;   // REFERENCE TO GAME THREAD TO START OR RESET //
    private final JButton startButton;

    public GameBoard() {
        this(null, null);
    }

    public GameBoard(OnHoleClick onHoleClick, OnStart onStart) {
        this.onHoleClick = onHoleClick;
        this.onStart = onStart;
        this.startButton = new JButton("Start");
        initUI();
    }

    private void initUI() {
        setTitle("Whack-A-Mole");
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout());
        setSize(800, 600);
        setLocationRelativeTo(null);

        JPanel northPanel = new JPanel(new BorderLayout());   // NORTH PANEL //
        northPanel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        northPanel.add(highScoreLabel, BorderLayout.WEST);
        northPanel.add(scoreLabel, BorderLayout.CENTER);
        northPanel.add(timeLabel, BorderLayout.EAST);
        add(northPanel, BorderLayout.NORTH);

        JButton exitButton = new JButton("Exit");
        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));   // SOUTH PANEL //
        southPanel.add(startButton);
        southPanel.add(exitButton);
        add(southPanel, BorderLayout.SOUTH);

        JPanel centerPanel = new JPanel(new GridLayout(3, 6, 4, 4));   // HOLE PANEL //
        centerPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        for (int i = 0; i < HOLE_COUNT; i++) {
            HoleLabel hl = new HoleLabel(i);
            holeLabels[i] = hl;
            centerPanel.add(hl);
            hl.setIcon(new ImageIcon(scaleForLabel(hl, EMPTY_ICON.getImage())));
        }

        add(centerPanel, BorderLayout.CENTER);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (gameThread != null && gameThread.isAlive()) {
                    gameThread.interrupt();
                    try {
                        gameThread.join(500);
                    } catch (InterruptedException ignored) {
                    }
                }
                dispose();
            }
        });

        exitButton.addActionListener(ev -> dispatchEvent(new WindowEvent(this, WindowEvent.WINDOW_CLOSING)));
        startButton.addActionListener(ev -> {
            startButton.setEnabled(false);
            if (onStart != null) onStart.onStart();
        });

        setVisible(true);
    }

    public void setGameThread(Thread t) {
        this.gameThread = t;
    }

    public void updateScore(int newScore) {
        SwingUtilities.invokeLater(() -> scoreLabel.setText("Score: " + newScore));
    }

    public void updateHighScore(int newHighScore) {
        SwingUtilities.invokeLater(() -> highScoreLabel.setText("High Score: " + newHighScore));
    }

    public void updateTime(int newTime) {
        SwingUtilities.invokeLater(() -> timeLabel.setText("Time: " + newTime));
    }

    public void displayOccupantImage(int index, Image occImage) {
        if (index < 0 || index >= holeLabels.length) return;
        SwingUtilities.invokeLater(() -> {
            ImageIcon icon = (occImage == null)
                    ? new ImageIcon(scaleForLabel(holeLabels[index], EMPTY_ICON.getImage()))
                    : new ImageIcon(scaleForLabel(holeLabels[index], occImage));
            holeLabels[index].setIcon(icon);
            holeLabels[index].revalidate();
            holeLabels[index].repaint();
        });
    }

    public void clearHole(int index) {
        if (index < 0 || index >= holeLabels.length) return;
        SwingUtilities.invokeLater(() -> {
            holeLabels[index].setIcon(new ImageIcon(scaleForLabel(holeLabels[index], EMPTY_ICON.getImage())));
            holeLabels[index].revalidate();
            holeLabels[index].repaint();
        });
    }

    private Image scaleForLabel(JLabel label, Image src)   // FIT IMAGE IN GIVEN HOLE PANEL //
    {
        if (src == null) return EMPTY_ICON.getImage();
        int w = label.getWidth(), h = label.getHeight();

        if (w <= 0 || h <= 0) {
            Dimension content = getContentPane().getSize();
            if (content.width <= 0 || content.height <= 0) {
                w = 133;
                h = 167;
            } else {
                w = Math.max(1, (content.width - 16) / 6);
                h = Math.max(1, (content.height - 120) / 3);
            }
        }

        return src.getScaledInstance(w, h, Image.SCALE_SMOOTH);
    }

    private void handleHoleClick(int index) {
        if (onHoleClick != null) onHoleClick.onHoleClicked(index);
    }

    public void enableStartButton(boolean enabled) {
        SwingUtilities.invokeLater(() -> startButton.setEnabled(enabled));
    }

    private class HoleLabel extends JLabel {
        private final int index;

        HoleLabel(int index) {
            this.index = index;
            setHorizontalAlignment(SwingConstants.CENTER);
            setVerticalAlignment(SwingConstants.CENTER);
            setOpaque(true);
            setBackground(Color.DARK_GRAY);
            setBorder(BorderFactory.createLineBorder(Color.BLACK));
            setPreferredSize(new Dimension(120, 120));

            // DEBOUNCED CLICK HANDLER //
            addMouseListener(new MouseAdapter() {
                private boolean recentlyClicked = false;

                @Override
                public void mousePressed(MouseEvent e) {
                    if (recentlyClicked) return;
                    recentlyClicked = true;

                    handleHoleClick(index);

                    Timer timer = new Timer(100, evt -> recentlyClicked = false);
                    timer.setRepeats(false);
                    timer.start();
                }
            });

            addComponentListener(new ComponentAdapter() {
                @Override
                public void componentResized(ComponentEvent e) {
                    Icon ic = getIcon();
                    if (ic instanceof ImageIcon) {
                        Image img = ((ImageIcon) ic).getImage();
                        setIcon(new ImageIcon(scaleForLabel(HoleLabel.this, img)));
                    }
                }
            });
        }
    }

    // GAME OVER PANEL //

    public void showGameOver(int finalScore, int highScore) {
        SwingUtilities.invokeLater(() -> {
            getContentPane().removeAll();

            JPanel gameOverPanel = new JPanel(new BorderLayout(10, 10));
            gameOverPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            JLabel title = new JLabel("Game Over", SwingConstants.CENTER);
            title.setFont(new Font("Arial", Font.BOLD, 32));

            JLabel scoreLabel = new JLabel("Your Score: " + finalScore, SwingConstants.CENTER);
            scoreLabel.setFont(new Font("Arial", Font.PLAIN, 24));

            JLabel highScoreLabel = new JLabel("High Score: " + highScore, SwingConstants.CENTER);
            highScoreLabel.setFont(new Font("Arial", Font.PLAIN, 24));

            JPanel scoresPanel = new JPanel(new GridLayout(2, 1, 10, 10));
            scoresPanel.add(scoreLabel);
            scoresPanel.add(highScoreLabel);

            JButton restartButton = new JButton("Play Again");
            JButton exitButton = new JButton("Exit");

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
            buttonPanel.add(restartButton);
            buttonPanel.add(exitButton);

            gameOverPanel.add(title, BorderLayout.NORTH);
            gameOverPanel.add(scoresPanel, BorderLayout.CENTER);
            gameOverPanel.add(buttonPanel, BorderLayout.SOUTH);

            add(gameOverPanel, BorderLayout.CENTER);

            // RESTART GAME //
            restartButton.addActionListener(ev -> {
                dispose(); // Close current window
                try {
                    app.MainApp.main(new String[0]); // Relaunch the app
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });

            // EXIT GAME //
            exitButton.addActionListener(ev -> dispatchEvent(new WindowEvent(this, WindowEvent.WINDOW_CLOSING)));

            revalidate();
            repaint();
        });
    }
}