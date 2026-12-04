package game;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Nạp và cache toàn bộ hình ảnh trong thư mục assets/images.
 *
 * Cách tìm file, theo thứ tự:
 * 1. Trong classpath: /assets/images/... (đã được build.xml copy vào build/classes
 *    nên chạy từ jar hay từ NetBeans đều thấy).
 * 2. Trên đĩa: assets/images/... tính từ thư mục làm việc (tiện khi chạy tay).
 *
 * Mọi ảnh pixel-art được phóng to bằng nearest-neighbor để không bị nhoè.
 */
public final class AssetManager {

    /** Số pixel màn hình cho 1 pixel art. */
    public static final int SCALE = 2;

    public static final String FAIRY_BLUE = "fairy/fairy_blue.png";
    public static final String FAIRY_GOLD = "fairy/fairy_gold.png";
    public static final String FAIRY_MINT = "fairy/fairy_mint.png";

    public static final String[] BG_LAYERS = {
        "background/bg_1.png",
        "background/bg_2.png",
        "background/bg_3.png",
        "background/bg_4.png",
        "background/bg_5.png",
    };

    public static final String PINE_TOP_LUSH = "obstacles/pine_top_lush.png";
    public static final String PINE_BOTTOM_LUSH = "obstacles/pine_bottom_lush.png";
    public static final String PINE_TOP_DENSE = "obstacles/pine_top_dense.png";
    public static final String PINE_BOTTOM_DENSE = "obstacles/pine_bottom_dense.png";
    public static final String PINE_TOP_SPARSE = "obstacles/pine_top_sparse.png";
    public static final String PINE_BOTTOM_SPARSE = "obstacles/pine_bottom_sparse.png";

    /** Sprite sheet fairy: 8 khung 32x32 nằm ngang. */
    public static final int FAIRY_FRAME_SIZE = 32;
    public static final int FAIRY_FRAME_COUNT = 8;

    private static final String[] REQUIRED = {
        FAIRY_BLUE,
        FAIRY_GOLD,
        FAIRY_MINT,
        BG_LAYERS[0],
        BG_LAYERS[1],
        BG_LAYERS[2],
        BG_LAYERS[3],
        BG_LAYERS[4],
        PINE_TOP_LUSH,
        PINE_BOTTOM_LUSH,
        PINE_TOP_DENSE,
        PINE_BOTTOM_DENSE,
        PINE_TOP_SPARSE,
        PINE_BOTTOM_SPARSE,
    };

    private static final Map<String, BufferedImage> IMAGES = new HashMap<>();
    private static final Map<String, BufferedImage> SCALED = new HashMap<>();
    private static final Map<String, BufferedImage[]> FRAMES = new HashMap<>();
    private static boolean loaded = false;

    private AssetManager() {
    }

    /** Nạp trước toàn bộ ảnh; gọi một lần lúc khởi động game. */
    public static synchronized void load() {
        if (loaded) {
            return;
        }
        int missing = 0;
        for (String path : REQUIRED) {
            String key = "assets/images/" + path;
            BufferedImage image = readImage(path);
            if (image == null) {
                missing++;
                image = placeholder();
            }
            IMAGES.put(key, image);
        }
        loaded = true;
        if (missing > 0) {
            System.err.println("[assets] Thiếu " + missing
                    + " file. Kiểm tra lại thư mục assets/images.");
        }
    }

    /** Ảnh gốc (kích thước pixel art). */
    public static BufferedImage image(String path) {
        load();
        String key = "assets/images/" + path;
        BufferedImage image = IMAGES.get(key);
        if (image == null) {
            image = readImage(path);
            if (image == null) {
                System.err.println("[assets] Không tìm thấy: " + key);
                image = placeholder();
            }
            IMAGES.put(key, image);
        }
        return image;
    }

    /** Ảnh đã phóng to bằng nearest-neighbor, cache theo hệ số. */
    public static BufferedImage scaled(String path, int scale) {
        String key = path + "@" + scale;
        BufferedImage cached = SCALED.get(key);
        if (cached != null) {
            return cached;
        }
        BufferedImage source = image(path);
        int width = source.getWidth() * scale;
        int height = source.getHeight() * scale;
        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = output.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(source, 0, 0, width, height, null);
        g.dispose();
        SCALED.put(key, output);
        return output;
    }

    /** Cắt sprite sheet nằm ngang thành từng khung vuông. */
    public static BufferedImage[] frames(String path, int frameSize) {
        String key = path + "#" + frameSize;
        BufferedImage[] cached = FRAMES.get(key);
        if (cached != null) {
            return cached;
        }
        BufferedImage sheet = image(path);
        int count = Math.max(1, sheet.getWidth() / frameSize);
        BufferedImage[] frames = new BufferedImage[count];
        for (int i = 0; i < count; i++) {
            frames[i] = sheet.getSubimage(i * frameSize, 0, frameSize, frameSize);
        }
        FRAMES.put(key, frames);
        return frames;
    }

    private static BufferedImage readImage(String path) {
        String resource = "/assets/images/" + path;
        try (InputStream in = AssetManager.class.getResourceAsStream(resource)) {
            if (in != null) {
                BufferedImage image = ImageIO.read(in);
                if (image != null) {
                    return image;
                }
            }
        } catch (IOException e) {
            System.err.println("[assets] Lỗi đọc " + resource + ": " + e.getMessage());
        }

        Path file = Path.of("assets", "images", path);
        if (Files.isReadable(file)) {
            try {
                return ImageIO.read(file.toFile());
            } catch (IOException e) {
                System.err.println("[assets] Lỗi đọc " + file.toAbsolutePath()
                        + ": " + e.getMessage());
            }
        }
        return null;
    }

    /** Ảnh thay thế để game vẫn chạy khi thiếu asset. */
    private static BufferedImage placeholder() {
        int size = 32;
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        for (int y = 0; y < size; y += 8) {
            for (int x = 0; x < size; x += 8) {
                g.setColor(((x + y) / 8) % 2 == 0 ? java.awt.Color.MAGENTA : java.awt.Color.BLACK);
                g.fillRect(x, y, 8, 8);
            }
        }
        g.dispose();
        return image;
    }

    /** Tên file đang có, tiện cho màn hình debug. */
    public static Map<String, BufferedImage> loadedImages() {
        load();
        return new LinkedHashMap<>(IMAGES);
    }
}
