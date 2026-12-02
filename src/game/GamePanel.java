/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package game;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import objects.Bird;
import objects.Pipe;
import java.util.ArrayList;
import java.awt.Rectangle;

/**
 *
 * @author Thu Hiền
 */
public class GamePanel extends JPanel implements ActionListener, KeyListener {

    private Bird bird;
    private Timer timer;
    private ArrayList<Pipe> pipes;
    private boolean started = false;
    private boolean gameOver = false;
    private int score = 0;
    private int highScore = 0;

    public GamePanel() {
        setPreferredSize(new java.awt.Dimension(800, 600));
        setBackground(Color.CYAN);

        bird = new Bird();
        pipes = new ArrayList<>();

        pipes.add(new Pipe(800));
        pipes.add(new Pipe(1100));
        pipes.add(new Pipe(1400));

        addKeyListener(this);
        setFocusable(true);

        timer = new Timer(16, this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
         if (!started || gameOver) {
            return;
        }
        bird.update();

        for (Pipe pipe : pipes) {
            pipe.update();

            if (!pipe.isPassed()
                    && pipe.getX() + pipe.getWidth() < bird.getX()) {
                score++;
                if (score > highScore) {
                    highScore = score;
                }

                pipe.setPassed(true);
            }

            if (pipe.getX() + pipe.getWidth() < 0) {
                pipe.reset(pipe.getX() + 900);
            }
        }

        if (checkCollision()) {
            gameOver = true;
            timer.stop();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Vẽ chim
        g.setColor(Color.YELLOW);
        g.fillOval(bird.getX(), bird.getY(), 40, 40);

        // Vẽ ống trên và dưới
        for (Pipe pipe : pipes) {
            pipe.draw(g);
        }
        
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 30));
        g.drawString("Score: " + score, 20, 40);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Best: " + highScore, 20, 70);
        
        if (!started) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 45));
            g.drawString("START", 320, 280);

            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("Press R to play", 310, 320);
        }
        
        if (gameOver) {
            // Làm tối nền
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 0, 800, 600);

            // Tiêu đề Game Over
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 45));
            g.drawString("GAME OVER", 260, 250);

            // Hiển thị điểm
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 30));
            g.drawString("Your Score: " + score, 300, 310);
            g.drawString("Best Score: " + highScore, 300, 350);

            // Hướng dẫn chơi lại
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("Press R to Restart", 300, 400);
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_R) {
            if (!started || gameOver) {
                restartGame();
            }
        }

        if (e.getKeyCode() == KeyEvent.VK_SPACE
                && started && !gameOver) {
            bird.jump();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }
    
    private boolean checkCollision() {
        Rectangle birdBounds = new Rectangle(
                bird.getX(),
                bird.getY(),
                bird.getWidth(),
                bird.getHeight()
        );
        if (birdBounds.y <= 0
                || birdBounds.y + birdBounds.height >= 600) {
            return true;
        }

        for (Pipe pipe : pipes) {
            Rectangle topPipe = new Rectangle(
                    pipe.getX(),
                    0,
                    pipe.getWidth(),
                    pipe.getGapY()
            );

            Rectangle bottomPipe = new Rectangle(
                    pipe.getX(),
                    pipe.getGapY() + pipe.getGap(),
                    pipe.getWidth(),
                    600 - (pipe.getGapY() + pipe.getGap())
            );

            if (birdBounds.intersects(topPipe)
                    || birdBounds.intersects(bottomPipe)) {
                return true;
            }
        }

        return false;
    }
    
    private void restartGame() {
        bird.reset();

        score = 0;
        gameOver = false;
        started = true;

        pipes.clear();
        pipes.add(new Pipe(800));
        pipes.add(new Pipe(1100));
        pipes.add(new Pipe(1400));

        timer.start();
        repaint();
    }
}