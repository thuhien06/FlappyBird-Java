import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;

/**
 * Sinh asset chướng ngại vật dạng cây thông (pine/conifer) theo phong cách
 * Legacy-Fantasy Green-Tree.png: thân thon dần có rễ loe và cành nhỏ,
 * tán lá thông xếp tầng nhọn rủ tự nhiên (không còn dạng ống thẳng).
 *
 * Chạy từ thư mục gốc project:
 *   javac -encoding UTF-8 -d build/tools tools/GenerateObstacles.java
 *   java -cp build/tools GenerateObstacles
 */
public class GenerateObstacles {

    private static final int W = 64;
    private static final int H = 240;

    // Bảng màu vỏ cây (nâu trầm giống Green-Tree.png, có viền sáng nhẹ bên trái)
    private static final int BARK_OUTLINE = 0xFF140D06;
    private static final int BARK_DARK    = 0xFF281A0D;
    private static final int BARK_MID     = 0xFF452E17;
    private static final int BARK_LIGHT   = 0xFF694825;
    private static final int BARK_HL      = 0xFF875F33;

    // Bảng màu lá thông xanh rừng (tương phản tốt với nền rừng tối lạnh #0C0F21 / #303649)
    private static final int LEAF_OUTLINE = 0xFF0A170B;
    private static final int LEAF_DEEP    = 0xFF122B13;
    private static final int LEAF_DARK    = 0xFF1B401B;
    private static final int LEAF_BASE    = 0xFF285823;
    private static final int LEAF_MID     = 0xFF3A742C;
    private static final int LEAF_LIGHT   = 0xFF549338;
    private static final int LEAF_HL      = 0xFF72B048;

    // Biến thể xanh đậm hơn cho cây dense
    private static final int DENSE_DEEP   = 0xFF0E2310;
    private static final int DENSE_DARK   = 0xFF163517;
    private static final int DENSE_BASE   = 0xFF20491E;
    private static final int DENSE_MID    = 0xFF306326;
    private static final int DENSE_LIGHT  = 0xFF488232;
    private static final int DENSE_HL     = 0xFF639D41;

    public static void main(String[] args) throws Exception {
        File outDir = new File("assets/images/obstacles");
        outDir.mkdirs();

        save(renderTree(false, Variant.LUSH,   101L), new File(outDir, "pine_bottom_lush.png"));
        save(renderTree(true,  Variant.LUSH,   102L), new File(outDir, "pine_top_lush.png"));
        save(renderTree(false, Variant.DENSE,  201L), new File(outDir, "pine_bottom_dense.png"));
        save(renderTree(true,  Variant.DENSE,  202L), new File(outDir, "pine_top_dense.png"));
        save(renderTree(false, Variant.SPARSE, 301L), new File(outDir, "pine_bottom_sparse.png"));
        save(renderTree(true,  Variant.SPARSE, 302L), new File(outDir, "pine_top_sparse.png"));

        System.out.println("Generated pine obstacle assets in " + outDir.getAbsolutePath());
    }

    private enum Variant {
        LUSH, DENSE, SPARSE
    }

    private static BufferedImage renderTree(boolean hanging, Variant variant, long seed) {
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
        Random rnd = new Random(seed);

        int[] cx = new int[H];
        int[] halfW = new int[H];

        // 1. Thân cây thon mảnh dần từ gốc lên ngọn (giống tỷ lệ mảnh trong Green-Tree.png).
        double phase = rnd.nextDouble() * Math.PI * 2;
        double freq = 0.04 + rnd.nextDouble() * 0.015;
        for (int y = 0; y < H; y++) {
            double d = hanging ? (double) (H - 1 - y) / (H - 1) : (double) y / (H - 1);
            double sway = Math.sin(y * freq + phase) * (0.8 + 0.5 * d);
            cx[y] = (int) Math.round(W / 2.0 + sway);

            double baseW;
            if (d < 0.15) {
                baseW = 0.8 + d * 10.0;           // 0.8 -> 2.3
            } else if (d < 0.82) {
                baseW = 2.3 + (d - 0.15) * 4.2;   // 2.3 -> 5.1
            } else {
                double t = (d - 0.82) / 0.18;
                baseW = 5.1 + t * t * 4.0;        // 5.1 -> 9.1 (loe nhẹ ở rễ)
            }
            if (variant == Variant.SPARSE) {
                baseW *= 0.86;
            }
            halfW[y] = Math.max(1, (int) Math.round(baseW));
        }

        drawTrunk(img, cx, halfW, rnd);
        drawTwigs(img, cx, halfW, hanging, variant, rnd);
        drawPineFoliage(img, cx, hanging, variant, rnd);

        return img;
    }

