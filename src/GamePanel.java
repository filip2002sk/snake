import java.awt.*;
import java.awt.event.*;
import java.util.Random;
import javax.swing.*;
import javax.sound.sampled.*;
import java.io.File;

public class GamePanel extends JPanel implements ActionListener{
    static final int SCREEN_WIDTH = 600;
    static final int SCREEN_HEIGHT = 600;
    static final int UNIT_SIZE = 25;
    static final int GAME_UNITS =
            (SCREEN_WIDTH * SCREEN_HEIGHT) / UNIT_SIZE;
    static final int DELAY = 100;

    final int[] x = new int[GAME_UNITS];
    final int[] y = new int[GAME_UNITS];

    int bodyParts = 6;
    int applesEaten;
    int appleX;
    int appleY;
    int highScore = 0;

    char direction = 'R';
    boolean running = false;

    Timer timer;
    Random random;

    GamePanel() {
        random = new Random();

        setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(new MyKeyAdapter());

        startGame();
    }

    public void startGame() {
        newApple();
        running = true;
        timer = new Timer(DELAY, this);
        timer.start();
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;

        GradientPaint gradient = new GradientPaint(
                0,
                0,
                new Color(20,20,20),
                0,
                SCREEN_HEIGHT,
                new Color(5,5,5));

        g2.setPaint(gradient);
        g2.fillRect(0,0,SCREEN_WIDTH,SCREEN_HEIGHT);

        if (running) {
            // Draw grid
            g.setColor(new Color(40, 40, 40));

            for (int i = 0; i < SCREEN_HEIGHT / UNIT_SIZE; i++) {

                g.drawLine(
                        i * UNIT_SIZE,
                        0,
                        i * UNIT_SIZE,
                        SCREEN_HEIGHT);

                g.drawLine(
                        0,
                        i * UNIT_SIZE,
                        SCREEN_WIDTH,
                        i * UNIT_SIZE);
            }

            // Draw apple
            // Apple
            g.setColor(new Color(220, 30, 30));
            g.fillOval(appleX, appleY, UNIT_SIZE, UNIT_SIZE);

            // Highlight
            g.setColor(new Color(255, 120, 120));
            g.fillOval(appleX + 5, appleY + 5, 6, 6);

            // Stem
            g.setColor(new Color(90, 60, 20));
            g.fillRect(appleX + 11, appleY - 2, 3, 6);

            // Leaf
            g.setColor(new Color(40, 180, 40));
            g.fillOval(appleX + 13, appleY + 1, 7, 4);

            // Draw snake
            for (int i = 0; i < bodyParts; i++) {

                if (i == 0) {

                    // Head
                    g.setColor(new Color(20, 180, 20));
                    g.fillRoundRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE, 10, 10);

                    // Eyes
                    g.setColor(Color.WHITE);
                    g.fillOval(x[i] + 5, y[i] + 6, 5, 5);
                    g.fillOval(x[i] + 15, y[i] + 6, 5, 5);

                    g.setColor(Color.BLACK);
                    g.fillOval(x[i] + 6, y[i] + 7, 2, 2);
                    g.fillOval(x[i] + 16, y[i] + 7, 2, 2);

                } else {

                    g.setColor(new Color(
                            30,
                            180 - (i * 2),
                            30));

                    g.fillRoundRect(
                            x[i],
                            y[i],
                            UNIT_SIZE,
                            UNIT_SIZE,
                            12,
                            12);
                }
            }

            // Draw score
            g.setColor(Color.WHITE);
            g.setFont(new Font("Consolas", Font.BOLD, 24));

            g.drawString("Your Score: " + applesEaten,20,30);
            g.drawString("Best Score: " + highScore,420,30);

        } else {
            gameOver(g);
        }
    }

    public void newApple() {
        appleX = random.nextInt(SCREEN_WIDTH / UNIT_SIZE) * UNIT_SIZE;
        appleY = random.nextInt(SCREEN_HEIGHT / UNIT_SIZE) * UNIT_SIZE;
    }

    public void move() {

        for (int i = bodyParts; i > 0; i--) {
            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }

        switch (direction) {
            case 'U':
                y[0] -= UNIT_SIZE;
                break;
            case 'D':
                y[0] += UNIT_SIZE;
                break;
            case 'L':
                x[0] -= UNIT_SIZE;
                break;
            case 'R':
                x[0] += UNIT_SIZE;
                break;
        }
    }

    public void checkApple() {

        if (x[0] == appleX && y[0] == appleY) {
            bodyParts++;
            applesEaten++;

            if (applesEaten > highScore) {
                highScore = applesEaten;
            }

            playAppleSound();

            newApple();
        }
    }

    public void checkCollisions() {

        for (int i = bodyParts; i > 0; i--) {

            if (x[0] == x[i] && y[0] == y[i]) {
                running = false;
            }
        }

        if (x[0] < 0) running = false;
        if (x[0] >= SCREEN_WIDTH) running = false;
        if (y[0] < 0) running = false;
        if (y[0] >= SCREEN_HEIGHT) running = false;

        if (!running) {
            timer.stop();
        }
    }

    public void playAppleSound() {

        try {

            AudioInputStream audio =
                    AudioSystem.getAudioInputStream(new File("apple.wav"));

            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            clip.start();

        } catch (Exception e) {
            System.out.println("Sound not found.");
        }
    }

    public void gameOver(Graphics g) {
        // GAME OVER
        g.setColor(new Color(220, 40, 40));
        g.setFont(new Font("Arial", Font.BOLD, 60));
        FontMetrics metrics = getFontMetrics(g.getFont());

        g.drawString(
                "GAME OVER",
                (SCREEN_WIDTH - metrics.stringWidth("GAME OVER")) / 2,
                SCREEN_HEIGHT / 2 - 40
        );

        // Score
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 28));
        metrics = getFontMetrics(g.getFont());

        String scoreText = "Your Score: " + applesEaten;
        g.drawString(
                scoreText,
                (SCREEN_WIDTH - metrics.stringWidth(scoreText)) / 2,
                SCREEN_HEIGHT / 2 + 20
        );

        // High Score
        String highScoreText = "Best Score: " + highScore;
        g.drawString(
                highScoreText,
                (SCREEN_WIDTH - metrics.stringWidth(highScoreText)) / 2,
                SCREEN_HEIGHT / 2 + 60
        );

        // Restart hint
        g.setFont(new Font("Arial", Font.PLAIN, 18));
        metrics = getFontMetrics(g.getFont());

        String restartText = "Press R to play again";
        g.drawString(
                restartText,
                (SCREEN_WIDTH - metrics.stringWidth(restartText)) / 2,
                SCREEN_HEIGHT / 2 + 110
        );
    }

    public void restartGame() {

        bodyParts = 6;
        applesEaten = 0;
        direction = 'R';

        for (int i = 0; i < GAME_UNITS; i++) {
            x[i] = 0;
            y[i] = 0;
        }

        startGame();
        repaint();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            move();
            checkApple();
            checkCollisions();
        }

        repaint();
    }

    public class MyKeyAdapter extends KeyAdapter {

        @Override
        public void keyPressed(KeyEvent e) {

            switch (e.getKeyCode()) {

                case KeyEvent.VK_LEFT:
                    if (direction != 'R')
                        direction = 'L';
                    break;

                case KeyEvent.VK_RIGHT:
                    if (direction != 'L')
                        direction = 'R';
                    break;

                case KeyEvent.VK_UP:
                    if (direction != 'D')
                        direction = 'U';
                    break;

                case KeyEvent.VK_DOWN:
                    if (direction != 'U')
                        direction = 'D';
                    break;

                case KeyEvent.VK_R:
                    if (!running) {
                        restartGame();
                    }
                    break;
            }
        }
    }
}
