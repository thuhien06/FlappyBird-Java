package objects;

import game.AssetManager;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.Random;

/**
 * Chướng ngại vật dạng cây thông (lấy cảm hứng từ Green-Tree.png):
 * thân thon dần, có cành nhỏ và tán lá thông xếp tầng nhọn,
 * chừa khoảng trống (gap) ở giữa cho fairy bay qua.
 */
public class Pipe {

    private static final int VARIANT_SPARSE = 2;

    private static final int SCALE = AssetManager.SCALE;
    private static final int SPRITE_W = 64 * SCALE;
    private static final int SPRITE_H = 240 * SCALE;

    private static final String[] TOP_TREES = {
        AssetManager.PINE_TOP_LUSH,
        AssetManager.PINE_TOP_DENSE,
        AssetManager.PINE_TOP_SPARSE,
    };

    private static final String[] BOTTOM_TREES = {
        AssetManager.PINE_BOTTOM_LUSH,
        AssetManager.PINE_BOTTOM_DENSE,
        AssetManager.PINE_BOTTOM_SPARSE,
    };

    private int x;
    private int gapY;
    private boolean movingVertically = false;
    private int verticalDirection = 1;
    private int verticalSpeed = 2;

    private final int minGapY = 120;
    private final int maxGapY = 350;

    private boolean passed = false;
    private int variant;

    private final int width = 64;
    private final int gap = 170;
    private final int speed = 3;

    private final int screenHeight = 600;

    private final Random random = new Random();

    public Pipe(int x) {
        this.x = x;
        this.gapY = randomGapY();
        this.variant = random.nextInt(TOP_TREES.length);
    }

    private int randomGapY() {
        return 120 + random.nextInt(210);
    }

    // Di chuyển cây sang trái
    public void update() {
        x -= speed;

        if (movingVertically) {
            gapY += verticalSpeed * verticalDirection;

            if (gapY <= minGapY) {
                gapY = minGapY;
                verticalDirection = 1;
            }

            if (gapY >= maxGapY) {
                gapY = maxGapY;
                verticalDirection = -1;
            }
        }
    }

    // Vẽ cây thông treo phía trên và cây thông mọc từ đất phía dưới
    public void draw(Graphics2D g) {
        int drawX = x + width / 2 - SPRITE_W / 2;

        BufferedImage topTree = AssetManager.scaled(TOP_TREES[variant], SCALE);
        g.drawImage(topTree, drawX, gapY - SPRITE_H, null);

        int gapEnd = gapY + gap;
        BufferedImage bottomTree = AssetManager.scaled(BOTTOM_TREES[variant], SCALE);
        g.drawImage(bottomTree, drawX, gapEnd, null);
    }

    /** Kiểm tra va chạm theo hình dáng thuôn nhọn của cây thông (ngọn hẹp, tán vừa, thân mảnh). */
    public boolean collidesWith(Rectangle birdBounds) {
        int centerX = x + width / 2;
        int boughW = (variant == VARIANT_SPARSE) ? 36 : 56;
        int tipH = 36;
        int boughSpan = 260;

        // Cây trên: từ y = 0 xuống gapY
        int topTipStart = Math.max(0, gapY - tipH);
        int topBoughStart = Math.max(0, gapY - boughSpan);
        if (intersectsCentered(birdBounds, centerX, topTipStart, gapY, 28)
                || intersectsCentered(birdBounds, centerX, topBoughStart, topTipStart, boughW)
                || intersectsCentered(birdBounds, centerX, 0, topBoughStart, 26)) {
            return true;
        }

        // Cây dưới: từ gapEnd xuống screenHeight
        int gapEnd = gapY + gap;
        int botTipEnd = Math.min(screenHeight, gapEnd + tipH);
        int botBoughEnd = Math.min(screenHeight, gapEnd + boughSpan);
        return intersectsCentered(birdBounds, centerX, gapEnd, botTipEnd, 28)
                || intersectsCentered(birdBounds, centerX, botTipEnd, botBoughEnd, boughW)
                || intersectsCentered(birdBounds, centerX, botBoughEnd, screenHeight, 26);
    }

    private boolean intersectsCentered(Rectangle target, int centerX, int y1, int y2, int boxWidth) {
        if (y2 <= y1) {
            return false;
        }
        Rectangle box = new Rectangle(centerX - boxWidth / 2, y1, boxWidth, y2 - y1);
        return target.intersects(box);
    }

    // Đưa cây trở lại bên phải màn hình
    public void reset(int newX) {
        x = newX;
        gapY = randomGapY();
        passed = false;
        variant = random.nextInt(TOP_TREES.length);
        
        //khi chơi lại, đưa cây về trạng thái đưngs yên
        movingVertically = false;
        verticalDirection = 1;
    }

    public int getX() {
        return x;
    }

    public int getWidth() {
        return width;
    }

    public int getGapY() {
        return gapY;
    }

    public int getGap() {
        return gap;
    }

    public boolean isPassed() {
        return passed;
    }

    public void setPassed(boolean passed) {
        this.passed = passed;
    }
    
    //ham bat chuyen dong
    public void setMovingVertically(boolean moving) {
        movingVertically = moving;
    }
}
