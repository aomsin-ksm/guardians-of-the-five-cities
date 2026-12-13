package ui;

import java.net.URL;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.FloatControl;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

/**
 * เสียงทั้งเกม โหลดจาก resources/sounds/NAME.wav (NAME เช่น "ui_click", "towers/shoot/archer")
 * เสียงสั้นเล่นด้วย Java Sound (javax.sound.sampled) เพราะ AudioClip ของ JavaFX บน Mac เคยค้างหลังเล่นเสียงถี่ ๆ นาน ๆ แล้วเสียงหายทั้งเกม
 * เพลงพื้นหลังใช้ MediaPlayer ของ JavaFX (ตัวเดียวต่อด่าน)
 * ถ้าไฟล์ไหนหาย/เปิดไม่ได้จะข้ามเงียบ ๆ เกมไม่พัง เพลงพื้นหลังอยู่ที่ sounds/music/*.mp3
 */
public final class SoundManager {

    private static final SoundManager INSTANCE = new SoundManager();
    private static final double MUSIC_VOLUME = 0.3;

    private final Map<String, Effect> clips = new ConcurrentHashMap<>();
    private final Map<String, Long> lastPlayed = new ConcurrentHashMap<>();
    private MediaPlayer music;
    private String musicName;
    private boolean muted;