    private static void drawTrunk(BufferedImage img, int[] cx, int[] halfW, Random rnd) {
        for (int y = 0; y < H; y++) {
            int center = cx[y];
            int hw = halfW[y];
            int x0 = center - hw;
            int x1 = center + hw;

            for (int x = x0; x <= x1; x++) {
                if (x < 0 || x >= W) {
                    continue;
                }
                int color;
                if (x == x0 || x == x1) {
                    color = BARK_OUTLINE;
                } else {
                    double rel = (double) (x - x0) / Math.max(1, x1 - x0);
                    if (rel < 0.25) {
                        color = (rnd.nextFloat() < 0.28) ? BARK_HL : BARK_LIGHT;
                    } else if (rel < 0.62) {
                        color = (rnd.nextFloat() < 0.16) ? BARK_DARK : BARK_MID;
                    } else {
                        color = BARK_DARK;
                    }
                }
                img.setRGB(x, y, color);
            }

            if (hw >= 3 && rnd.nextFloat() < 0.20) {
                int gx = center + rnd.nextInt(hw) - hw / 3;
                if (gx > x0 && gx < x1 && gx >= 0 && gx < W) {
                    img.setRGB(gx, y, BARK_DARK);
                }
            }
        }
    }

    private static void drawTwigs(BufferedImage img, int[] cx, int[] halfW,
                                  boolean hanging, Variant variant, Random rnd) {
        int twigCount = (variant == Variant.SPARSE) ? 11 : 6;
        int startDist = (variant == Variant.SPARSE) ? 14 : 78;
        for (int i = 0; i < twigCount; i++) {
            int dist = startDist + i * ((H - startDist - 12) / twigCount) + rnd.nextInt(8);
            if (dist >= H - 4) {
                continue;
            }
            int y = hanging ? (H - 1 - dist) : dist;
            int dir = (i % 2 == 0) ? -1 : 1;
            int len = (variant == Variant.SPARSE ? 8 : 6) + rnd.nextInt(7);
            int startX = cx[y] + dir * Math.max(1, halfW[y] - 1);

            for (int k = 0; k < len; k++) {
                int px = startX + dir * k;
                // Cành cong nhẹ hướng lên ở đầu cành (hoặc hơi rủ ở phần giữa)
                int py = y + (hanging ? (k / 3) : -(k / 3)) + (k > len * 2 / 3 ? (hanging ? 1 : -1) : 0);
                if (px >= 1 && px < W - 1 && py >= 1 && py < H - 1) {
                    setIfEmpty(img, px, py, BARK_DARK);
                    if (k < len / 2) {
                        setIfEmpty(img, px, py + 1, BARK_OUTLINE);
                    }
                    if (dir < 0 && k < len - 1) {
                        setIfEmpty(img, px, py - 1, BARK_LIGHT);
                    }
                }
            }
        }
    }

