package ui;

import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import ui.art.Art;
import wave.Stage;

/** ค่าหน้าตาของเกมและตัวช่วยวาดแบบพิกเซลอาร์ต (9-slice, ข้อความมีเงา) บน Canvas */
public final class Theme {

    /** ชื่อเกม */
    public static final String GAME_TITLE = "Guardians of the Five Cities";

    // ชุดสีของ UI
    /** สีทอง */
    public static final Color GOLD = Color.web("#F0D080");
    /** สีครีม (ใช้กับตัวอักษร) */
    public static final Color CREAM = Color.web("#ECE2C8");
    /** สีน้ำตาลเข้ม (ใช้กับตัวอักษรบนป้าย) */
    public static final Color BROWN = Color.web("#3A2210");
    /** สีเงาของตัวอักษร */
    public static final Color SHADOW = Color.BLACK;
    /** สีเส้นคั่น */
    public static final Color DIVIDER = Color.web("#8A6A3A");
    /** สีแดงแจ้งเตือน */
    public static final Color RED = Color.web("#FF3C3C");

    /** โฟลเดอร์ภาพของ UI */
    public static final String UI = "/ui/";
    /** โฟลเดอร์ภาพของ UI แบบยุคกลาง */
    public static final String MED = "/ui/medieval/";

    private Theme() {}

    /**
     * ฟอนต์ Jersey 10
     *
     * @param size ขนาดตัวอักษร
     * @return ฟอนต์
     */
    public static Font jersey(double size) { return Art.font(Art.JERSEY, size); }
    /**
     * ฟอนต์ Pixelify Sans
     *
     * @param size ขนาดตัวอักษร
     * @return ฟอนต์
     */
    public static Font pixelify(double size) { return Art.font(Art.PIXELIFY, size); }
    /**
     * ฟอนต์ Silkscreen
     *
     * @param size ขนาดตัวอักษร
     * @return ฟอนต์
     */
    public static Font silk(double size) { return Art.font(Art.SILK, size); }

    /**
     * ไอคอนขนาด 32 พิกเซล
     *
     * @param name ชื่อไอคอน
     * @return ภาพไอคอน
     */
    public static Image icon32(String name) { return Art.img(UI + "icons/32/" + name + ".png"); }
    /**
     * ไอคอนขนาด 64 พิกเซล
     *
     * @param name ชื่อไอคอน
     * @return ภาพไอคอน
     */
    public static Image icon64(String name) { return Art.img(UI + "icons/64/" + name + ".png"); }
    /**
     * ภาพ UI แบบยุคกลาง
     *
     * @param path ตำแหน่งไฟล์ในโฟลเดอร์ UI
     * @return ภาพ
     */
    public static Image med(String path) { return Art.img(MED + path); }

    // ------------------------------------------------------------ วาด

