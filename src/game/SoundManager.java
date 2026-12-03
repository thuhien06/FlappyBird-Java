package game;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/** Nạp và phát âm thanh WAV từ assets/sounds. */
public final class SoundManager {

    private static final Map<String, Clip[]> EFFECTS = new HashMap<>();
    private static final Map<String, Integer> NEXT = new HashMap<>();
    private static Clip music;

    private SoundManager() {
    }

    /** Nạp hiệu ứng, copies = số bản để các tiếng có thể chồng lên nhau. */
    public static void loadEffect(String key, String fileName, int copies) {
        try {
            Clip[] clips = new Clip[copies];
            for (int i = 0; i < copies; i++) {
                clips[i] = openClip(fileName);
            }
            EFFECTS.put(key, clips);
            NEXT.put(key, 0);
        } catch (Exception e) {
            System.err.println("[sound] Không nạp được " + fileName + ": " + e);
        }
    }

    public static void play(String key) {
        Clip[] clips = EFFECTS.get(key);
        if (clips == null) {
            return;
        }
        int i = NEXT.get(key);
        Clip clip = clips[i];
        clip.stop();
        clip.setFramePosition(0);
        clip.start();
        NEXT.put(key, (i + 1) % clips.length);
    }

    /** Nạp nhạc nền (chưa phát). volumeDb: 0 = gốc, -10 = nhỏ hơn. */
    public static void loadMusic(String fileName, float volumeDb) {
        try {
            music = openClip(fileName);
            if (music.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl gain = (FloatControl) music.getControl(FloatControl.Type.MASTER_GAIN);
                gain.setValue(volumeDb);
            }
        } catch (Exception e) {
            System.err.println("[sound] Không nạp được nhạc " + fileName + ": " + e);
        }
    }

    /** Phát nhạc nền từ đầu và lặp lại liên tục. */
    public static void startMusic() {
        if (music == null) {
            return;
        }
        music.stop();
        music.setFramePosition(0);
        music.loop(Clip.LOOP_CONTINUOUSLY);
    }

    public static void stopMusic() {
        if (music != null) {
            music.stop();
        }
    }

    private static Clip openClip(String fileName) throws Exception {
        AudioInputStream ais;
        InputStream in = SoundManager.class.getResourceAsStream("/assets/sounds/" + fileName);
        if (in != null) {
            ais = AudioSystem.getAudioInputStream(new BufferedInputStream(in));
        } else {
            File file = new File("assets/sounds/" + fileName);
            if (!file.canRead()) {
                throw new java.io.FileNotFoundException(file.getAbsolutePath());
            }
            ais = AudioSystem.getAudioInputStream(file);
        }
        Clip clip = AudioSystem.getClip();
        clip.open(ais);
        return clip;
    }
}