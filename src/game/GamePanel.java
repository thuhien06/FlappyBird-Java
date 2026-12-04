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
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;
import objects.Bird;
import objects.Pipe;
import java.util.ArrayList;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 *
 * @author Thu Hiền
 */
public class GamePanel extends JPanel implements ActionListener, KeyListener {

    private static final int SCREEN_WIDTH = 800;
    private static final int SCREEN_HEIGHT = 600;
    private static final int FAIRY_SIZE = AssetManager.FAIRY_FRAME_SIZE * AssetManager.SCALE;
    private static final double BG_SCROLL_SPEED = 1.5;

    private Bird bird;
    private Timer timer;
    private ArrayList<Pipe> pipes;
    private boolean started = false;
    private boolean gameOver = false;
    private int score = 0;
    private int highScore = 0;
    private int tick = 0;
    private double bgOffsetX = 0;
    
    // Hiệu ứng rung màn hình
    private int shakeFrames = 0;
    private final int SHAKE_DURATION = 15;

    private final BufferedImage[] fairyFrames;

    private final Font fontScore = new Font("Arial", Font.BOLD, 30);
    private final Font fontBest = new Font("Arial", Font.BOLD, 20);
    private final Font fontTitle = new Font("Arial", Font.BOLD, 45);
    private final Font fontHint = new Font("Arial", Font.BOLD, 20);