    /**
     * วาดกรอบแบบ 9 ส่วน (ขอบไม่ยืด กลางยืดได้)
     *
     * @param g พื้นที่วาด
     * @param s ภาพกรอบ
     * @param x ตำแหน่ง x
     * @param y ตำแหน่ง y
     * @param w ความกว้าง
     * @param h ความสูง
     * @param k ความหนาของขอบ (พิกเซล)
     */
    public static void nine(GraphicsContext g, Image s, double x, double y, double w, double h, int k) {
        double sw = s.getWidth(), sh = s.getHeight();
        double[] sx = {0, k, sw - k, sw}, sy = {0, k, sh - k, sh};
        double[] dx = {x, x + k, x + w - k, x + w}, dy = {y, y + k, y + h - k, y + h};
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                double dw = dx[i + 1] - dx[i], dh = dy[j + 1] - dy[j];
                if (dw <= 0 || dh <= 0) continue;
                g.drawImage(s, sx[i], sy[j], sx[i + 1] - sx[i], sy[j + 1] - sy[j], dx[i], dy[j], dw, dh);
            }
        }
    }

    /**
     * วาดข้อความพร้อมเงา
     *
     * @param g พื้นที่วาด
     * @param s ข้อความ
     * @param x ตำแหน่ง x
     * @param y ตำแหน่ง y
     * @param f ฟอนต์
     * @param c สีตัวอักษร
     * @param align การจัดแนวข้อความ
     */
    public static void text(GraphicsContext g, String s, double x, double y, Font f, Color c, TextAlignment align) {
        g.setFont(f);
        g.setTextAlign(align);
        g.setTextBaseline(VPos.CENTER);
        g.setFill(SHADOW);
        g.fillText(s, x + 2, y + 2);
        g.setFill(c);
        g.fillText(s, x, y);
    }

    /**
     * วาดข้อความแบบไม่มีเงา
     *
     * @param g พื้นที่วาด
     * @param s ข้อความ
     * @param x ตำแหน่ง x
     * @param y ตำแหน่ง y
     * @param f ฟอนต์
     * @param c สีตัวอักษร
     * @param align การจัดแนวข้อความ
     */
    public static void textPlain(GraphicsContext g, String s, double x, double y, Font f, Color c, TextAlignment align) {
        g.setFont(f);
        g.setTextAlign(align);
        g.setTextBaseline(VPos.CENTER);
        g.setFill(c);
        g.fillText(s, x, y);
    }

    private static final java.util.Map<String, Double> WIDTHS = new java.util.HashMap<>();

    /**
     * ความกว้างของข้อความ
     *
     * @param f ฟอนต์
     * @param s ข้อความ
     * @return ความกว้าง (พิกเซล)
     */
    public static double width(Font f, String s) {
        String key = f.getName() + "@" + f.getSize() + ":" + s;
        Double w = WIDTHS.get(key);
        if (w == null) {
            Text t = new Text(s);
            t.setFont(f);
            w = t.getLayoutBounds().getWidth();
            if (WIDTHS.size() > 2000) WIDTHS.clear();
            WIDTHS.put(key, w);
        }
        return w;
    }

    /**
     * วาดขอบแดงรอบพื้นที่ที่ระบุ (กะพริบเมื่อฐานถูกตี และเตือนเมื่อชีวิตเหลือน้อย)
     *
     * @param g พื้นที่วาด
     * @param x ตำแหน่ง x
     * @param y ตำแหน่ง y
     * @param w ความกว้าง
     * @param h ความสูง
     * @param alpha ความเข้มของสี (0 ถึง 1)
     */
    public static void redEdge(GraphicsContext g, double x, double y, double w, double h, double alpha) {
        if (alpha <= 0) return;
        for (int i = 0; i < 24; i++) {
            double a = alpha * (1 - i / 24.0) * 0.55;
            g.setStroke(Color.rgb(200, 20, 30, Math.max(0, Math.min(1, a))));
            g.setLineWidth(1);
            g.strokeRect(x + i + 0.5, y + i + 0.5, w - 2 * i - 1, h - 2 * i - 1);
        }
    }

    // ------------------------------------------------------------ ข้อมูลของด่าน

    /**
     * ชื่อหัวข้อของด่าน เช่น "Stage 1"
     *
     * @param s ด่าน
     * @return ชื่อหัวข้อ
     */
    public static String stageTitle(Stage s) { return "Stage " + (s.ordinal() + 1); }

    /**
     * ชื่อธาตุ+สถานที่ ตามการ์ดเลือกด่าน
     *
     * @param s ด่าน
     * @return ข้อความธาตุและสถานที่
     */
    public static String stageSubtitle(Stage s) {
        return switch (s) {
            case FIRE -> "Fire · Volcano";
            case WIND -> "Wind · Desert";
            case ICE -> "Ice · Glacier";
            case POISON -> "Poison · Swamp";
            case DARK -> "Dark · Magic City";
        };
    }

    /**
     * ชื่อสั้นของสถานที่บนแถบบนของเกม
     *
     * @param s ด่าน
     * @return ชื่อสถานที่แบบสั้น
     */
    public static String stageShortName(Stage s) {
        return switch (s) {
            case FIRE -> "Volcano";
            case WIND -> "Desert";
            case ICE -> "Glacier";
            case POISON -> "Swamp";
            case DARK -> "Magic City";
        };
    }

    /**
     * โฟลเดอร์ภาพแผนที่ของด่าน
     *
     * @param s ด่าน
     * @return ตำแหน่งโฟลเดอร์
     */
    public static String mapFolder(Stage s) {
        return "/maps/maps/map" + (s.ordinal() + 1) + "_" + s.folder;
    }

    /**
     * ชื่อไฟล์เสียงบอสของด่าน
     *
     * @param s ด่าน
     * @return ชื่อไฟล์เสียงบอส
     */
    public static String bossSound(Stage s) {
        return switch (s) {
            case FIRE -> "salamander";
            case WIND -> "skeleton";
            case ICE -> "icequeen";
            case POISON -> "ogre";
            case DARK -> "guardian";
        };
    }

    /**
     * เพลงประกอบของด่าน
     *
     * @param s ด่าน
     * @return ชื่อไฟล์เพลง
     */
    public static String musicOf(Stage s) {
        return switch (s) {
            case FIRE -> "volcano";
            case WIND -> "desert";
            case ICE -> "snow";
            case POISON -> "swamp";
            case DARK -> "magic";
        };
    }
}
