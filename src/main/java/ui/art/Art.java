package ui.art;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import javafx.scene.image.Image;
import javafx.scene.text.Font;

/** โหลดและเก็บแคชภาพ / JSON / ฟอนต์จากโฟลเดอร์ resources (เช่น "/ui/icons/32/coin.png") */
public final class Art {

    private static final Map<String, Image> IMAGES = new HashMap<>();
    private static final Map<String, Font> FONTS = new HashMap<>();

    private Art() {}

    /**
     * ภาพจาก classpath ถ้าไม่พบจะคืนภาพว่างเล็ก ๆ (เกมยังเปิดได้)
     *
     * @param path ตำแหน่งไฟล์ภาพใน resources
     * @return ภาพ
     */
    public static Image img(String path) {
        return IMAGES.computeIfAbsent(path, p -> {
            try (InputStream in = Art.class.getResourceAsStream(p)) {
                if (in != null) return new Image(in);
            } catch (IOException ignored) {
                // ตกไปใช้ภาพว่าง
            }
            System.err.println("Missing image: " + p);
            return new javafx.scene.image.WritableImage(1, 1);
        });
    }

    /**
     * วาดภาพที่โหลดไว้แล้วทุกภาพลงจอ 1 พิกเซลครั้งเดียว เพื่อให้ JavaFX อัปโหลดเป็นเท็กซ์เจอร์ล่วงหน้า
     * (ถ้าไม่ทำ ภาพใหญ่ ๆ จะถูกอัปโหลดตอนวาดครั้งแรกกลางเกม ทำให้ภาพกระตุก)
     *
     * @param g พื้นที่วาดที่ใช้อุ่นเครื่อง
     */
    public static void warmUp(javafx.scene.canvas.GraphicsContext g) {
        g.save();
        g.setGlobalAlpha(0.01);
        for (Image im : new java.util.ArrayList<>(IMAGES.values())) {
            if (im.getWidth() >= 1 && im.getHeight() >= 1) g.drawImage(im, 0, 0, 1, 1, 0, 0, 1, 1);
        }
        g.restore();
    }

    /**
     * มีไฟล์นี้ใน resources หรือไม่
     *
     * @param path ตำแหน่งไฟล์
     * @return {@code true} ถ้ามีไฟล์
     */
    public static boolean exists(String path) { return Art.class.getResource(path) != null; }

    /**
     * อ่านไฟล์ JSON จาก classpath
     *
     * @param path ตำแหน่งไฟล์ JSON ใน resources
     * @return ข้อมูลที่อ่านได้
     */
    public static Object json(String path) {
        try (InputStream in = Art.class.getResourceAsStream(path)) {
            if (in == null) throw new IllegalStateException("Missing json: " + path);
            return MiniJson.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    // ------------------------------------------------------------ ฟอนต์ (ฟอนต์พิกเซล ไม่มีอักษรไทย)

    /** ตำแหน่งไฟล์ฟอนต์ Jersey 10 (ใช้กับหัวข้อ) */
    public static final String JERSEY = "/ui/fonts/Jersey10-Regular.ttf";
    /** ตำแหน่งไฟล์ฟอนต์ Pixelify Sans แบบปกติ */
    public static final String PIXELIFY = "/ui/fonts/PixelifySansTD-Medium.ttf";
    /** ตำแหน่งไฟล์ฟอนต์ Pixelify Sans แบบหนา */
    public static final String PIXELIFY_BOLD = "/ui/fonts/PixelifySansTD-Bold.ttf";
    /** ตำแหน่งไฟล์ฟอนต์ Silkscreen */
    public static final String SILK = "/ui/fonts/Silkscreen-Bold.ttf";

    /**
     * โหลดฟอนต์จากไฟล์
     *
     * @param path ตำแหน่งไฟล์ฟอนต์
     * @param size ขนาดตัวอักษร
     * @return ฟอนต์
     */
    public static Font font(String path, double size) {
        return FONTS.computeIfAbsent(path + "@" + size, k -> {
            try (InputStream in = Art.class.getResourceAsStream(path)) {
                Font f = in == null ? null : Font.loadFont(in, size);
                if (f != null) return f;
            } catch (IOException ignored) {
                // ใช้ฟอนต์สำรอง
            }
            return Font.font("Monospaced", size);
        });
    }
}