    /**
     * เล่นเสียงสั้นในเธรดแยก ไม่ใช่เธรดวาดหน้าจอ: ถ้าระบบเสียงของเครื่องค้าง การเรียกเล่นเสียงจะไม่ทำให้ตัวเกมค้างตาม
     */
    private static final int MAX_PENDING = 16;
    private final java.util.concurrent.atomic.AtomicInteger pending = new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.ExecutorService audioThread = java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "audio-play");
        t.setDaemon(true);
        return t;
    });

    private SoundManager() {}

    /**
     * ตัวจัดการเสียงตัวเดียวของโปรแกรม
     *
     * @return ตัวจัดการเสียง
     */
    public static SoundManager get() { return INSTANCE; }

    /** เสียงสั้นทั้งหมดในเกม (ใช้โหลดล่วงหน้า เพื่อไม่ให้เกมสะดุดตอนเล่นเสียงนั้นครั้งแรก) */
    private static final String[] ALL = {
        "base_hit", "boss_alert", "boss_die", "coin", "defeat", "monster_spawn", "new_wave", "ui_click", "victory",
        "boss/guardian_appear", "boss/guardian_die", "boss/guardian_laugh", "boss/icequeen_appear", "boss/icequeen_die",
        "boss/icequeen_laugh", "boss/ogre_appear", "boss/ogre_die", "boss/ogre_laugh", "boss/salamander_appear",
        "boss/salamander_die", "boss/salamander_laugh", "boss/skeleton_appear", "boss/skeleton_die", "boss/skeleton_laugh",
        "towers/curse_gold", "towers/tower_build", "towers/tower_sell", "towers/ui_invalid", "towers/ui_select",
        "towers/hit/archer", "towers/hit/cannon_explosion", "towers/hit/dark", "towers/hit/fire", "towers/hit/ice",
        "towers/hit/poison", "towers/hit/wind", "towers/shoot/archer", "towers/shoot/cannon", "towers/shoot/dark",
        "towers/shoot/fire", "towers/shoot/ice", "towers/shoot/poison", "towers/shoot/wind"
    };

    private static final String[] MUSIC = {"menu", "volcano", "desert", "snow", "swamp", "magic"};

    /** ที่อยู่ไฟล์เพลงที่คัดลอกออกจาก jar เป็นไฟล์ชั่วคราวแล้ว (MediaPlayer เล่นจากไฟล์บนดิสก์ได้เร็วกว่าจากใน jar) */
    private final Map<String, String> musicFiles = new ConcurrentHashMap<>();

    /** คัดลอกเพลงจาก resources เป็นไฟล์ชั่วคราว (ทำในเธรดพื้นหลัง ไม่ให้เกมสะดุดตอนเปลี่ยนหน้า) */
    private String prepareMusic(String name) {
        String ready = musicFiles.get(name);
        if (ready != null) return ready;
        synchronized (musicFiles) {
            ready = musicFiles.get(name);
            if (ready != null) return ready;
            URL url = SoundManager.class.getResource("/sounds/music/" + name + ".mp3");
            if (url == null) return null;
            try (java.io.InputStream in = url.openStream()) {
                java.nio.file.Path tmp = java.nio.file.Files.createTempFile("guardians-" + name + "-", ".mp3");
                tmp.toFile().deleteOnExit();
                java.nio.file.Files.copy(in, tmp, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                ready = tmp.toUri().toString();
            } catch (java.io.IOException e) {
                ready = url.toExternalForm();          // คัดลอกไม่ได้ ใช้ที่อยู่ใน jar แทน
            }
            musicFiles.put(name, ready);
            return ready;
        }
    }

    /** โหลดเสียงทั้งหมดไว้ล่วงหน้าในเธรดพื้นหลัง (เรียกตอนเปิดเกม) */
    public void preloadAll() {
        Thread t = new Thread(() -> {
            for (String name : MUSIC) prepareMusic(name);      // เพลงก่อน เพราะต้องคัดลอกออกจาก jar
            for (String name : ALL) clips.computeIfAbsent(name, SoundManager::load);
        }, "sound-preload");
        t.setDaemon(true);
        t.start();
    }

    /**
     * ปิดเสียงอยู่หรือไม่
     *
     * @return {@code true} ถ้าปิดเสียง
     */
    public boolean isMuted() { return muted; }

    /** สลับเปิดหรือปิดเสียง */
    public void toggleMute() {
        muted = !muted;
        if (music != null) {
            if (muted) music.pause(); else music.play();
        }
    }

    /**
     * เล่นเสียงเอฟเฟกต์
     *
     * @param name ชื่อไฟล์เสียง
     */
    public void play(String name) { play(name, 0, 1.0); }

    /**
     * เล่นเสียงสั้น แต่ไม่เล่นซ้ำถี่กว่า minGapMillis (กันเสียงยิงรัว) ที่ความดัง volume (0..1)
     *
     * @param name ชื่อไฟล์เสียง
     * @param minGapMillis เวลาห่างขั้นต่ำจากการเล่นเสียงเดียวกันครั้งก่อน (มิลลิวินาที)
     * @param volume ความดัง (0 ถึง 1)
     */
    public void play(String name, long minGapMillis, double volume) {
        if (muted) return;
        long now = System.currentTimeMillis();
        Long last = lastPlayed.get(name);
        if (last != null && now - last < minGapMillis) return;
        lastPlayed.put(name, now);
        if (pending.get() >= MAX_PENDING) return;           // คิวเสียงค้างมาก (ระบบเสียงช้า/ค้าง) ทิ้งเสียงนี้ ดีกว่าให้เกมค้างตาม
        pending.incrementAndGet();
        audioThread.execute(() -> {
            try {
                Effect fx = clips.computeIfAbsent(name, SoundManager::load);
                if (fx != null) fx.play(volume);
            } catch (RuntimeException e) {
                // เสียงเล่นไม่ได้ก็ข้าม เกมต้องไม่พัง
            } finally {
                pending.decrementAndGet();
            }
        });
    }

    private static Effect load(String name) {
        try (java.io.InputStream raw = SoundManager.class.getResourceAsStream("/sounds/" + name + ".wav")) {
            if (raw == null) return null;
            try (AudioInputStream in = AudioSystem.getAudioInputStream(new java.io.BufferedInputStream(raw))) {
                return new Effect(in.getFormat(), in.readAllBytes());
            }
        } catch (Exception e) {
            return null;
        }
    }

    /** เสียงสั้น 1 เสียง: เก็บข้อมูลเสียงไว้ในหน่วยความจำ และมีตัวเล่น (Clip) สำรองไว้เล่นซ้อนกันได้สูงสุด 4 ตัว */
    private static final class Effect {
        private static final int VOICES = 4;
        private final AudioFormat format;
        private final byte[] data;
        private final java.util.List<Clip> voices = new java.util.ArrayList<>();
        private boolean broken;

        Effect(AudioFormat format, byte[] data) { this.format = format; this.data = data; }

        /** เรียกจากเธรดเสียงเธรดเดียวเท่านั้น */
        void play(double volume) {
            if (broken) return;
            try {
                Clip clip = null;
                for (Clip c : voices) if (!c.isRunning()) { clip = c; break; }
                if (clip == null) {
                    if (voices.size() >= VOICES) return;         // เล่นซ้อนเยอะแล้ว ข้ามเสียงนี้
                    clip = (Clip) AudioSystem.getLine(new DataLine.Info(Clip.class, format));
                    clip.open(format, data, 0, data.length);
                    voices.add(clip);
                }
                if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                    FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                    float db = (float) (20 * Math.log10(Math.max(volume, 0.0001)));
                    gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), db)));
                }
                clip.stop();
                clip.setFramePosition(0);
                clip.start();
            } catch (Exception e) {
                if (voices.isEmpty()) broken = true;              // เปิดตัวเล่นไม่ได้เลย (เครื่องไม่มีเสียง) เลิกลองเสียงนี้
            }
        }
    }

    /**
     * เล่นเพลงวนซ้ำ (เช่น "menu", "volcano") ถ้าเป็นเพลงเดิมอยู่แล้วไม่ทำอะไร
     *
     * @param name ชื่อไฟล์เพลง
     */
    public void playMusic(String name) {
        if (name.equals(musicName) && music != null) return;
        stopMusic();
        try {
            String uri = prepareMusic(name);
            if (uri == null) return;
            music = new MediaPlayer(new Media(uri));
            music.setCycleCount(MediaPlayer.INDEFINITE);
            music.setVolume(MUSIC_VOLUME);
            musicName = name;
            if (!muted) music.play();
        } catch (RuntimeException e) {
            music = null;
            musicName = null;
        }
    }

    /** หยุดเพลงที่เล่นอยู่ */
    public void stopMusic() {
        if (music != null) {
            music.stop();
            music.dispose();                // คืนทรัพยากรเครื่องเล่นเดิม ไม่ให้ตัวเล่นเก่าค้างสะสมทุกครั้งที่เปลี่ยนด่าน
        }
        music = null;
        musicName = null;
    }
}