    public GamePanel() {
        setPreferredSize(new java.awt.Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        setBackground(new Color(0x141A26));

        // Nạp ảnh một lần, sau đó AssetManager tự cache.
        AssetManager.load();
        SoundManager.loadEffect("score", "tap_sound.wav", 3);
        SoundManager.loadMusic("Fairy_Theater.wav", -8f);
        fairyFrames = AssetManager.frames(AssetManager.FAIRY_BLUE, AssetManager.FAIRY_FRAME_SIZE);

        bird = new Bird();
        pipes = new ArrayList<>();

        pipes.add(new Pipe(900));
        pipes.add(new Pipe(1200));
        pipes.add(new Pipe(1500));

        addKeyListener(this);
        setFocusable(true);
        
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (started && !gameOver) {
                    bird.jump();
                }
            }
        });

        timer = new Timer(16, this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
    if (!started || gameOver) {
        return;
    }

    tick++;

    // Chỉ cuộn background khi fairy chưa va chạm
    if (!bird.isFalling()) {
        bgOffsetX += BG_SCROLL_SPEED;
    }

    // Giảm thời gian rung
    if (shakeFrames > 0) {
        shakeFrames--;
    }

    // Fairy đang rơi sau va chạm
    if (bird.isFalling()) {
        bird.update();

        // Điều chỉnh theo vị trí mặt đất trong game
        int groundY = SCREEN_HEIGHT - 30;

        if (bird.isAtGround(groundY, FAIRY_SIZE)) {
            bird.land(groundY, FAIRY_SIZE);
            gameOver = true;
            SoundManager.stopMusic();
            timer.stop();
        }

        repaint();
        return;
    }

    bird.update();

    for (Pipe pipe : pipes) {
        pipe.setMovingVertically(score >= 15);
        pipe.update();

        int pipeCenterX = pipe.getX() + pipe.getWidth() / 2;
        int birdCenterX = bird.getX() + bird.getWidth() / 2;

        int offset = 60;

        if (!pipe.isPassed() && pipeCenterX - offset < birdCenterX) {
            score++;

            if (score > highScore) {
                highScore = score;
            }

            pipe.setPassed(true);
            SoundManager.play("score");
        }

        if (pipe.getX() + pipe.getWidth() < 0) {
            pipe.reset(pipe.getX() + 900);
        }
    }

    // Va chạm thì bắt đầu rơi, chưa GAME OVER ngay
    if (checkCollision()) {
        bird.startFalling();
        
        // Bắt đầu rung màn hình
        shakeFrames = SHAKE_DURATION;
    }

    repaint();
}

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        // Hiệu ứng rung màn hình
        if (shakeFrames > 0) {
            int shakeX = (int) (Math.sin(shakeFrames * 2.5) * 6);
            int shakeY = (int) (Math.cos(shakeFrames * 2.5) * 4);

            g2.translate(shakeX, shakeY);
        }

        // Giữ asset pixel-art sắc nét khi phóng to.
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        drawBackground(g2);

        for (Pipe pipe : pipes) {
            pipe.draw(g2);
        }

        drawFairy(g2);

        // Điểm số
        drawText(g2, "Score: " + score, 20, 40, fontScore, Color.WHITE);
        drawText(g2, "Best: " + highScore, 20, 70, fontBest, Color.WHITE);

        if (!started) {
            drawText(g2, "START", 320, 280, fontTitle, Color.WHITE);
            drawText(g2, "Press R to play", 310, 320, fontHint, Color.WHITE);
        }

        if (gameOver) {
            // Làm tối nền
            g2.setColor(new Color(0, 0, 0, 150));
            g2.fillRect(0, 0, getWidth(), getHeight());

            // Tiêu đề Game Over
            drawText(g2, "GAME OVER", 260, 250, fontTitle, new Color(0xFF6B6B));

            // Hiển thị điểm
            drawText(g2, "Your Score: " + score, 300, 310, fontScore, Color.WHITE);
            drawText(g2, "Best Score: " + highScore, 300, 350, fontScore, Color.WHITE);

            // Hướng dẫn chơi lại
            drawText(g2, "Press R to Restart", 300, 400, fontHint, Color.WHITE);
        }
        
        g2.dispose();
    }

    private static final double[] BG_LAYER_PARALLAX = {0.25, 0.50, 0.80, 1.15, 1.50};

    /** Nền rừng 5 lớp parallax: phóng vừa chiều cao màn hình và cuộn theo nhân vật. */
    private void drawBackground(Graphics2D g) {
        int panelWidth = Math.max(1, getWidth());
        int panelHeight = Math.max(1, getHeight());

        for (int i = 0; i < AssetManager.BG_LAYERS.length; i++) {
            BufferedImage layer = AssetManager.image(AssetManager.BG_LAYERS[i]);
            int bgW = layer.getWidth();
            int bgH = layer.getHeight();
            double scale = Math.max((double) panelWidth / bgW, (double) panelHeight / bgH);
            int tileW = (int) Math.round(bgW * scale);
            int tileH = (int) Math.round(bgH * scale);
            int dy = panelHeight - tileH;

            int offset = ((int) Math.round(bgOffsetX * BG_LAYER_PARALLAX[i])) % tileW;
            if (offset < 0) {
                offset += tileW;
            }
            for (int dx = -offset; dx < panelWidth; dx += tileW) {
                g.drawImage(layer, dx, dy, tileW, tileH, null);
            }
        }
    }

    /** Fairy bay lơ lửng, hoạt ảnh đổi khung theo tick. */
    private void drawFairy(Graphics2D g) {
        BufferedImage frame = fairyFrames[(tick / 4) % fairyFrames.length];
        int x = bird.getX() + bird.getWidth() / 2 - FAIRY_SIZE / 2;
        int y = bird.getY() + bird.getHeight() / 2 - FAIRY_SIZE / 2;
        g.drawImage(frame, x, y, FAIRY_SIZE, FAIRY_SIZE, null);
    }

    /** Chữ có bóng đen để đọc được trên nền rừng tối. */
    private void drawText(Graphics2D g, String text, int x, int y, Font font, Color color) {
        g.setFont(font);
        g.setColor(new Color(0, 0, 0, 190));
        g.drawString(text, x + 2, y + 2);
        g.setColor(color);
        g.drawString(text, x, y);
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
                || birdBounds.y + birdBounds.height >= SCREEN_HEIGHT) {
            return true;
        }

        for (Pipe pipe : pipes) {
            if (pipe.collidesWith(birdBounds)) {
                return true;
            }
        }

        return false;
    }

    private void restartGame() {
        bird.reset();

        score = 0;
        tick = 0;
        bgOffsetX = 0;
        gameOver = false;
        started = true;

        pipes.clear();
        pipes.add(new Pipe(900));
        pipes.add(new Pipe(1200));
        pipes.add(new Pipe(1500));
        SoundManager.startMusic();

        timer.start();
        repaint();
    }
}
