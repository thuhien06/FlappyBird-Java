import game.GamePanel;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;
import java.util.List;
import javax.imageio.ImageIO;
import objects.Pipe;

/**
 * Công cụ phụ (không nằm trong game): render GamePanel ra PNG để xem trước,
 * vì môi trường build không mở được cửa sổ.
 *
 * Chạy:
 *   javac -cp build/classes -d build/tools tools/Preview.java
 *   java -cp "build/classes;build/tools" -Djava.awt.headless=true Preview
 */
public class Preview {

    public static void main(String[] args) throws Exception {
        GamePanel panel = new GamePanel();
        panel.setSize(800, 600);
        panel.doLayout();

        save(panel, "docs/preview/screen_start.png");

        set(panel, "started", true);
        set(panel, "tick", 28);
        set(panel, "bgOffsetX", 180.0);
        set(panel, "score", 7);
        set(panel, "highScore", 12);

        List<Pipe> pipes = cast(get(panel, "pipes"));
        int[] xs = {260, 490, 710};
        int[] gaps = {220, 150, 290};
        int[] variants = {0, 1, 2}; // 0 = lush, 1 = dense, 2 = sparse
        for (int i = 0; i < pipes.size() && i < xs.length; i++) {
            setField(pipes.get(i), "x", xs[i]);
            setField(pipes.get(i), "variant", variants[i]);
            setField(pipes.get(i), "gapY", gaps[i]);
        }
        save(panel, "docs/preview/screen_play.png");

        set(panel, "gameOver", true);
        save(panel, "docs/preview/screen_gameover.png");

        System.out.println("Đã render preview.");
    }

    private static void save(GamePanel panel, String path) throws Exception {
        BufferedImage image = new BufferedImage(800, 600, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        panel.paint(g);
        g.dispose();
        File file = new File(path);
        file.getParentFile().mkdirs();
        ImageIO.write(image, "png", file);
        System.out.println("  " + file.getPath());
    }

    private static Object get(Object target, String name) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }

    private static void set(Object target, String name, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }

    private static void setField(Object target, String name, Object value) throws Exception {
        set(target, name, value);
    }

    @SuppressWarnings("unchecked")
    private static List<Pipe> cast(Object value) {
        return (List<Pipe>) value;
    }
}