    private static void drawPineFoliage(BufferedImage img, int[] cx, boolean hanging,
                                        Variant variant, Random rnd) {
        // Mỗi tầng: {khoảng cách từ ngọn, độ vươn ngang mỗi bên, chiều cao tầng}
        int[][] tiers;
        if (variant == Variant.LUSH) {
            tiers = new int[][]{
                {  2,  7, 14},
                { 14, 12, 16},
                { 30, 17, 18},
                { 50, 22, 20},
                { 74, 25, 21},
                {102, 23, 20},
                {132, 19, 18}
            };
        } else if (variant == Variant.DENSE) {
            tiers = new int[][]{
                {  2,  8, 15},
                { 13, 14, 18},
                { 28, 19, 20},
                { 46, 23, 22},
                { 66, 26, 23},
                { 88, 27, 23},
                {112, 24, 21},
                {138, 20, 19}
            };
        } else {
            tiers = new int[][]{
                {  2,  6, 13},
                { 17, 11, 15},
                { 38, 15, 16},
                { 66, 19, 17},
                { 98, 16, 15},
                {132, 14, 14}
            };
        }

        int cDeep  = (variant == Variant.DENSE) ? DENSE_DEEP  : LEAF_DEEP;
        int cDark  = (variant == Variant.DENSE) ? DENSE_DARK  : LEAF_DARK;
        int cBase  = (variant == Variant.DENSE) ? DENSE_BASE  : LEAF_BASE;
        int cMid   = (variant == Variant.DENSE) ? DENSE_MID   : LEAF_MID;
        int cLight = (variant == Variant.DENSE) ? DENSE_LIGHT : LEAF_LIGHT;
        int cHl    = (variant == Variant.DENSE) ? DENSE_HL    : LEAF_HL;

        boolean[][] mask = new boolean[W][H];
        double[][] shade = new double[W][H];

        for (int t = 0; t < tiers.length; t++) {
            int dist = tiers[t][0];
            int span = tiers[t][1];
            int th   = tiers[t][2];

            int baseTopY = hanging ? (H - 1 - dist - th) : dist;
            int midY = Math.max(0, Math.min(H - 1, baseTopY + th / 2));
            int centerX = cx[midY];

            int leftSpan  = span + rnd.nextInt(3) - 1;
            int rightSpan = span + rnd.nextInt(3) - 1;
            if (variant == Variant.SPARSE && t > 1) {
                if (t % 2 == 0) {
                    leftSpan = Math.max(4, leftSpan - 6);
                } else {
                    rightSpan = Math.max(4, rightSpan - 6);
                }
            }

            // Vẽ tầng tán thông kiểu cánh thông xòe nhọn có răng cưa lá kim (nhiều lớp lá chồng nhau).
            stampConiferBough(mask, shade, centerX, baseTopY, leftSpan, rightSpan, th, hanging, rnd);
        }

        // Loại bỏ các điểm ảnh lá bị tách rời hẳn khỏi tán chính
        pruneIsolated(mask);

        // Viền ngoài tối
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) {
                if (!mask[x][y] && hasNeighbor(mask, x, y)) {
                    img.setRGB(x, y, LEAF_OUTLINE);
                }
            }
        }

        // Tô màu lá kim có chiều sâu nội tầng (sáng ở trên-trái mỗi chùm, tối ở khe rậm và mép dưới)
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) {
                if (!mask[x][y]) {
                    continue;
                }
                double n = (rnd.nextDouble() - 0.5) * 0.16;
                // Thêm vân lá kim sọc chéo nhẹ đặc trưng của pixel art cây thông
                if (((x + y * 2) % 5) == 0) {
                    n -= 0.12;
                }
                double sVal = shade[x][y] + n;
                boolean bottomEdge = (y + 1 >= H) || !mask[x][y + 1];
                boolean topEdge    = (y - 1 < 0)  || !mask[x][y - 1];
                if (bottomEdge) {
                    sVal -= 0.22;
                } else if (topEdge) {
                    sVal += 0.18;
                }

                int color;
                if (sVal >= 0.80) {
                    color = cHl;
                } else if (sVal >= 0.62) {
                    color = cLight;
                } else if (sVal >= 0.44) {
                    color = cMid;
                } else if (sVal >= 0.26) {
                    color = cBase;
                } else if (sVal >= 0.12) {
                    color = cDark;
                } else {
                    color = cDeep;
                }
                img.setRGB(x, y, color);
            }
        }
    }

    /**
     * Vẽ một tầng cành thông gồm các nhánh lá kim xòe hai bên và rủ nhẹ,
     * tạo dáng tam giác phân nhánh lởm chởm giống Green-Tree.png.
     */
    private static void stampConiferBough(boolean[][] mask, double[][] shade,
                                          int centerX, int topY, int leftSpan, int rightSpan,
                                          int th, boolean hanging, Random rnd) {
        // Số chùm lá phụ dọc theo tầng
        int fronds = Math.max(3, (leftSpan + rightSpan) / 9);
        for (int row = 0; row < th; row++) {
            int y = topY + row;
            if (y < 0 || y >= H) {
                continue;
            }
            // t = 0 ở phía đỉnh attachment trên của tầng, 1 ở mép rủ dưới của tầng
            // Cả cây trên và cây dưới đều có cành lá thông rủ tự nhiên xuống dưới (không lật ngược hình tam giác).
            double t = (double) row / Math.max(1, th - 1);

            // Hình dạng tán thông rủ: hẹp ở điểm bám thân trên, xòe rộng về mép dưới
            double widthProfile = Math.pow(t, 0.72);
            int curLeft  = (int) Math.round(leftSpan  * widthProfile);
            int curRight = (int) Math.round(rightSpan * widthProfile);

            for (int dx = -curLeft - 2; dx <= curRight + 2; dx++) {
                int x = centerX + dx;
                if (x < 1 || x >= W - 1) {
                    continue;
                }
                int sideSpan = (dx < 0) ? Math.max(1, curLeft) : Math.max(1, curRight);
                double nx = Math.abs((double) dx) / sideSpan;

                // Cụm cành kim thông lởm chởm tự nhiên
                double lobeA = Math.sin(dx * (Math.PI * fronds / Math.max(8, leftSpan + rightSpan)) + t * 1.4);
                double lobeB = Math.cos(dx * 1.7 + row * 0.9);
                double edgeLimit = 0.96 + lobeA * 0.12 + lobeB * 0.08 + (rnd.nextDouble() - 0.5) * 0.14;

                // Phần đáy tầng tạo đầu lá kim rủ không đều
                if (t > 0.72) {
                    double dropTooth = 0.52 + 0.36 * Math.sin(dx * 0.75 + row * 0.4)
                                     + 0.18 * Math.cos(dx * 1.9);
                    if ((t - 0.72) / 0.28 > dropTooth + (rnd.nextDouble() - 0.5) * 0.18) {
                        continue;
                    }
                }

                if (nx <= edgeLimit) {
                    mask[x][y] = true;
                    // Nguồn sáng mượt từ trên-trái (không bị vạch đứng giữa tán)
                    double rowShade = 1.0 - (double) row / Math.max(1, th - 1);
                    double sideShade = -Math.tanh(dx / 5.0) * 0.14;
                    double frondShade = (lobeA * 0.10 + lobeB * 0.06);
                    double localShade = Math.max(0.0, Math.min(1.0,
                            0.28 + rowShade * 0.48 + sideShade + frondShade));
                    if (localShade > shade[x][y]) {
                        shade[x][y] = localShade;
                    }
                }
            }
        }
    }

    private static void pruneIsolated(boolean[][] mask) {
        boolean[][] copy = new boolean[W][H];
        for (int x = 0; x < W; x++) {
            System.arraycopy(mask[x], 0, copy[x], 0, H);
        }
        for (int y = 1; y < H - 1; y++) {
            for (int x = 1; x < W - 1; x++) {
                if (!copy[x][y]) {
                    continue;
                }
                int count = 0;
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dx = -1; dx <= 1; dx++) {
                        if ((dx != 0 || dy != 0) && copy[x + dx][y + dy]) {
                            count++;
                        }
                    }
                }
                if (count <= 1) {
                    mask[x][y] = false;
                }
            }
        }
    }

    private static boolean hasNeighbor(boolean[][] mask, int x, int y) {
        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int[] d : dirs) {
            int nx = x + d[0];
            int ny = y + d[1];
            if (nx >= 0 && nx < W && ny >= 0 && ny < H && mask[nx][ny]) {
                return true;
            }
        }
        return false;
    }

    private static void setIfEmpty(BufferedImage img, int x, int y, int color) {
        int cur = img.getRGB(x, y);
        if ((cur >>> 24) == 0) {
            img.setRGB(x, y, color);
        }
    }

    private static void save(BufferedImage img, File file) throws Exception {
        ImageIO.write(img, "png", file);
    }
}
