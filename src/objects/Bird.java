/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package objects;

/**
 *
 * @author Thu Hiền
 */
public class Bird {
    private int x;
    private double y;
    private double velocity;

    private final int width = 30;
    private final int height = 30;

    private final double gravity = 0.5;
    private final double jumpStrength = -8;

    // Trạng thái rơi sau khi va chạm
    private boolean falling = false;

    public Bird() {
        x = 150;
        y = 250;
        velocity = 0;
    }

    // Cập nhật chuyển động
    public void update() {
        velocity += gravity;
        y += velocity;
    }

    // Chim bay lên
    public void jump() {
        if (!falling) {
            velocity = jumpStrength;
        }
    }

    // Bắt đầu rơi khi va chạm cây
    public void startFalling() {
        falling = true;
        velocity = 0;
    }

    public boolean isFalling() {
        return falling;
    }

    // Kiểm tra chim đã chạm đất chưa
    public boolean isAtGround(int groundY, int fairySize) {
        int fairyBottom = getY() + height / 2 - fairySize / 2 + fairySize;
        return fairyBottom >= groundY;
    }

    // Dừng chim tại mặt đất
    public void land(int groundY, int fairySize) {
        y = groundY - fairySize + fairySize / 2 - height / 2;
        velocity = 0;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return (int) y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public void reset() {
        y = 250;
        velocity = 0;
        falling = false;
    }
}